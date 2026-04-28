package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/28 19:27
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteOrderLogResDto {

    @ApiModelProperty(value = "流水号")
    private String serNO;
    @ApiModelProperty(value = "归属id类型")
    private Integer fkIdType;
    @ApiModelProperty(value = "归属id")
    private Long fkId;
    @ApiModelProperty(value = "车辆id")
    private Long carId;
    @ApiModelProperty(value = "IMEI")
    private String imei;
    @ApiModelProperty(value = "设备编号")
    private String machineName;
    @ApiModelProperty(value = "车牌号")
    private String carNO;
    @ApiModelProperty(value = "指令类型 （0查询指令；1设置指令；2控制指令；3.录音指令）")
    private String orderType;
    @ApiModelProperty(value = "指令名称")
    private String orderName;
    @ApiModelProperty(value = "指令内容")
    private String orderValue;
    @ApiModelProperty(value = "发送类型（0在线指令；1离线指令）")
    private Integer sendType;
    @ApiModelProperty(value = "终端回复")
    private String response;
    @ApiModelProperty(value = "指令状态：0：发送失败 1：已失效 2：已下发 3：执行成功 4：执行失败 5：已发送无应答")
    private Integer state;
    @ApiModelProperty(value = "发送时间")
    private String sendTime;
    @ApiModelProperty(value = "回复时间")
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
    @ApiModelProperty(value = "键值对参数值k1=v1;k2=v2")
    private Map<String,String> paramKv;
    @ApiModelProperty(value = "附件批次Id")
    private String attachmentBatchId;
    @ApiModelProperty(value = "附件列表")
    private List<Attachment> attachments;
    @ApiModelProperty(value = "录音类型：-1.默认值 0.手动录音 1.开启自动录音 2.关闭自动录音")
    private Integer voiceType;
    @ApiModelProperty(value = "附件状态：0:正常，1：已删除")
    private Integer attachmentStatus = 0;

}
