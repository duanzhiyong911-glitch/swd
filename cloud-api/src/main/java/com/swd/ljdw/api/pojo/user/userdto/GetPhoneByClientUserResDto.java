package com.swd.ljdw.api.pojo.user.userdto;

import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/6
 */
@Data
public class GetPhoneByClientUserResDto {
    private Long userId;
    private String phone;
}
