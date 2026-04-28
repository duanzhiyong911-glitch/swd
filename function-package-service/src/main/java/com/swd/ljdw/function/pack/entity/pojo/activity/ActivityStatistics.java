package com.swd.ljdw.function.pack.entity.pojo.activity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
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
@TableName("client_activity_statistics")
public class ActivityStatistics implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动id
     */
    @TableField("activity_id")
    private Long activityId;

    /**
     * 类型：1.数量 2.金额
     */
    @TableField("type")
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
    @TableField("category")
    private Integer category;

    /**
     * 数量
     */
    @TableField("count")
    private Integer count;

    /**
     * 金额
     */
    @TableField("price")
    private BigDecimal price;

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
