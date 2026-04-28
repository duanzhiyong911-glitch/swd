package com.swd.ljdw.api.pojo.user.driverpunch;

import com.swd.ljdw.commons.pojo.TokenUser;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteDriverPunchStaDTO {

    private List<Long> carIdList;

    private Date startTime;

    private Date endTime;

    private Integer mapType;

    private TokenUser user;

}
