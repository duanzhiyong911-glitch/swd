package com.swd.ljdw.api.pojo.alarm.api;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2025/1/6
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class QueryGroupByCarApiDto extends TimeRangePageDto {
    private Long userId;
    private Long groupId;
    private TokenUser user;
}
