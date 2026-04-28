package com.swd.ljdw.api.pojo.alarm.api;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetByUserIdAndCarIdDto {

    private TokenUser user;
    private Integer mapType;
    private Long carId;

}
