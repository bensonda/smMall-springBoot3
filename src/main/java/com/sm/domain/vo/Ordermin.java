package com.sm.domain.vo;

import lombok.Data;

import java.io.Serializable;
@Data
public class Ordermin implements Serializable {
    /**
     * 购买数量
     */
    private Integer num;

    /**
     * 商品标题
     */
    private String name;

    /**
     * 商品动态属性键值集
     */
    private String spec;

    /**
     * 价格,单位：分
     */
    private Integer price;

    /**
     * 商品图片
     */
    private String image;
}
