package com.swd.ljdw.location.entity.dto.third;

import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 上下级
 *
 * @author: saiuna
 * @Date: 2020/11/23  9:54
 */
public class GroupAuthVo {
    /**
     * 父级
     */
    @ApiModelProperty(value = "子级ID")
    private List<Long> parentIds;

    /**
     * 子集
     */
    @ApiModelProperty(value = "子级ID")
    private Long subId;

    public List<Long> getParentIds() {
        return parentIds;
    }

    public void setParentIds(List<Long> parentIds) {
        this.parentIds = parentIds;
    }

    public Long getSubId() {
        return subId;
    }

    public void setSubId(Long subId) {
        this.subId = subId;
    }
}
