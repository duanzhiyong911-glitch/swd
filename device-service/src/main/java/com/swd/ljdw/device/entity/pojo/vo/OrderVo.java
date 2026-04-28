package com.swd.ljdw.device.entity.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Data
@ApiModel(description = "指令")
public class OrderVo {
    @ApiModelProperty("指令id")
    private String orderId;
    @ApiModelProperty("控制类型 (用于指令下发 0:查询指令 1:设置指令 2:控制指令 3:录音 4:自定义 5:远程抓拍)")
    private Integer controlType;
    @ApiModelProperty("指令名称")
    private String orderName;
    @ApiModelProperty("指令备注")
    private String remark;
    @ApiModelProperty("指令排序")
    private Integer sort;
    @ApiModelProperty("仅是开关 (用于app指令列表直接展示仅有开关的指令按钮)")
    private Boolean onlySwitch;
    @ApiModelProperty("开关回显值 (用于app指令列表仅有开关的指令按钮回显值)")
    private String switchEchoValue;
    @ApiModelProperty("无参数指令二次确认提示语 (存在此参数则二次弹窗确认否则调用指令参数接口获取指令参数)")
    private String confirmMsg;
}
