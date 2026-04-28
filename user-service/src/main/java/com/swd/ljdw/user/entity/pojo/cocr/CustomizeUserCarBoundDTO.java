package com.swd.ljdw.user.entity.pojo.cocr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 定制用户设备绑定表
 *
 * @author : icxx
 * @since 2023-08-22
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="CustomizeUserCarBoundDTO", description="定制用户设备绑定解绑DTO")
public class CustomizeUserCarBoundDTO{

    /**
     * 被绑定的设备id
     */
    @ApiModelProperty(value = "被绑定的设备id")
    private Long carId;

    /**
     * imei
     */
    @ApiModelProperty(value = "imei")
    private String imei;

    /**
     * emailList
     */
    @ApiModelProperty(value = "emailList")
    private List<String> emailList;


    /**
     * userIdList
     */
    @ApiModelProperty(value = "userIdList")
    private List<String> userIdList;
}
