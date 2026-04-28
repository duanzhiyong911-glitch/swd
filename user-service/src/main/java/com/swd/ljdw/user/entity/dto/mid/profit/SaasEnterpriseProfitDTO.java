package com.swd.ljdw.user.entity.dto.mid.profit;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@Data
@AllArgsConstructor
public class SaasEnterpriseProfitDTO {

    /** 企业id */
    private Long entId;
    /** 企业名称 */
    private String entName;
    /** 企业获利金额 */
    private BigDecimal profit;
    /** 账户id */
    private Long accountId;
    /** 账户币种 */
    private String currency;

}
