package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarFenceIdDto {

    private Long fkId;

    private Integer fkIdType;

    private String startTime;

    private String endTime;

    private String carFenceIds;

}
