package com.swd.ljdw.api.pojo.device;

import lombok.Data;

import java.util.List;

/**
 * @author Jaffer
 */
@Data
public class RemoteCarMaintenanceRemoveReqDto {

    private List<String> maintainMsgIds;

    private Long userId;

    Integer userType;
}
