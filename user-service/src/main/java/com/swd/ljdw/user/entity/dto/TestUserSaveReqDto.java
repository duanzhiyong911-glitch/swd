package com.swd.ljdw.user.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.validation.annotation.Validated;
import java.io.Serializable;

/**
 * 测试用户保存请求dto
 * @author ivanhuang
 */
@Data
@ApiModel("测试用户保存请求参数")
@Validated
@AllArgsConstructor
@NoArgsConstructor
public class TestUserSaveReqDto implements Serializable {

    @ApiModelProperty(value = "测试用户名称", required = true)
    @JsonProperty(value = "name")
    private String name;

    @ApiModelProperty(value = "测试用户年龄")
    @JsonProperty(value = "age")
    private Integer age;

    @ApiModelProperty(value = "测试用户描述")
    @JsonProperty(value = "desc")
    private String desc;

    @ApiModelProperty(value = "是否删除")
    @JsonProperty(value = "deleted")
    private Integer deleted;

    @ApiModelProperty(value = "测试设备名称", required = true)
    @JsonProperty(value = "deviceName")
    private String deviceName;

    @ApiModelProperty(value = "测试设备描述")
    @JsonProperty(value = "deviceDesc")
    private String deviceDesc;

//    @ApiModelProperty(value = "测试定位名称", required = true)
//    @JsonProperty(value = "locationName")
//    private String locationName;
//
//    @ApiModelProperty(value = "测试定位描述")
//    @JsonProperty(value = "locationDesc")
//    private String locationDesc;

//    @ApiModelProperty(value = "测试媒体名称", required = true)
//    @JsonProperty(value = "mediaName")
//    private String mediaName;
//
//    @ApiModelProperty(value = "测试媒体描述")
//    @JsonProperty(value = "mediaDesc")
//    private String mediaDesc;

//    @ApiModelProperty(value = "测试支付名称", required = true)
//    @JsonProperty(value = "payName")
//    private String payName;
//
//    @ApiModelProperty(value = "测试支付描述")
//    @JsonProperty(value = "payDesc")
//    private String payDesc;

//    @ApiModelProperty(value = "测试通用名称", required = true)
//    @JsonProperty(value = "generalName")
//    private String generalName;
//
//    @ApiModelProperty(value = "测试通用描述")
//    @JsonProperty(value = "generalDesc")
//    private String generalDesc;

}
