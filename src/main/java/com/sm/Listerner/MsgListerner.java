package com.sm.Listerner;

import cn.hutool.json.JSONUtil;
import com.sm.websocket.Webtext;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MsgListerner {
    private final MongoTemplate mongoTemplate;
    @RabbitListener(queues = "msgQueue")
    public void saveMsg(String s){
        Webtext bean = JSONUtil.toBean(s, Webtext.class);
        mongoTemplate.insert(bean);
    }
}
