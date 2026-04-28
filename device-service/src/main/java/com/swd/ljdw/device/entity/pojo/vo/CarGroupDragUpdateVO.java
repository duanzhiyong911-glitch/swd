package com.swd.ljdw.device.entity.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarGroupDragUpdateVO {
    private Long userId;
    private Integer minSort;
    private Integer maxSort;
}
