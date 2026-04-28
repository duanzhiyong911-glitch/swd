package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import com.swd.ljdw.function.pack.entity.pojo.user.ToClientSmsDto;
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
