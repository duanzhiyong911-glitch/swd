package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lrk
 * @date 2025/3/18
 */
@Data
public class EventCenterHandleReq {

    @NotEmpty
    @ApiModelProperty("事件")
    private List<AlarmItem> alarmItems;

    @NotNull
    @ApiModelProperty("处理方式")
    private Integer handleType;

    @NotNull
    @ApiModelProperty("处理结果")
    private Integer handleResult;

    @ApiModelProperty("备注")
    private String handleRemark;

    @Data
    public static class AlarmItem {
        private String alarmId;
        private Long carId;
        private String handleTime;
    }

}
