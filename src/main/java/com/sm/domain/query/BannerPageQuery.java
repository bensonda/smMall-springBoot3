package com.sm.domain.query;

import com.sm.domain.po.Img;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BannerPageQuery {
    Long total;
    List<Img> list;
}
