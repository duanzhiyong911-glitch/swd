package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteClientResetDeviceDto {

    private Integer userType;

    private Long userId;

    private List<String> imeiArray;

    private Long clientPackId;
}
