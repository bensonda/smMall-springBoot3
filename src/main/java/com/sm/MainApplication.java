package com.sm;

import com.jd.platform.hotkey.client.ClientStarter;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;

import jakarta.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

@MapperScan(basePackages = "com.sm.mapper")
@SpringBootApplication
@EnableScheduling
public class MainApplication {

    public static void main(String[] args) {
        SpringApplication.run(MainApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initHotkey() {
        ClientStarter.Builder builder = new ClientStarter.Builder();
            ClientStarter starter = builder.setAppName("Hot").setEtcdServer("http://192.168.8.3:2379").build();
            starter.startPipeline();
    }

}