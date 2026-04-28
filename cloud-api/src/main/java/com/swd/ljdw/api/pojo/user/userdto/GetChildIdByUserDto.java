package com.swd.ljdw.api.pojo.user.userdto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanzu
 * @description 查询下级所有用户Id入参
 * @create 2023-08-18 10:18
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetChildIdByUserDto {

    private RemoteUserResDto user;

    private Boolean sub;
}
