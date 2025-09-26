package com.sm.domain.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class HistoryItem implements Serializable {
    private String id;
    /**
     * SKU名称
     */
    private String name;

    /**
     * 价格（分）
     */
    private Integer price;
    /**
     * 商品图片
     */
    private String image;
    /**
     * 规格
     */
    private String spec;
}
