package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.commons.constant.MachineTypeConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.service.MachineTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@RefreshScope
@RequiredArgsConstructor
public class VideoDevicePermissionCheckServices {

    private final MachineTypeService machineTypeService;


    @Value("#{'${videoDevice.hasPermissionsRoles:}'.split(',')}")
    private Set<String> hasPermissionsDeptIds;

    /**
     * 校验视频设备权限
     *
     * @param user
     */
    public Boolean hasVideoDevicePermissions(TokenUser user) {
        if (isSuperAdmin(user)) {
            return true;
        }
        Long entId = user.getEntId();
        Long roleId = user.getRoleId();
        // 斯沃德企业下的指定部门才有视频导入/续费/升级权限
        if (entId.equals(1L) && hasPermissionsDeptIds.contains(String.valueOf(roleId))) {
            return true;
        }
        return false;
    }


    private boolean isSuperAdmin(TokenUser user) {
        return UserConstant.SUPER_ADMIN_NUM.equals(user.getUserId());
    }

    public boolean isVideoDevice(Integer machineType) {
        MachineType type = machineTypeService.getByMachineTypeId(machineType);
        return MachineTypeConstant.MACHINE_TYPE_VIDEO.equals(type.getMachineType());
    }


}
