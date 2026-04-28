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
@ApiModel(value="ButtonDTO", description="")
public class ButtonDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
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
     * 按钮图片url
     */
    @ApiModelProperty(value = "按钮图片url")
    private String buttonimgUrl;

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
    @ApiModelProperty(value = "按钮类型,1：轨迹回放,2：远程控制,3：防盗录音,4：围栏管理,5：数据统计,6：报警设置,7：增值服务,8：亲友守护,9：导航寻车,10：导航查 TA,11：远程查找,12：寻宠启示,13：开启亲友守护,14：立即订阅")
    private Integer buttonType;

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
