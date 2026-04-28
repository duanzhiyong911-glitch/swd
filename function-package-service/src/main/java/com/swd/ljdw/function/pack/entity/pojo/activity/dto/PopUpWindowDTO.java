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
 * @version 1.0
 * @since 2023-10-13
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "PopUpWindowDTO", description = "")
public class PopUpWindowDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 活动id
     */
    @ApiModelProperty(value = "活动id")
    private Long activityId;

    /**
     * 弹窗类型
     * 1. 开启亲友守护弹窗
     * 2. 立即订阅
     */
    @ApiModelProperty(value = "弹窗类型 1. 开启亲友守护弹窗 2. 立即订阅")
    private Integer windowType;

    /**
     * 弹框图片url
     */
    @ApiModelProperty(value = "弹框图片url")
    private String imgUrl;

    /**
     * 点击按钮的行为 枚举 (0：无  1：跳转 h5 2：跳转到购买关联好友增值服务页面 3:跳转到关联好友页面)
     */
    @ApiModelProperty(value = "点击按钮的行为 枚举 (0：无  1：跳转 h5 2：跳转到购买关联好友增值服务页面 3:跳转到关联好友页面)")
    private Integer clickBehavior;

    /**
     * h5Url
     */
    @ApiModelProperty(value = "h5Url")
    private String h5Url;

    /**
     * 是否显示不再提示按钮(0.否 1.是)
     */
    @ApiModelProperty(value = "是否显示不再提示按钮(0.否 1.是)")
    private Integer isShowNopopupbutton;

    /**
     * 是否仅弹一次(0.否 1.是)
     */
    @ApiModelProperty(value = "是否仅弹一次(0.否 1.是)")
    private Integer isPopupOnce;

    /**
     * 是否点击按钮后不再弹出(0.否 1.是)
     */
    @ApiModelProperty(value = "是否点击按钮后不再弹出(0.否 1.是)")
    private Integer isNolongerpopupWhenclick;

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
