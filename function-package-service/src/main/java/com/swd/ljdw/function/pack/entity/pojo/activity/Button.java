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
@TableName("client_button")
public class Button implements Serializable {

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
     * 按钮图片url
     */
    @TableField("buttonimg_url")
    private String buttonimgUrl;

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
     * 按钮类型
1：轨迹回放
2：远程控制
3：防盗录音
4：围栏管理
5：数据统计
6：报警设置
7：增值服务
8：亲友守护
9：导航寻车
10：导航查 TA
11：远程查找
12：寻宠启示
13：开启亲友守护
14：立即订阅
     */
    @TableField("button_type")
    private Integer buttonType;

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

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;




}
