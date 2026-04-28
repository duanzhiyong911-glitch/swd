package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2024/4/8
 */
@Data
@ApiModel("设备导入响应实体")
@NoArgsConstructor
@AllArgsConstructor
public class ImportInfoResDto {
    @ApiModelProperty("批次id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long batchId;
    @ApiModelProperty("批次中设备数量")
    private Integer count;
    @ApiModelProperty("无效导入设备信息列表")
    private List<InvalidImportInfoResDto> invalidList;
}
