package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RemoteUpdateSassCarVersionDto {
    /** 车辆id */
    @ApiModelProperty(value = "升级的carId")
    private List<Long> orderCarIds;

    /** 用户id */
    @ApiModelProperty(value = "需要升级到的心版本号")
    private Long newVersionId;

    /**代理商名称*/
    @ApiModelProperty(value = "是否终生 1：是 0：否")
    private Integer lifetime;

}
