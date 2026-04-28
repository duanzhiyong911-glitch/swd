package com.swd.ljdw.multimedia.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;

/**
 * 测试媒体保存返回dto
 * @author ivanhuang
 */
@Data
@ApiModel("测试媒体保存返回参数")
@Validated
@AllArgsConstructor
@NoArgsConstructor
public class TestMediaSaveResDto implements Serializable {

    @ApiModelProperty(value = "测试媒体标识")
    @JsonProperty("mediaTestId")
    private Long mediaTestId;

    @ApiModelProperty(value = "测试媒体名称")
    @JsonProperty("mediaTestName")
    private String mediaTestName;

    @ApiModelProperty(value = "测试媒体描述")
    @JsonProperty("mediaTestDesc")
    private String mediaTestDesc;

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
