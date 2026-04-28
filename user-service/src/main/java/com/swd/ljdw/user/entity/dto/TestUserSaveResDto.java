package com.swd.ljdw.user.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;
import java.util.Date;

/**
 * 测试用户保存返回dto
 * @author ivanhuang
 */
@Data
@ApiModel("测试用户保存返回参数")
@Validated
@AllArgsConstructor
@NoArgsConstructor
public class TestUserSaveResDto implements Serializable {

    @ApiModelProperty(value = "测试用户标识")
    @JsonProperty("userTestId")
    private Long userTestId;

    @ApiModelProperty(value = "测试用户名称")
    @JsonProperty("userTestName")
    private String userTestName;

    @ApiModelProperty(value = "测试用户年龄")
    @JsonProperty("userTestAge")
    private Integer userTestAge;

    @ApiModelProperty(value = "测试用户描述")
    @JsonProperty("userTestDesc")
    private String userTestDesc;

    @ApiModelProperty(value = "创建时间")
    @JsonProperty("createTime")
    private String createTime;

    @ApiModelProperty(value = "最新更新时间")
    @JsonProperty("updateTime")
    private String updateTime;


}
