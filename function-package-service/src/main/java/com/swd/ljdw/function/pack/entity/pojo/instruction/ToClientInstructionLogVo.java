package com.swd.ljdw.function.pack.entity.pojo.instruction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @Description C端APP-指令记录返参
 * @Author ZCone
 * @Since 2022/11/16 17:09
 */
@Data
public class ToClientInstructionLogVo {

    @ApiModelProperty(value = "流水号")
    private String serNO;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "车牌号")
    private String carNO;

    @ApiModelProperty(value = "指令类型：0.查询指令 1.设置指令 2.控制指令")
    private String orderType;

    @ApiModelProperty(value = "指令名称")
    private String orderName;

    @ApiModelProperty(value = "指令内容")
    private String orderValue;

    @ApiModelProperty(value = "发送类型：0.在线指令 1.离线指令")
    private Integer sendType;

    @ApiModelProperty(value = "终端回复")
    private String response;

    @ApiModelProperty(value = "0：发送失败 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答")
    private Integer state;

    @ApiModelProperty(value = "发送时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String sendTime;

    @ApiModelProperty(value = "回复时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String respTime;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "以键值对保存参数值k1=v1;k2=v2")
    private String paramKeyValue;

//    @ApiModelProperty(value = "逻辑删除：0.可用 1.逻辑删除")
//    private Boolean deleteFlag;
//
//    @ApiModelProperty(value = "sim卡号")
//    private String simNO;
//
//    @ApiModelProperty(value = "车辆类型")
//    private Integer carType;

    @ApiModelProperty(value = "参数键值对")
    private Map<String, String> paramKv;
}
