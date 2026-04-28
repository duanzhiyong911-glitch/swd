package com.swd.ljdw.user.entity.pojo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 公告-用户已读
 * @author: saiuna
 * @Date: 2020/12/18  15:34
 */
@Data
@ToString
@NoArgsConstructor
public class ProclamatRead implements Serializable {
    /**
     * 主键id
     */
    private Long readId;

    /**
     * 公告id
     */
    private Long proclamatId;

    /**
     * 归属id
     */
    private Long fkId;

    /**
     * fkId类型
     */
    private Integer fkIdType;

    /**
     * 是否已读标记: 1.是 0.否
     */
    private Boolean readFlag;

    /**
     * 逻辑删除
     */
    private Boolean disabled;

    /**
     * 是否还需提示：1-需要提示 0-无需提示
     */
    private Boolean remindFlag;

    private static final long serialVersionUID = 1L;



    public ProclamatRead(Long proclamatId, Long fkId, Integer fkIdType, Boolean readFlag, Boolean disabled, Boolean remindFlag) {
        this.proclamatId = proclamatId;
        this.fkId = fkId;
        this.fkIdType = fkIdType;
        this.readFlag = readFlag;
        this.disabled = disabled;
        this.remindFlag = remindFlag;
    }

}