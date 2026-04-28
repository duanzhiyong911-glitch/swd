package com.swd.ljdw.api.pojo.alarm;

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
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RemoteQueryIdsReq {
    @ApiModelProperty(value = "id")
    private List<Long> ids;

}
