package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/4/24
 */
@Data
@ApiModel("服务版本接口响应实体")
public class GetCarVersionResDto {
    @ApiModelProperty("版本id")
    private Long versionId;
    @ApiModelProperty("版本名称")
    private String versionName;
    @ApiModelProperty("版本服务状态：1.未启用 2.启用中 3.已到期")
    private Integer status;
    @ApiModelProperty("是否终身")
    private Boolean lifetime;
    @ApiModelProperty("到期时间")
    private String platformTime;
    @ApiModelProperty("版本内容")
    private String versionContent;
}
