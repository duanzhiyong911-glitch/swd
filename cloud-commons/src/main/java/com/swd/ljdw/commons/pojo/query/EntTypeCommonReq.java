package com.swd.ljdw.commons.pojo.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Jaffer
 * 用于区分经销商、政企、服务商等组织类型共用方法的请求体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EntTypeCommonReq {
    /**
     * 组织id
     */
    private Long entId;
    /**
     * 企业类型
     */
    private Integer entType;
    /**
     * 部门id
     */
    private Long deptId;
    /**
     * 成员id
     */
    private Long employeeId;
}
