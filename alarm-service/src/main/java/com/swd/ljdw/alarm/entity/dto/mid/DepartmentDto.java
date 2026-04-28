package com.swd.ljdw.alarm.entity.dto.mid;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2023/11/20
 */
@Data
@NoArgsConstructor
public class DepartmentDto {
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
