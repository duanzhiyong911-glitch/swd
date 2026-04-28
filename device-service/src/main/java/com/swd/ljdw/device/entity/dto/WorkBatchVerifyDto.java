package com.swd.ljdw.device.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkBatchVerifyDto {
    private List<String> imeis;

    private List<String> workType;

    private String imei;
}
