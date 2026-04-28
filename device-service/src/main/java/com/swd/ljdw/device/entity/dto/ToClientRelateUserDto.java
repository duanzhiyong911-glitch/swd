package com.swd.ljdw.device.entity.dto;

import lombok.Data;

/**
 * @ClassName ToClientRelateUserDto
 * @Author wuyz
 * @Date 2023/5/11 9:57
 **/
@Data
public class ToClientRelateUserDto extends ToClientSmsDto {

    private String verificationCode;

}
