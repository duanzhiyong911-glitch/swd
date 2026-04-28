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
 * 测试通用保存返回dto
 * @author ivanhuang
 */
@Data
@ApiModel("测试通用保存返回参数")
@Validated
@AllArgsConstructor
@NoArgsConstructor
public class TestGeneralSaveResDto implements Serializable {

    @ApiModelProperty(value = "测试通用标识")
    @JsonProperty("generalTestId")
    private Long generalTestId;

    @ApiModelProperty(value = "测试通用名称")
    @JsonProperty("generalTestName")
    private String generalTestName;

    @ApiModelProperty(value = "测试通用描述")
    @JsonProperty("generalTestDesc")
    private String generalTestDesc;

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
