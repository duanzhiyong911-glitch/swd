package com.swd.ljdw.commons.constant;


import java.util.Objects;

/**
 * @author Jaffer
 */

public enum ObjectTypeEnum{
    /**
     * 组织
     */
    ORGANIZATION(1),
    /**
     * 部门
     */
    DEPARTMENT(2),
    /**
     * 个人
     */
    PERSONAL(3);

    private Integer type;

    public Integer getType() {
        return type;
    }

    ObjectTypeEnum(Integer type) {
        this.type = type;
    }

    public boolean isMatch(Integer type) {
        return Objects.equals(this.type, type);
    }
}
