package com.swd.ljdw.user.entity.pojo.cocr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;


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
@ApiModel(value="CustomizeUserCarBoundVo", description="定制用户设备绑定表")
public class CustomizeUserCarBoundVO {
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private String id;

    /**
     * 定制用户id
     */
    @ApiModelProperty(value = "定制用户id")
    private String userId;

    /**
     * 被绑定的设备id
     */
    @ApiModelProperty(value = "被绑定的设备id")
    private Long carId;

    /**
     * 是否绑定;1.是 0.否
     */
    @ApiModelProperty(value = "是否绑定;1.是 0.否")
    private Integer isBound;

    /**
     * 昵称
     */
    @ApiModelProperty(value = "昵称")
    private String nickName;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    @ApiModelProperty(value = "定制用户名称")
    private String userName;

    @ApiModelProperty(value = "邮箱")
    private String email;
}
