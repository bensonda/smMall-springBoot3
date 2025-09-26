package com.sm.config;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MsgMqConfig {

    @Bean("msgExchange")
    public DirectExchange exchange(){return new DirectExchange("msgExchange");}
    @Bean("msgQueue")
    public Queue queue(){return QueueBuilder.durable("msgQueue").build();}

    @Bean
    public Binding msgBinding(@Qualifier("msgQueue") Queue queue,@Qualifier("msgExchange") DirectExchange exchange){
        return BindingBuilder.bind(queue).to(exchange).with("msgKey");
    }
}
