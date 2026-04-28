package com.swd.ljdw.api.pojo.alarm.api;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2025/1/6
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class GetNotReadByUserPageDto extends PageDto {
    private Integer mapType;
    private Boolean focus;
    private String alarmTypes;
    private TokenUser user;
}
