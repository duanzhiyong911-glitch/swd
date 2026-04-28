package com.swd.ljdw.function.pack.entity.pojo.Package;

import com.baomidou.mybatisplus.annotation.*;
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
@TableName("client_package_transfer_detail")
public class PackageTransferDetail implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 记录id
     */
    @TableField("record_id")
    private Long recordId;

    /**
     * 功能id
     */
    @TableField("func_id")
    private Long funcId;

    /**
     * 功能名称
     */
    @TableField("func_name")
    private String funcName;

    /**
     * 生效时间
     */
    @TableField("valid_time")
    private Date validTime;

    /**
     * 到期时间
     */
    @TableField("expire_time")
    private Date expireTime;

    /**
     * 剩余余量
     */
    @TableField("allowance")
    private String allowance;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;




}
