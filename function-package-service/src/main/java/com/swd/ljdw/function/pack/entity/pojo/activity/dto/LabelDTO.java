package com.swd.ljdw.function.pack.entity.pojo.activity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;


/**
 * 数据对象
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="LabelDTO", description="")
public class LabelDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    private Long id;

    /**
     * 活动id
     */
    @ApiModelProperty(value = "活动id")
    private Long activityId;

    /**
     * 图片url
     */
    @ApiModelProperty(value = "图片url")
    private String labelimgUrl;

    /**
     * 列表项类型
1：绑定设备
2：亲友守护
3：订单列表
4：权限授权
5：修改密码
6：设置密码
7：我的服务商
     */
    @ApiModelProperty(value = "列表项类型,1：绑定设备,2：亲友守护,3：订单列表,4：权限授权,5：修改密码,6：设置密码,7：我的服务商")
    private Integer rowType;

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




}
