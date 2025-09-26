package com.sm.websocket;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@CompoundIndex(name = "user_pair_idx",def = "{'userId':1,'toUserId:1'}")
@Document(collection = "msgHistory")
public class Webtext implements Serializable {
    @org.springframework.data.annotation.Id
    private String id;
    private Long userId;
    private Long toUserId;
    private String message;
    private LocalDateTime localDateTime;
    public Webtext(Long userId,Long toUserId, String message,LocalDateTime localDateTime){
        this.userId = userId;
        this.toUserId = toUserId;
        this.message=message;
        this.localDateTime = localDateTime;
    }
}
