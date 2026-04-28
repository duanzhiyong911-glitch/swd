package com.swd.ljdw.general.entity.pojo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author zcone
 */
@Data
public class Department {
    private Long deptId;
    private Long entId;
    private String deptName;
    private Integer deptType;
    private Long parentId;
    private Integer deptLevel;
    private String parentLink;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
