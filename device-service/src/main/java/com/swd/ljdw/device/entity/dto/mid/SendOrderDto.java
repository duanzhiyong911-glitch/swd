package com.swd.ljdw.device.entity.dto.mid;

import lombok.Data;

/**
 * @author LSY
 * @since 2023/5/4
 */
@Data
public class SendOrderDto {
    private Integer controlType;
    private String terminalOrder;
    private Boolean checkPassword;
    private String permission;
}
