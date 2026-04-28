package com.swd.ljdw.function.pack.entity.pojo.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppVersionVO {

    @ApiModelProperty("是否需要更新：1.是 0.否")
    private Integer needUpdateFlag;

    @ApiModelProperty("新版本号")
    private String newVersion;

}
