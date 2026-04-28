package com.swd.ljdw.function.pack.entity.pojo.Package;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 实体对象
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("client_package_transfer_record")
@Builder
public class PackageTransferRecord implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 旧设备id
     */
    @TableField("old_car_id")
    private Long oldCarId;

    /**
     * 旧设备号
     */
    @TableField("old_imei")
    private String oldImei;

    /**
     * 新设备id
     */
    @TableField("new_car_id")
    private Long newCarId;

    /**
     * 新设备号
     */
    @TableField("new_imei")
    private String newImei;

    /**
     * 操作用户id
     */
    @TableField("operate_user_id")
    private Long operateUserId;

    /**
     * 操作用户
     */
    @TableField("operate_user")
    private String operateUser;

    /**
     * 操作账号
     */
    @TableField("operate_account")
    private String operateAccount;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /**
     * 逻辑删除(0.未删除，1.已删除)
     */
    @TableField("deleted")
    private Integer deleted;




}
