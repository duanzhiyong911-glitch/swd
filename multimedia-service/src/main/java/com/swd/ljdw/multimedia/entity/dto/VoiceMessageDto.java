package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *  分页查询历史录音指令Dto
 * @author LiuYadai
 * @date 2022/02/10
 */
@Data
@ApiModel("分页查询历史录音指令请求实体")
public class VoiceMessageDto {

    /** 车辆id */
    @ApiModelProperty(value = "车辆id", required = true)
    private Long carId;
    /** 录音指令的voiceMessageId */
    @ApiModelProperty(value = "录音指令的voiceMessageId, 和queryDirection必须同时传或同时不传")
    private Long voiceMessageId;
    /**
     * 标志位，用于标志查询的方向，默认为不包含当前voiceMessageId
     *      0：查询voiceMessageId以前的pageSize条数据
     *      1：查询voiceMessageId以后的pageSize条数据
     *      2：特殊情况——查询voiceMessageId以后的pageSize条数据（包含当前voiceMessageId）
     */
    @ApiModelProperty(value = "标志位，用于标志查询的方向，默认为不包含当前voiceMessageId, 和voiceMessageId必须同时传或同时不传。" +
            "0：查询voiceMessageId以前的pageSize条数据\n" +
            "1：查询voiceMessageId以后的pageSize条数据\n" +
            "2：特殊情况——查询voiceMessageId以后的pageSize条数据（包含当前voiceMessageId）")
    private Integer queryDirection;
    /** 每页数量 默认为20 */
    @ApiModelProperty(value = "每页数量 默认为20")
    private Integer pageSize;

    public Integer getPageSize() {
        if (pageSize != null) {
            return pageSize;
        }
        return 20;
    }

}
