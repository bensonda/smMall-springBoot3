package com.sm.websocket;

import cn.hutool.json.JSONUtil;
import com.sm.common.utils.UserContext;
import com.sm.utils.SessionFactory;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.concurrent.ConcurrentHashMap;

public class WebSocketChannelHandle extends SimpleChannelInboundHandler<TextWebSocketFrame> {
    private static SessionFactory sessionFactory;
    private static RabbitTemplate rabbitTemplate;

    public static void setSessionFactory(SessionFactory sessionFactory) {
        WebSocketChannelHandle.sessionFactory = sessionFactory;
    }
    public static void setRabbitTemplate(RabbitTemplate rabbitTemplate) {
        WebSocketChannelHandle.rabbitTemplate = rabbitTemplate;
    }
    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, TextWebSocketFrame textWebSocketFrame) throws Exception {
        String json = textWebSocketFrame.text();
        Webtext bean = JSONUtil.toBean(json, Webtext.class);
//        System.out.println("读取内容："+bean.getMessage()+bean.getUserId()+bean.getToUserId());
        ConcurrentHashMap<Long, Channel> session = sessionFactory.getSession();
        if (bean.getUserId()!=null && bean.getToUserId()==null && !session.containsKey(bean.getUserId())){
            session.put(bean.getUserId(),channelHandlerContext.channel());
            UserContext.setUser(bean.getUserId());
        }

        if(bean.getToUserId()!=null && session.containsKey(bean.getToUserId())){
            Channel channel = session.get(bean.getToUserId());
            TextWebSocketFrame totext = new TextWebSocketFrame(json);
            rabbitTemplate.convertAndSend("msgExchange","msgKey",json,(msg)->{
                msg.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                return msg;
            });
            channel.writeAndFlush(totext);
        }else if(bean.getToUserId()!=null&&!session.containsKey(bean.getToUserId())){
            rabbitTemplate.convertAndSend("msgExchange","msgKey",json,(msg)->{
                msg.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                return msg;
            });
        }
    }

    @Override
    public void channelRegistered(ChannelHandlerContext ctx) throws Exception {
        System.out.println("建立新连接");
    }

    @Override
    public void channelUnregistered(ChannelHandlerContext ctx) throws Exception {
        System.out.println("断开连接");
        sessionFactory.getSession().remove(UserContext.getUser());
        UserContext.removeUser();
    }
}
