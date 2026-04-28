package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 16:30
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarAddReqDto implements Serializable {

    private static final long serialVersionUID = -2839440838516252683L;

    @ApiModelProperty("目标客户id")
    private Long targetEntId;

    @ApiModelProperty("导入信息集合")
    private List<Import> importList;

    @ApiModelProperty("平台服务时间")
    private String platformTime;

    @ApiModelProperty("设备类型")
    private Integer machineType;

    @ApiModelProperty("点卡类型")
    private Integer cardType;

    @ApiModelProperty("功能包类型")
    private Integer funcPackType;
    @ApiModelProperty("功能包id")
    private Long funcPackId;

    @ApiModelProperty("备注")
    private String remark;

    @Data
    @ApiModel("导入信息")
    public static class Import {
        @ApiModelProperty("imei号")
        private String imei;
        @ApiModelProperty("iccid")
        private String iccid;
    }
}
