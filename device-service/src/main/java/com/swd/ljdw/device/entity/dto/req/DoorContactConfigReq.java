package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotNull;
import lombok.Data;

/**
 * @author lrk
 * @date 2025/11/26
 */
@Data
public class DoorContactConfigReq {

    @NotNull
    private Long carId;

}
