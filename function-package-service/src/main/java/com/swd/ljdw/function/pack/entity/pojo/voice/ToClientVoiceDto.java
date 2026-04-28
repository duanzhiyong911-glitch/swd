package com.swd.ljdw.function.pack.entity.pojo.voice;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-获取录音列表（仅录音文件）入参实体
 * @Author ldy
 * @Since 2022/11/16 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientVoiceDto {

    @ApiModelProperty(value = "设备id")
    private Long carId;

    @ApiModelProperty(value = "录音指令的开始时间")
    private String startTime;

    @ApiModelProperty(value = "录音指令的结束时间")
    private String endTime;

    @ApiModelProperty(value = "录音id")
    private String voiceId;
    /**
     * 标志位，用于标志查询的方向，默认为不包含当前voiceId
     *      0：查询voiceId对应的recTime以前的pageSize条数据
     *      1：查询voiceId对应的recTime以后的pageSize条数据
     *      2：特殊情况——查询voiceId对应的recTime以后的pageSize条数据（包含当前voiceId）
     */
    @ApiModelProperty(value = "标志位，用于标志查询的方向，默认为不包含当前voiceId")
    private Integer queryDirection;


    @ApiModelProperty(value = "每页数量")
    private Integer pageSize;

    @ApiModelProperty(value = "sql顺序：asc、desc")
    private Boolean asc;

    @ApiModelProperty(value = "录音品质：0普通录音，1高清录音")
    private Integer voiceQuality;

    public Integer getPageSize() {
        if (pageSize != null) {
            return pageSize;
        }
        return 20;
    }
}
