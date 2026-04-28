package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 15:10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemotePunchRecordResDto {

    @ApiModelProperty(value = "imei集合")
    private List<String> imeis;

}
