package com.swd.ljdw.function.pack.entity.pojo.instruction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;

/**
 * @Description C端APP-搜索和查询指令记录  返参
 * @Author ldy
 * @Since 2022/11/23 14:25
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientInstructionOrderLogVo {


    @ApiModelProperty(value = "流水号")
    private String serNO;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "IMEI")
    private String imei;

    @ApiModelProperty(value = "设备编号")
    private String machineName;

    @ApiModelProperty(value = "车牌号")
    private String carNO;

    @ApiModelProperty(value = "指令类型 （0查询指令；1设置指令；2控制指令）")
    private String orderType;

    @ApiModelProperty(value = "指令名称")
    private String orderName;

    @ApiModelProperty(value = "指令内容")
    private String orderValue;

    @ApiModelProperty(value = "发送类型（0在线指令；1离线指令）")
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

    @ApiModelProperty(value = "逻辑删除 0 可用， 1： 逻辑删除")
    private Boolean deleteFlag;

    @ApiModelProperty(value = "sim卡号")
    private String simNO;

    @ApiModelProperty(value = "车辆类型")
    private Integer carType;

    @ApiModelProperty(value = "paramKv")
    private Map<String,String> paramKv;
}
