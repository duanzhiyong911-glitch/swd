package com.swd.ljdw.api.pojo.device;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @Description RemoteValidImeiResVo
 * @Author wangyi
 * @Date 2024-11-27
 */
@Data
@ApiModel("设备升级响应实体")
@NoArgsConstructor
@AllArgsConstructor
public class RemoteValidInfoResVo {
    @ApiModelProperty("批次id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long batchId;
    @ApiModelProperty("批次中设备数量")
    private Integer count;
    @ApiModelProperty(value = "版本id")
    private Long versionId;
    @ApiModelProperty(value = "是否终身：1.是 0.否")
    private Integer lifetime;
    @ApiModelProperty("无效续订设备信息列表")
    private List<RemoteInvalidInfoResDto> invalidList;
}
