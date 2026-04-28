package com.swd.ljdw.location.entity.dto.third;

import lombok.Data;

import java.util.List;

@Data
public class PagableVO<T> {
    private List<T> data;
    private Integer total = 0;
}
