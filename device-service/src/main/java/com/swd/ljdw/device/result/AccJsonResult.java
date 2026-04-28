package com.swd.ljdw.device.result;

import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author huangjd
 * @date 2024/6/25 10:35
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AccJsonResult<T> extends JsonResult<T> {
    /**
     * ACC打火统计数据
     */
    @ApiModelProperty(value = "ACC打火统计数据")
    public Integer accOnCount;
}
