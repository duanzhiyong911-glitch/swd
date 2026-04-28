package com.swd.ljdw.device.entity.dto.mid;

import lombok.Data;

/**
 * @author Jaffer
 */
@Data
public class ObjectDto {
    /**
     * 对象id
     */
    private Long objectId;
    /**
     * 对象类型
     */
    private Integer objectType;
    /**
     * 父级id
     */
    private Long parentId;
}
