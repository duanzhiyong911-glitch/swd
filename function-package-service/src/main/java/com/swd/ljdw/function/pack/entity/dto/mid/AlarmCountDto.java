package com.swd.ljdw.function.pack.entity.dto.mid;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zcone
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AlarmCountDto {

    /** 告警类型 */
    private Integer alarmType;
    /** 告警总数 */
    private Integer alarmCount;

}
