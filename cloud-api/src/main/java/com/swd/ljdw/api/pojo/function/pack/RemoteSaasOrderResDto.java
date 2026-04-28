package com.swd.ljdw.api.pojo.function.pack;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author LSY
 * @since 2024/4/9
 */
@Data
public class RemoteSaasOrderResDto {
    private Long orderId;

    private String busTradeNo;

    private Long payId;
    
    private Long payType;

    private Long carBatchId;

    private Long payUserId;

    private String payUserName;

    private Long payParentId;

    private String payParentName;

    private Long payObject;

    private Long orderVersionLogId;

    private Long versionId;

    private String versionName;

    private BigDecimal amount;

    private Integer status;

    private Integer isShip;

    private Integer isReship;

    private Integer operateType;

    private Date createTime;

    private Date updateTime;
}
