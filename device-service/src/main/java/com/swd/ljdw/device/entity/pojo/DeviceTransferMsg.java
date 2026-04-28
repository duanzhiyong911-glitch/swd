package com.swd.ljdw.device.entity.pojo;

import lombok.Data;

import java.util.List;

@Data
public class DeviceTransferMsg {
    Long targetServiceUserId;
    List<Long> carIds;
    List<Long> carOldServiceUserIds;
}
