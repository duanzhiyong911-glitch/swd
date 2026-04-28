package com.swd.ljdw.alarm.entity.dto.mid;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2023/11/20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EnterpriseDto {
    private Long entId;
    private String entName;
    private Integer entType;
    private Long parentId;
    private Integer entLevel;
    private String parentLink;
    private Integer status;
    private Long accountManagerId;
    private String imageUrl;
    private Boolean subAlarm;
    private Boolean deleted;
}
