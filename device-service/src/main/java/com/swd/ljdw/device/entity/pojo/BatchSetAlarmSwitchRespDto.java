package com.swd.ljdw.device.entity.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * The typeEnm Batch set alarm switch resp dto.
 *
 * @author icxx
 * @version 1.0
 * @since 2023 -10-13 11:29:19
 */
@Data
public class BatchSetAlarmSwitchRespDto {

    /**
     * The Success count.
     */
    @ApiModelProperty("成功数量")
    private Integer successCount;
    /**
     * The Fail count.
     */
    @ApiModelProperty("失败数量")
    private Integer failCount;
    /**
     * The Imei.
     */
    @ApiModelProperty("失败imei列表")
    private List<String> imeis;
    /**
     * The Msg.
     */
    @ApiModelProperty("失败提示列表跟imeis顺序保持一致")
    private List<String> msgs;
}
