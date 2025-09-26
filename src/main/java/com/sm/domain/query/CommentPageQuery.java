package com.sm.domain.query;

import com.sm.domain.po.Comment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommentPageQuery {
    Long total;
    List<Comment> list;
}
