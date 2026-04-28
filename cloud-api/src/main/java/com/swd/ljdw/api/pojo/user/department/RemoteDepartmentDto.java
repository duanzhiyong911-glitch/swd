package com.swd.ljdw.api.pojo.user.department;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2024/3/8
 */
@Data
public class RemoteDepartmentDto {
    private Long deptId;
    private Long entId;
    private String deptName;
    private Integer deptType;
    private Long parentId;
    private Integer deptLevel;
    private String parentLink;
    private Boolean subAlarm;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
