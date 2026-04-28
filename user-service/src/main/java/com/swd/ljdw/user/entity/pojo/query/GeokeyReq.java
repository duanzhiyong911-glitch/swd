package com.swd.ljdw.user.entity.pojo.query;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * key 查询
 * @author: saiuna
 * @Date: 2021/1/12  13:42
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GeokeyReq extends BaseReq {

    @ApiModelProperty(value = "用户账号（弃用，请使用UserId）")
    private String userName;

    @ApiModelProperty(value = "客户端类型")
    private Integer clientType;

    @ApiModelProperty(value = "key名称")
    private String name;

    @ApiModelProperty(value = "平台代码")
    private Integer platformCode;

    @ApiModelProperty(value = "是否停用")
    private Boolean stop;

    @ApiModelProperty(value = "Key的归属平台：1、腾讯；2、谷歌；3、百度；4、其它平台;5、PICKPOINT")
    private Integer addressParsePlatform;

    @ApiModelProperty(value = "1定制,0非定制")
    private Integer custom;

//    @ApiModelProperty(value = "用户id")
//    private Long userId;

//    @ApiModelProperty(value = "组织ID")
//    private Long entId;

    @ApiModelProperty(value = "查询用户类型，0：目标客户，1：配置客户")
    private Integer searchType;

    @ApiModelProperty(value = "查询页面，0：GOOGLE API，1：GeoKey管理")
    private Integer searchPage;

}
