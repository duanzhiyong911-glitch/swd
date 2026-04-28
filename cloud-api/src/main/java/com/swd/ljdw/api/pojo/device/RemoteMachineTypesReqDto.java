package com.swd.ljdw.api.pojo.device;

import com.swd.ljdw.api.pojo.general.BaseDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @author 20438
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteMachineTypesReqDto extends BaseDto {

    @ApiModelProperty(value = "设备型号列表")
    private List<Integer> machineTypes;

    public RemoteMachineTypesReqDto(List<Integer> machineTypes, Integer offset, Integer pageSize) {
        super.setOffset(offset);
        super.setPageSize(pageSize);
        this.machineTypes = machineTypes;
    }

}
