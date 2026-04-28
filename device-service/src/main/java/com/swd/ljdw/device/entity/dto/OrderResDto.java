package com.swd.ljdw.device.entity.dto;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Data
@ApiModel(description = "指令")
public class OrderResDto {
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

    @ApiModelProperty("开关参数键 (用于指令下发)")
    private String switchParameterKey;
    @ApiModelProperty("子指令列表 (存在此参数则点击指令时展示子指令，和confirmMsg不会同时返回)")
    private List<OrderResDto> childOrderList;
    @ApiModelProperty("选中的子指令id")
    private String defaultChildOrderId;

    @ApiModelProperty(hidden = true)
    @JSONField(serialize = false)
    private List<String> childOrderPrefixList;


    public void addChildParameter(OrderResDto orderVo) {
        if (CollectionUtils.isEmpty(childOrderList)) {
            childOrderList = new LinkedList<>();
        }
        childOrderList.add(orderVo);
    }

    public void addChildOrderPrefixList(String orderLogKey) {
        List<String> orderPrefixList = JSONObject.parseArray(orderLogKey, String.class);
        if (CollectionUtils.isEmpty(orderPrefixList)) {
            return;
        }
        if (CollectionUtils.isEmpty(childOrderPrefixList)) {
            childOrderPrefixList = orderPrefixList;
        } else {
            childOrderPrefixList.addAll(orderPrefixList);
        }
    }
}
