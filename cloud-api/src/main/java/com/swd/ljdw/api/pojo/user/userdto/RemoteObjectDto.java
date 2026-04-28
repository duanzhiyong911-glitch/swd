package com.swd.ljdw.api.pojo.user.userdto;

import lombok.Data;

/**
 * @author Jaffer
 */
@Data
public class RemoteObjectDto {
    /**
     * 对象id
     */
    private Long objectId;
    /**
     * 父级id
     */
    private Long parentId;
}
