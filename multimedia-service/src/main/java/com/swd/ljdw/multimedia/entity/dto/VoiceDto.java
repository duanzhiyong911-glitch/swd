package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *  查询录音Dto
 * @author LiuYadai
 * @date 2022/02/10
 */
@Data
@ApiModel("录音请求实体")
public class VoiceDto {

    @ApiModelProperty(value = "车辆编号")
    private Long carId;

    @ApiModelProperty(value = "IMEI号")
    private String imei;

    @ApiModelProperty(value = "录音指令的开始时间")
    private String startTime;

    @ApiModelProperty(value = "录音指令的结束时间")
    private String endTime;

    @ApiModelProperty(value = "录音文件编号")
    private String voiceId;

    @ApiModelProperty(value = "查询方向标志位（0：查询voiceId对应的recTime以前的pageSize条数据；" +
            "1：查询voiceId对应的recTime以后的pageSize条数据；" +
            "2：查询voiceId对应的recTime以后的pageSize条数据（包含当前voiceId））")
    private Integer queryDirection;

    @ApiModelProperty(value = "每页数量，默认为20")
    private Integer pageSize;

    @ApiModelProperty(value = "SQL排序：true为升序，false为降序")
    private Boolean asc;

    @ApiModelProperty(value = "录音品质：0.普通录音 1.高清录音")
    private Integer voiceQuality;

    @ApiModelProperty(value = "SQL排序（String）：asc、desc")
    private String ascString;

    @ApiModelProperty("逻辑删除：1.是 0.否")
    private Integer deleted;

    @ApiModelProperty(value = "平台唯一id")
    private String requestId;

    public Integer getPageSize() {
        if (pageSize != null) {
            return pageSize;
        }
        return 20;
    }

}
