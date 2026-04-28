package com.swd.ljdw.user.entity.dto;

import com.swd.ljdw.user.entity.dto.res.MachineTypeResDto;
import com.swd.ljdw.user.entity.vo.MenuVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * @author huangjd
 * @date 2024/6/27 10:16
 */
@Data
@AllArgsConstructor
public class CombinedMachineTypeAndMenuDto {
    @ApiModelProperty("设备类型列表")
    private List<MachineTypeResDto> machineTypeList;
    @ApiModelProperty("菜单列表")
    private List<MenuVo> menuList;
}
