package com.swd.ljdw.alarm.entity.dto.req;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author lrk
 * @date 2025/3/26
 */
@Data
public class AlarmDetailExportTaskDeleteReq {

    @NotNull
    private Long id;

}
