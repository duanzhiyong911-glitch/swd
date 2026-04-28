package com.swd.ljdw.device.entity.dto.req;


import com.swd.ljdw.base.core.annotation.validate.NotBlank;
import com.swd.ljdw.base.core.annotation.validate.NotNull;
import com.swd.ljdw.base.core.annotation.validate.Size;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("型号别名管理插入请求实体")
public class MachineManageAliasInsertReqDto {

    @ApiModelProperty(value = "设备型号id", required = true)
    @NotNull(message = "machineTypeId must not be null", transCode = "392")
    private Integer machineTypeId;

    @ApiModelProperty(value = "型号别名名称", required = true)
    @NotBlank(message = "alias must not be blank", transCode = "385")
    @Size(min = 1, max = 20, message = "alias size must be between {min} and {max}", transCode = "393")
    private String alias;

}
