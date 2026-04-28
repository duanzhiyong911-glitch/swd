package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotBlank;
import com.swd.ljdw.base.core.annotation.validate.NotNull;
import com.swd.ljdw.commons.pojo.business.PageDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author lrk
 * @date 2025/11/26
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoorEventStatReq extends PageDto {

    public DoorEventStatReq(String startTime, String endTime, List<Long> carIds) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.carIds = carIds;
    }

    private Long entId;

    private Long groupId;

    private Long carId;

    private List<Long> carIds;

    private Integer doorContactNumber;

    private Integer doorOpenDuration;

    @NotBlank
    private String startTime;

    @NotBlank
    private String endTime;

    @NotNull
    private Integer mapType;

}
