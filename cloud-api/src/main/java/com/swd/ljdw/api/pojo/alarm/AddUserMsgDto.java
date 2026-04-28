package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

/**
 * @author LSY
 * @since 2023/9/7
 */
@Data
public class AddUserMsgDto {
    private Integer fkIdType;
    private Long fkId;
    private Long carId;
    private String machineName;
    private String paramValue;
    private String serNO;
    private Integer state;
    private Integer controlType;
}
