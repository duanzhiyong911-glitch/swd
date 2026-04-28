package com.swd.ljdw.commons.pojo;

import lombok.Data;

import java.util.List;

/**
 * @author Jaffer
 * 数据权限
 */
@Data
public class DataPermissions {
    /**
     * 部门列表
     */
    private List<Long> deptIds;
    /**
     * 组织列表, 不包含所属组织id
     */
    private List<Long> entIds;
}
