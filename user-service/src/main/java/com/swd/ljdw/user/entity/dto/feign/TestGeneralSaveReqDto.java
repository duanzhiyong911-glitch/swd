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
 * 测试通用保存请求dto
 * @author ivanhuang
 */
@Data
@ApiModel("测试通用保存请求参数")
@Validated
@AllArgsConstructor
@NoArgsConstructor
public class TestGeneralSaveReqDto implements Serializable {

    @ApiModelProperty(value = "测试通用名称", required = true)
    @JsonProperty(value = "name")
    private String name;

    @ApiModelProperty(value = "测试通用描述")
    @JsonProperty(value = "desc")
    private String desc;

    @ApiModelProperty(value = "是否删除")
    @JsonProperty(value = "deleted")
    private Integer deleted;

    @ApiModelProperty(value = "所属用户标识")
    @JsonProperty(value = "userId")
    private Long userId;
}
