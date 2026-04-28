package com.swd.ljdw.device.entity.po;

import lombok.Data;

import java.util.Arrays;
import java.util.List;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Data
public class TerminalOrderParameter {
    private Long parameterId;
    private String parameterNameTransCode;
    private Long orderId;
    private Integer parameterType;
    private String parameterKey;
    private String rule;
    private String format;
    private String defaultValue;
    private String placeHolder;
    private String preDescTransCode;
    private String postDescTransCode;
    private String remarkTransCode;
    private Boolean required = Boolean.TRUE;
    private Integer sort = 0;
}
