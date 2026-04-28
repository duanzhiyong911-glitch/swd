package com.swd.ljdw.user.entity.po;

import com.swd.ljdw.commons.constant.DepartmentConstant;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.base.core.exception.BaseException;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/11/20
 */
@Data
@NoArgsConstructor
public class Department {
    private Long deptId;
    private Long entId;
    private String deptName;
    private Long parentId;
    private Integer deptLevel;
    private String parentLink;
    private Boolean subAlarm;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 根节点的父部门，仅用于占位 */
    public static final Department ROOT_PARENT = new Department(DepartmentConstant.ROOT_PARENT_ID, 0, StringUtils.EMPTY);

    private Department(Long deptId, Integer deptLevel, String parentLink) {
        this.deptId = deptId;
        this.deptLevel = deptLevel;
        this.parentLink = parentLink;
    }

    public void setParent(Department parent) {
        if (Objects.isNull(parent)) {
            parent = ROOT_PARENT;
        }
        checkParent(parent);
        setParentId(parent.getDeptId());
        setParentLink(calParentLink(parent));
        setDeptLevel(parent.getDeptLevel() + 1);
    }

    private void checkParent(Department parent) {
        if (Objects.isNull(parent)
                || Objects.isNull(parent.getDeptId())
                || Objects.isNull(parent.getParentLink())
                || Objects.isNull(parent.getDeptLevel())) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
    }

    private String calParentLink(Department parent) {
        String parentParentLink = parent.getParentLink();
        return parentParentLink + getDeptId() + "." ;
    }

    public void createNow() {
        setDeptId(SnowFlakeComponent.getInstance().nextId());
        LocalDateTime utcNow = LocalDateTime.now(ZoneOffset.UTC);
        setCreateTime(utcNow);
        setUpdateTime(utcNow);
        setSubAlarm(Boolean.FALSE);
    }
}
