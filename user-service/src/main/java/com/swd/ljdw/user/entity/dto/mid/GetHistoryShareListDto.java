package com.swd.ljdw.user.entity.dto.mid;

import lombok.Data;

/**
 * @author LSY
 * @since 2024/4/2
 */
@Data
public class GetHistoryShareListDto {
    private String name;
    private Integer fkIdType;
    private Long fkId;
    private String startTime;
    private String endTime;
}
