package com.swd.ljdw.function.pack.entity.pojo.activity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 实体对象
 *
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_pop_up_window")
public class PopUpWindow implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动id
     */
    @TableField("activity_id")
    private Long activityId;

    /**
     * 弹窗类型
1. 开启亲友守护弹窗
2. 服务过期弹窗
     */
    @TableField("window_type")
    private Integer windowType;

    /**
     * 弹框图片url
     */
    @TableField("img_url")
    private String imgUrl;

    /**
     * 点击按钮的行为 枚举 (0：无  1：跳转 h5 2：跳转到购买关联好友增值服务页面 3:跳转到关联好友页面)
     */
    @TableField("click_behavior")
    private Integer clickBehavior;

    /**
     * h5Url
     */
    @TableField("h5_url")
    private String h5Url;

    /**
     * 是否显示不再提示按钮(0.否 1.是)
     */
    @TableField("is_show_nopopupbutton")
    private Integer isShowNopopupbutton;

    /**
     * 是否仅弹一次(0.否 1.是)
     */
    @TableField("is_popup_once")
    private Integer isPopupOnce;

    /**
     * 是否点击按钮后不再弹出(0.否 1.是)
     */
    @TableField("is_nolongerpopup_whenclick")
    private Integer isNolongerpopupWhenclick;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;




}
