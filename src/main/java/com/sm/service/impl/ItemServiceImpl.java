package com.sm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sm.domain.po.Item;
import com.sm.common.exception.BizIllegalException;
import com.sm.common.utils.BeanUtils;
import com.sm.domain.dto.ItemDTO;
import com.sm.domain.dto.OrderDetailDTO;
import com.sm.domain.vo.ItemSpecVo;
import com.sm.mapper.ItemMapper;
import com.sm.service.IItemService;
import com.sm.service.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 商品表 服务实现类
 * </p>
 *
 * @author 虎哥
 */
@Service
public class ItemServiceImpl extends ServiceImpl<ItemMapper, Item> implements IItemService {
    @Autowired
    @Lazy
    private IOrderService orderService;

    @Override
    @Transactional
    public void deductStock(List<OrderDetailDTO> items) {
        String sqlStatement = "com.sm.mapper.ItemMapper.updateStock";
        boolean r = false;
        try {
            r = executeBatch(items, (sqlSession, entity) -> sqlSession.update(sqlStatement, entity));
        } catch (Exception e) {
            throw new BizIllegalException("更新库存异常，可能是库存不足!", e);
        }
        if (!r) {
            throw new BizIllegalException("库存不足！");
        }
    }

    @Override
    public List<ItemDTO> queryItemByIds(Collection<Long> ids) {
        return BeanUtils.copyList(listByIds(ids), ItemDTO.class);
    }

    @Override
    public void reStock(Long id) {
        List<OrderDetailDTO> updateL = orderService.orderDetailItemId(id);
        String sqlStatement = "com.sm.mapper.ItemMapper.ReStockNum";
        boolean r = false;
        try {
            r = executeBatch(updateL, (sqlSession, entity) -> sqlSession.update(sqlStatement, entity));
        } catch (Exception e) {
            throw new BizIllegalException("恢复库存失败", e);
        }
        if (!r) {
            throw new BizIllegalException("恢复库存失败！");
        }
    }

    @Override
    public ItemDTO queryItemById(Long id) {
        return BeanUtils.copyBean(getById(id), ItemDTO.class);
    }

    @Override
    public List<ItemSpecVo> getItemSpec(String name) {
        List<Item> itemList = list(new LambdaQueryWrapper<Item>().eq(Item::getName, name));
        return BeanUtils.copyList(itemList,ItemSpecVo.class);
    }
}
