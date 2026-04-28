package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author LSY
 * @since 2023/8/18
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GetEventListPageDto extends GetEventListDto {
    private Integer offset;
    private Integer pageSize;
}
