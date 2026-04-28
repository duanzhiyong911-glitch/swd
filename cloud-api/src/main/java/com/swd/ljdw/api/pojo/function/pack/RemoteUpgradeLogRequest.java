package com.swd.ljdw.api.pojo.function.pack;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description RemoteUpgradeLogRequest
 * @Author wangyi
 * @Date 2024-12-11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteUpgradeLogRequest {
    private List<RemoteCarResDto> carDtoList;
    private RemoteSaasOrderResDto saasOrder;
}
