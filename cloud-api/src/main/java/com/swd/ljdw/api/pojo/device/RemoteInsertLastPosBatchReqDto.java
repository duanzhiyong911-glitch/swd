package com.swd.ljdw.api.pojo.device;

import com.swd.ljdw.api.pojo.location.position.PositionDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteInsertLastPosBatchReqDto {

    @ApiModelProperty(value = "速度")
    private HashMap<String, PositionDto> positionHashMap;

}
