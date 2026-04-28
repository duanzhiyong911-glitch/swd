package com.swd.ljdw.general.entity.dto;

import com.swd.ljdw.base.core.annotation.validate.NotNull;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/23
 */
@Data
@ApiModel("指令翻译删除请求实体")
public class DeleteOrderTransReqDto {
    @ApiModelProperty(value = "翻译主键", required = true)
    @NotNull(message = "id must not be null")
    private Long id;
}
