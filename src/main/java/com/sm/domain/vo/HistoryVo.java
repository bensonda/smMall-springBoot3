package com.sm.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class HistoryVo implements Serializable {
    private List<HistoryItem> list;
    private Long total;

    public HistoryVo(List<HistoryItem> histories, Long total) {
        this.list=histories;
        this.total=total;
    }
}
