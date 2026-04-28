package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Data
public class DeleteAllByUserDto {
    @NotNull
    private Long objectId;
    @NotNull
    private Integer objectType;
    @NotNull
    private Boolean readFlag;
    @NotNull
    private Integer alarmType;
}
