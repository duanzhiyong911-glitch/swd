package com.swd.ljdw.device.entity.dto.req;

import lombok.Data;

import java.util.List;

/**
 * @author lrk
 * @date 2025/10/24
 */
@Data
public class DeviceRenewalSetReqDto {

    private List<Long> carIds;

    /**
     * 是否到期不续
     */
    private Boolean noRenewalFlag;

}
