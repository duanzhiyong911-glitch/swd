package com.swd.ljdw.user.entity.dto.feign;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;

/**
 * 测试设备保存返回dto
 * @author ivanhuang
 */
@Data
@ApiModel("测试设备保存返回参数")
@Validated
@AllArgsConstructor
@NoArgsConstructor
public class TestDeviceSaveResDto implements Serializable {

    @ApiModelProperty(value = "测试设备标识")
    @JsonProperty("deviceTestId")
    private Long deviceTestId;

    @ApiModelProperty(value = "测试设备名称")
    @JsonProperty("deviceTestName")
    private String deviceTestName;

    @ApiModelProperty(value = "测试设备描述")
    @JsonProperty("deviceTestDesc")
    private String deviceTestDesc;

    @ApiModelProperty(value = "创建时间")
    @JsonProperty("createTime")
    private String createTime;

    @ApiModelProperty(value = "最新更新时间")
    @JsonProperty("updateTime")
    private String updateTime;

    @ApiModelProperty(value = "所属用户标识")
    @JsonProperty(value = "userTestId")
    private Long userTestId;


}
