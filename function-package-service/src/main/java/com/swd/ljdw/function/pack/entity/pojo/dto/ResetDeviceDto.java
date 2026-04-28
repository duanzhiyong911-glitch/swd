package com.swd.ljdw.function.pack.entity.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yanzu
 * @description 设备重置入参
 * @create 2023-08-30 16:28
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResetDeviceDto {

    private Integer userType;

    private Long userId;

    private List<String> imeiArray;

    private Long clientPackId;
}
