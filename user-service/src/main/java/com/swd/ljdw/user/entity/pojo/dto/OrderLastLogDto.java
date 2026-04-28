package com.swd.ljdw.user.entity.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description 最后一条指令记录
 * @Author ZCone
 * @Since 2023/5/24 18:17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderLastLogDto {

    /**
     * 车辆id
     */
    private Long carId;

    /**
     * 指令记录
     */
    private List<String> orderValueList;

}
