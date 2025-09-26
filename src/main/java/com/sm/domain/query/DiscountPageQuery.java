package com.sm.domain.query;

import com.sm.domain.po.Discount;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiscountPageQuery {
    Long total;
    List<Discount> list;
}
