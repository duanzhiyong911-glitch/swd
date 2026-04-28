package com.swd.ljdw.commons.pojo.sync;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Description EnterpriseJoin
 * @Author wangyi
 * @Date 2025-01-18
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnterpriseJoin {
    private Long entId;
    private String parentLink;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
