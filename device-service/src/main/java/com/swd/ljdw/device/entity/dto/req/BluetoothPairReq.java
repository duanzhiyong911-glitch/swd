package com.swd.ljdw.device.entity.dto.req;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lrk
 * @date 2025/11/20
 */
@Data
public class BluetoothPairReq {

    @NotNull
    private Integer bluetoothType;

    @NotNull
    private Long carId;

    @NotEmpty
    private List<MacInfo> macInfoList;

    @Data
    public static class MacInfo {
        private String mac;
        private Integer doorContactNumber;
        private String doorName;
    }
}
