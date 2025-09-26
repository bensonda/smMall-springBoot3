package com.sm.utils;

import io.netty.channel.Channel;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionFactory {
    private ConcurrentHashMap<Long,Channel> map = new ConcurrentHashMap<>();
    public ConcurrentHashMap<Long, Channel> getSession(){
        return this.map;
    }
}
