package com.swd.ljdw.user.entity.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Data;

/**
 * tproclamat受通知用户表
 * @author 20438
 * @TableName tproclamat_recipients
 */
@TableName(value ="tproclamat_recipients")
@Data
public class ProclamatRecipients implements Serializable {
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联tproclamat表
     */
    @TableField(value = "proclamation_id")
    private Long proclamationId;

    /**
     * 企业id
     */
    @TableField(value = "recipient_id")
    private Long recipientId;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public ProclamatRecipients(Long proclamatId, Long recipient) {
        this.proclamationId = proclamatId;
        this.recipientId = recipient;
    }
}