package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
public class GroupFenceBoundDto extends CommonBaseReq {
    @NotNull
    private Long carFenceId;
    private Long targetObjectId;
    private Long carId;
    private Integer mapType;
    private String search;
}
