package com.sm.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sm.common.exception.BadRequestException;
import com.sm.common.utils.UserContext;
import com.sm.domain.dto.ItemDTO;
import com.sm.domain.dto.OrderDetailDTO;
import com.sm.domain.dto.OrderFormDTO;
import com.sm.domain.po.*;
import com.sm.domain.vo.OrderDetailVo;
import com.sm.mapper.OrderMapper;
import com.sm.service.*;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2023-05-05
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements IOrderService {
    @Lazy
    private final IItemService itemService;
    private final IOrderDetailService detailService;
    private final IOrderDetailService orderDetailService;
    private final ICartService cartService;
    private final RedissonClient redissonClient;
    private final IOrderDetailService iOrderDetailService;
    private final IDiscountService discountService;
    private final IUserService userService;
    private final IPayOrderService payOrderService;


    @Override
    public Long createOrder(OrderFormDTO orderFormDTO) {
        // 1.订单数据
        Order order = new Order();
        // 1.1.查询商品
        List<OrderDetailDTO> detailDTOS = orderFormDTO.getDetails();
        // 1.2.获取商品id和数量的Map
        Map<Long, Integer> itemNumMap = detailDTOS.stream()
                .collect(Collectors.toMap(OrderDetailDTO::getItemId, OrderDetailDTO::getNum));
        Set<Long> itemIds = itemNumMap.keySet();

        //扣减redis中数量在pay中执行

        //商品可以用mulitset(无法设置过期时间)/get缓存到redis
//        Set<String> itemSet = new HashSet<>();
//        BeanUtil.copyProperties(itemIds,itemSet);
//
//        List<ItemDTO> items =new ArrayList<>();
//        List<String> itemString = stringRedisTemplate.opsForValue().multiGet(itemSet);

//        if (Objects.nonNull(itemString) && !itemString.isEmpty()){
//            BeanUtil.copyProperties(itemString,items);
//        }else {
        // 1.3.查询商品
        List<ItemDTO> items = itemService.queryItemByIds(itemIds);
//            for (ItemDTO itemDto:items){
//                String stringId = itemDto.getId().toString();
//                String jsonStr = JSONUtil.toJsonStr(itemDto);
//                stringRedisTemplate.opsForValue().setIfAbsent(stringId,jsonStr,1, TimeUnit.MINUTES);
//            }
//        }


        if (items.size() < itemIds.size()) {
            throw new BadRequestException("商品不存在");
        }
        for(ItemDTO item:items){
            Discount one = discountService.getOne(new LambdaQueryWrapper<Discount>().eq(Discount::getItemId, item.getId()));
            if (one != null){
                item.setPrice((int) (item.getPrice()-Long.parseLong(one.getPow())*100));
            }
        }
        // 1.4.基于商品价格、购买数量计算商品总价：totalFee
        int total = 0;
        for (ItemDTO item : items) {
            total += item.getPrice() * itemNumMap.get(item.getId());
        }
        order.setTotalFee(total);
        // 1.5.其它属性
        order.setPaymentType(orderFormDTO.getPaymentType());
        order.setUserId(UserContext.getUser());
        order.setStatus(1);
        // 1.6.将Order写入数据库order表中
        save(order);

        // 2.保存订单详情
        List<OrderDetail> details = buildDetails(order.getId(), items, itemNumMap);
        detailService.saveBatch(details);

        // 3.清理购物车商品
//        cartClient.deleteCartItemByIds(itemIds);
        cartService.removeByItemIds(itemIds);
        RLock lock = redissonClient.getLock("Lock:item:" + detailDTOS.get(0).getItemId());
        boolean b = lock.tryLock();
        // 4.扣减库存
        if(b) {
            try {
                itemService.deductStock(detailDTOS);

            } catch (Exception e) {
                throw new RuntimeException("库存不足！");
            }finally {
                lock.unlock();
            }
        }
        return order.getId();
    }

    @Override
    public void markOrderPaySuccess(Long orderId) {
        Order order = new Order();
        order.setId(orderId);
        order.setStatus(2);
        order.setPayTime(LocalDateTime.now());
        updateById(order);
    }

    private List<OrderDetail> buildDetails(Long orderId, List<ItemDTO> items, Map<Long, Integer> numMap) {
        List<OrderDetail> details = new ArrayList<>(items.size());
        for (ItemDTO item : items) {
            Discount one = discountService.getOne(new LambdaQueryWrapper<Discount>().eq(Discount::getItemId, item.getId()));
            OrderDetail detail = new OrderDetail();
            detail.setName(item.getName());
            detail.setSpec(item.getSpec());
            if (one!=null){
                detail.setPrice((int) (item.getPrice()-Long.parseLong(one.getPow())*100));
            }else{
                detail.setPrice(item.getPrice());
            }
            detail.setNum(numMap.get(item.getId()));
            detail.setItemId(item.getId());
            detail.setImage(item.getImage());
            detail.setOrderId(orderId);
            details.add(detail);
        }
        return details;
    }
    @Override
    public List<OrderDetailDTO> getItemIdByOrderId(Long orderId) {
        //传来的不是订单号，是支付单号，需要使用支付单号查询订单号
        //修改PayListen，现在是订单号

        List<OrderDetail> list = iOrderDetailService.list(new LambdaQueryWrapper<OrderDetail>().eq(OrderDetail::getOrderId, orderId));
        return list.stream()
                .map(orderDetail -> new OrderDetailDTO(orderDetail.getItemId(),orderDetail.getNum()))
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderDetailVo> getOrderLByUserId(Long userId) {
        ArrayList<OrderDetailVo> ans = new ArrayList<>();
        List<Order> olist = list(new LambdaQueryWrapper<Order>().eq(Order::getUserId, userId).orderByDesc(Order::getCreateTime));
        for (Order o:olist){
            List<OrderDetail> orderDetails = iOrderDetailService.list(new LambdaQueryWrapper<OrderDetail>().eq(OrderDetail::getOrderId, o.getId()));
            OrderDetailVo detailVo = new OrderDetailVo();
            detailVo.setOrderId(o.getId());
            detailVo.setStatus(o.getStatus());
            detailVo.setList(orderDetails);
            ans.add(detailVo);
        }
        return ans;
    }

    @Override
    public List<OrderDetailDTO> orderDetailItemId(Long orderId) {
        return getItemIdByOrderId(orderId);
    }

    @Override
    public boolean updateOrderDetails(Long orderId, Long itemId, Integer is) {
        LambdaUpdateWrapper<OrderDetail> set = new LambdaUpdateWrapper<OrderDetail>()
                .eq(OrderDetail::getOrderId, orderId)
                .eq(OrderDetail::getItemId, itemId)
                .set(OrderDetail::getIsComment, is);
        return orderDetailService.update(set);
    }

    @Override
    public List<OrderDetail> getOrderDetailL(Long orderId) {
        return orderDetailService.list(new LambdaQueryWrapper<OrderDetail>().eq(OrderDetail::getOrderId,orderId));
    }

    @Override
    public Boolean changeOrderStatus(Long orderId, Integer status) {
        LambdaUpdateWrapper<Order> updateWrapper = new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId)
                .set(Order::getStatus, status);
        if (status==3){
            updateWrapper.set(Order::getConsignTime, LocalDateTime.now());
        }else if(status==4){
            updateWrapper.set(Order::getEndTime,LocalDateTime.now());
        } else if (status==6) {
            updateWrapper.set(Order::getCommentTime,LocalDateTime.now());
        }
        return update(updateWrapper);
    }

    @Override
    @Transactional
    public boolean cancelOrder(Long orderId) {
        LambdaUpdateWrapper<Order> updateWrapper = new LambdaUpdateWrapper<Order>()
                .eq(Order::getId,orderId)
                .set(Order::getStatus,5);
        update(updateWrapper);
        if (payOrderService.getOne(new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getBizOrderNo,orderId)).getStatus()==3) {
            Order one = getOne(new LambdaQueryWrapper<Order>().eq(Order::getId, orderId));
            User user = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getId, UserContext.getUser()));
            userService.update(new LambdaUpdateWrapper<User>().eq(User::getId, UserContext.getUser()).set(User::getBalance, user.getBalance() + one.getTotalFee()));
        }
        itemService.reStock(orderId);
        payOrderService.update(new LambdaUpdateWrapper<PayOrder>().eq(PayOrder::getBizOrderNo,orderId).set(PayOrder::getStatus,2));
        return true;
    }
}
