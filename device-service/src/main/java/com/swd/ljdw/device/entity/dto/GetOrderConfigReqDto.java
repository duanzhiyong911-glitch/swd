package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import com.swd.ljdw.device.constant.ClientType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/23
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("指令配置查询接口请求实体")
public class GetOrderConfigReqDto extends TimeRangePageDto {
    @ApiModelProperty("设备型号id")
    private Long machineTypeId;
    @ApiModelProperty("指令类型")
    private Integer orderType;
    @ApiModelProperty("指令名称翻译编码")
    private String orderTransCode;
    @ApiModelProperty("指令模板前缀")
    private String orderTemplatePrefix;
    @ApiModelProperty("适配范围列表， PC,IOS,ANDROID。不传默认所有范围")
    private List<ClientType> clientTypeList;

    private Integer clientTypeMask;

    public void setClientTypeList(List<ClientType> clientTypeList) {
        if (CollectionUtils.isEmpty(clientTypeList)) {
            return;
        }
        this.clientTypeList = clientTypeList;
        int temp = 0;
        for (ClientType clientType : clientTypeList) {
            temp = temp | clientType.getMask();
        }
        this.clientTypeMask = temp;
    }
}
