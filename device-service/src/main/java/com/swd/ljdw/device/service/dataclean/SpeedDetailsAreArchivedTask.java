package com.swd.ljdw.device.service.dataclean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpeedDetailsAreArchivedTask {
    // imei集合
    private List<String> imeis;
    // 开始时间
    private String startTime;
    // 结束时间
    private String endTime;
}
