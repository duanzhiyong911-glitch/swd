package com.swd.ljdw.device.entity.pojo.vo;

import lombok.Data;

import java.util.List;

@Data
public class PagableVO<T> {
    private List<T> data;
    private Integer total = 0;
}
