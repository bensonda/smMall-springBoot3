package com.sm.domain.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@CompoundIndex(def = "{'userId':1,'itemId’:1}")
//@Document(collation = "history")
@Document(collection = "comment")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Comment {
    @org.springframework.data.annotation.Id
    private String id;
    private Long userId;
    private String username;
    private Long orderId;
    private Long itemId;
    private String comment;
    private LocalDateTime localDateTime;
    public Comment(Long userId,Long orderId,Long itemId,String comment){
        this.userId = userId;
        this.itemId = itemId;
        this.orderId = orderId;
        this.comment = comment;
        this.localDateTime=LocalDateTime.now();
    }
}
