package com.swd.ljdw.commons.pojo.business;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PageVO<T> {

    private List<T> data;
    private long total;

    public PageVO(List<T> data) {
        this.data = data;
    }
}
