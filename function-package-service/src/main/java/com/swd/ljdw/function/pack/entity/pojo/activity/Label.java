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
@TableName("client_label")
public class Label implements Serializable {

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
     * 图片url
     */
    @TableField("labelimg_url")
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
    @TableField("row_type")
    private Integer rowType;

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
