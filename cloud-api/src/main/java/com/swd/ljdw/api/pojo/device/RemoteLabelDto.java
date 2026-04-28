package com.swd.ljdw.api.pojo.device;

import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
public class RemoteLabelDto {

    /**
     * 主键id
     */
    private Long labelId;

    /**
     * 标签机载id
     */
    private String tagId;

    /**
     * 子标签昵称
     */
    private String tagName;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 更新时间
     */
    private String updateTime;


}
