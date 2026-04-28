package com.swd.ljdw.user.entity.po;

import com.swd.ljdw.user.config.SnowFlakeComponent;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * @author LSY
 * @since 2023/12/1
 */
@Data
public class DepartmentEmployee {
    private Long id;
    private Long deptId;
    private Long employeeId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public void createNow() {
        setId(SnowFlakeComponent.getInstance().nextId());
        LocalDateTime utcNow = LocalDateTime.now(ZoneOffset.UTC);
        setCreateTime(utcNow);
        setUpdateTime(utcNow);
    }
}
