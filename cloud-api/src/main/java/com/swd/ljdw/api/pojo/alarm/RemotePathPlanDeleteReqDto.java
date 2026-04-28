package com.swd.ljdw.api.pojo.alarm;

import com.swd.ljdw.commons.pojo.TokenUser;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemotePathPlanDeleteReqDto {

    private Long id;

    private TokenUser user;

}
