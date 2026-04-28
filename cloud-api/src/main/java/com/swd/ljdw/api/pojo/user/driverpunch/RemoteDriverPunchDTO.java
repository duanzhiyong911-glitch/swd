package com.swd.ljdw.api.pojo.user.driverpunch;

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
public class RemoteDriverPunchDTO {

    private List<Long> carIdList;

    private Date startTime;

    private Date endTime;

    private Integer mapType;

}
