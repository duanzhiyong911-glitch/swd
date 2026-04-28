package com.swd.ljdw.function.pack.entity.dto.feign;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@Data
public class CardFeeVO {

    /** iccId */
    private String iccId;
    /** 单卡费用 */
    private BigDecimal cardFee;

}
