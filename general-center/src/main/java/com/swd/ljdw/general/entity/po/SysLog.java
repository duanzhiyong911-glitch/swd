package com.swd.ljdw.general.entity.po;

import lombok.Data;

@Data
public class SysLog {
    private Long id;
    /** 客户名称 */
    private String entName;

    private Integer entType;
    /** 客户id */
    private Long entId;
    /** fkId类型 */
    private Integer fkIdType;

    private Long fkId;
    /** 账号 */
    private String userName;
    /** 模块*/
    private String moduleTitle;
    /**功能*/
    private String actionName;
    /** 请求方法 */
    private String method;
    /**请求参数 */
    private String params;
    /** 结果*/
    private Boolean success;
    /** 错位参数 */
    private String errorMsg;
    /** 错误参数 */
    private String ip;
    /** 创建时间 */
    private String createDate;
}
