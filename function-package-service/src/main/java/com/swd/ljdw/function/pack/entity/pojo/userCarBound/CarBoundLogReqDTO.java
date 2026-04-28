package com.swd.ljdw.function.pack.entity.pojo.userCarBound;


import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * 设备绑定日志
 *
 * @author : icxx
 * @since 2023-09-14
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CarBoundLogReqDTO extends TimeRangePageDto implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    /**
     * imei
     */
    @ApiModelProperty(value = "imei")
    private String imei;

    /**
     * 操作类型（0：绑定,1:解绑）
     */
    @ApiModelProperty(value = "操作类型（0：绑定,1:解绑）")
    private Integer operateType;
}
