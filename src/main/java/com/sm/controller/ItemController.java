package com.sm.controller;



import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sm.domain.dto.ItemSearchDto;
import com.sm.domain.po.Comment;
import com.sm.domain.po.Item;
import com.sm.common.domain.PageDTO;
import com.sm.common.domain.PageQuery;
import com.sm.common.utils.BeanUtils;
import com.sm.domain.dto.ItemDTO;
import com.sm.domain.dto.OrderDetailDTO;
import com.sm.domain.po.History;
import com.sm.domain.po.OrderDetail;
import com.sm.domain.query.CommentPageQuery;
import com.sm.domain.vo.ItemSpecVo;
import com.sm.service.IItemService;
import com.sm.service.IOrderService;
import com.sm.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.elasticsearch.ElasticsearchException;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.xcontent.XContentType;
import org.elasticsearch.script.Script;
import org.elasticsearch.script.ScriptType;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@Tag(name = "商品管理相关接口")
@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {

    private final IItemService itemService;

    private final RabbitTemplate rabbitTemplate;

    private final MongoTemplate mongoTemplate;

    private final IOrderService orderService;

    private final IUserService userService;

    private final RestHighLevelClient highLevelClient;

    @Operation(summary = "分页查询商品")
    @GetMapping("/page")
    public PageDTO<ItemDTO> queryItemByPage(PageQuery query,@RequestParam("name")String name) {
        LambdaQueryWrapper<Item> wrapper = new LambdaQueryWrapper<>();
        if(name.matches("\\d+")){
            wrapper.eq(Item::getId,Long.parseLong(name));
        }else{
            wrapper.like(Item::getName,name);
        }
        // 1.分页查询
        Page<Item> result = itemService.page(query.toMpPage("update_time", false),wrapper);
        // 2.封装并返回
        return PageDTO.of(result, ItemDTO.class);
    }

    @Operation(summary = "根据id批量查询商品")
    @GetMapping
    public List<ItemDTO> queryItemByIds(@RequestParam("ids") List<Long> ids){
        return itemService.queryItemByIds(ids);
    }
    @Operation(summary = "根据id查询商品")
    @GetMapping("/{id}")
    public ItemDTO queryItemById(@PathVariable("id") Long id) {
        return itemService.queryItemById(id);
    }

    @Operation(summary = "新增商品")
    @PostMapping
    public void saveItem(@RequestBody ItemDTO itemd) throws IOException {
        // 新增
        Item copyBean = BeanUtils.copyBean(itemd, Item.class);
        copyBean.setCreater(1L);
        copyBean.setUpdater(1L);
        boolean save = itemService.save(copyBean);
        Item item = null;
        if (save){
            item = itemService.getOne(new LambdaQueryWrapper<Item>().eq(Item::getName, itemd.getName()).eq(Item::getBrand, itemd.getBrand()).eq(Item::getPrice, itemd.getPrice()).eq(Item::getImage,itemd.getImage()));
        }
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        List<String> suggestion = new ArrayList<>();
        suggestion.add(item.getBrand());
        suggestion.add(item.getCategory());
        ItemSearchDto itemSearchDto = BeanUtil.copyProperties(item, ItemSearchDto.class);
        itemSearchDto.setSuggestion(suggestion);
        String json= mapper.writeValueAsString(itemSearchDto);
        IndexRequest source = new IndexRequest("hm_item").id(itemSearchDto.getId().toString())
                .source(json, XContentType.JSON);
        highLevelClient.index(source,RequestOptions.DEFAULT);
    }

    @Operation(summary = "更新商品状态")
    @PutMapping("/status/{id}/{status}")
    public void updateItemStatus(@PathVariable("id") Long id, @PathVariable("status") Integer status){
        Item item = new Item();
        item.setId(id);
        item.setStatus(status);
        itemService.updateById(item);
        rabbitTemplate.convertAndSend("exchangeItem","Item",item,msg->{
            msg.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            return msg;
        });
    }

    @Operation(summary = "更新商品")
    @PutMapping
    public void updateItem(@RequestBody ItemDTO item) {
        // 不允许修改商品状态，所以强制设置为null，更新时，就会忽略该字段
        item.setStatus(null);
        // 更新
        itemService.updateById(BeanUtils.copyBean(item, Item.class));
        rabbitTemplate.convertAndSend("exchangeItem","Item",item,msg->{
            msg.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            return msg;
        });
    }

    @Operation(summary = "根据id删除商品")
    @DeleteMapping("{id}")
    public void deleteItemById(@PathVariable("id") Long id) {
        itemService.removeById(id);
        // 2.删除ES中的文档
        DeleteRequest request = new DeleteRequest("hm_item", id.toString());
        try {
            highLevelClient.delete(request, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new RuntimeException("删除ES文档失败", e);
        }
    }

    @Operation(summary = "批量扣减库存")
    @PutMapping("/stock/deduct")
    public void deductStock(@RequestBody List<OrderDetailDTO> items){
        itemService.deductStock(items);
    }

    @PutMapping("/stock/return")
    public void reStock(@RequestParam Long id){itemService.reStock(id);}
    @PostMapping("/Hadd/{id}/{user}")
    public void addHis(@PathVariable("id") Long id,@PathVariable("user")Long user){
        mongoTemplate.save(new History(user,id, LocalDateTime.now()));
    }
    @PutMapping("/comment/add")
    @Transactional
    public boolean addComment(@RequestBody Comment comment) throws IOException {
        comment.setLocalDateTime(LocalDateTime.now());
        comment.setUsername(userService.info(comment.getUserId()).getUsername());
        boolean flag = true;

        UpdateRequest request = new UpdateRequest("hm_item", String.valueOf(comment.getItemId()));
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("increment", 1);
        parameters.put("updateTime",LocalDateTime.now());
        Script script = new Script(
                ScriptType.INLINE,
                "painless",
                "ctx._source.comment_count += params.increment;" +
                        "ctx._source.update_time = params.updateTime;",
                parameters
        );
        request.script(script);

        try {
            highLevelClient.update(request, RequestOptions.DEFAULT);
        } catch (ElasticsearchException e) {
            System.err.println("Elasticsearch 错误: " + e.getDetailedMessage()); // 打印具体错误原因
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        orderService.updateOrderDetails(comment.getOrderId(), comment.getItemId(),1);
        LambdaUpdateWrapper<Item> wrapper = new LambdaUpdateWrapper<Item>().eq(Item::getId, comment.getItemId()).setSql("comment_count = comment_count + 1");
        itemService.update(wrapper);

        mongoTemplate.save(comment);
        for (OrderDetail orderDetail : orderService.getOrderDetailL(comment.getOrderId())) {
            if (orderDetail.getIsComment() == 0) {
                flag = false;
                break;
            }
        }
        if (flag){
            orderService.changeOrderStatus(comment.getOrderId(),6);
        }

        return true;
    }
    @GetMapping("/comment")
    public CommentPageQuery getComment(@RequestParam("itemId")Long itemId, @RequestParam("pageNo")Integer pageNo,
                                       @RequestParam("pageSize")Integer pageSize){
        Query query = new Query();
        query.addCriteria(Criteria.where("itemId").is(itemId)).limit(pageSize).skip((long) (pageNo - 1) *pageSize);
        long count = mongoTemplate.count(new Query(Criteria.where("itemId").is(itemId)), Comment.class);
        List<Comment> list = mongoTemplate.find(query, Comment.class);
        return new CommentPageQuery(count, list);
    }
    @DeleteMapping("/comment")
    public void deleteComment(@RequestParam("userId")Long userId,@RequestParam("itemId")Long itemId){
        Query query = new Query();
        query.addCriteria(Criteria.where("userId").is(userId).and("itemId").is(itemId));
        mongoTemplate.remove(query, "comment");
    }
    @PostMapping("/comment")
    public boolean updateComment(@RequestBody Comment comment){
        Query query = new Query();
        query.addCriteria(Criteria.where("userId").is(comment.getUserId()).and("itemId").is(comment.getItemId()));
        Update update = new Update()
                .set("comment",comment.getComment())
                .set("localDateTime",LocalDateTime.now());
        return mongoTemplate.updateFirst(query,update, Comment.class).wasAcknowledged();
    }
    @GetMapping("/spec/{name}")
    public List<ItemSpecVo> getSameSpec(@PathVariable("name") String name){
        List<ItemSpecVo> res = itemService.getItemSpec(name);
        return res;
    }


}
