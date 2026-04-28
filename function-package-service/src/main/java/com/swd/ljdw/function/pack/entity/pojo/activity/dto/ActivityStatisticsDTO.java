package com.swd.ljdw.function.pack.entity.pojo.activity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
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
@ApiModel(value="ActivityStatisticsDTO", description="")
public class ActivityStatisticsDTO implements Serializable {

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
     * 类型：1.数量 2.金额
     */
    @ApiModelProperty(value = "类型：1.数量 2.金额")
    private Integer type;

    /**
     * 统计类别：
     * 1：点击7天限免弹窗中的开启守护按钮
     * 2：h5页面点击人数
     * 3：首页亲友守护按钮
     * 4：我的-亲友守护按钮
     * 5：添加好友页面点击微信邀请好友次数
     * 6：添加好友页面点击微信邀请好友人数
     * 7：受邀注册人数
     * 8：老用户-购买人数
     * 9：老用户-购买金额
     * 10：受邀用户-购买人数
     * 11：受邀用户-购买金额
     */
    @ApiModelProperty(value = "统计类别,1：点击7天限免弹窗中的开启守护按钮,2：h5页面点击人数,3：首页亲友守护按钮,4：我的-亲友守护按钮,5：添加好友页面点击微信邀请好友次数,6：添加好友页面点击微信邀请好友人数,7：受邀注册人数,8：老用户-购买人数,9：老用户-购买金额,10：受邀用户-购买人数,11：受邀用户-购买金额")
    private Integer category;

    /**
     * 数量
     */
    @ApiModelProperty(value = "数量")
    private Integer count;

    /**
     * 金额
     */
    @ApiModelProperty(value = "金额")
    private BigDecimal price;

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
