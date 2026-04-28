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
@ApiModel(value="BuriedSceneDTO", description="")
public class BuriedSceneDTO implements Serializable {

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

    @ApiModelProperty(value = "布局类型")
    private Integer layoutType;

    /**
     * 布局id
     */
    @ApiModelProperty(value = "布局id")
    private Long layoutId;

    /**
     * 埋点场景
1： 开启亲友守护
     */
    @ApiModelProperty(value = "埋点场景,1： 开启亲友守护")
    private Integer buriedScene;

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
