package com.swd.ljdw.commons.pojo.function;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 版本校验信息卡
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FunctionInformationCard {

    /**
     * 服务商
     */
    private String serviceName;

    /**
     * 联系人
     */
    private String linkName;

    /**
     * 电话
     */
    private String tel;

    /**
     * 地址
     */
    private String address;

    /**
     * pc的提示语
     */
    private String pcRemark;

    /**
     * app的提示语
     */
    private String appRemark;
}
