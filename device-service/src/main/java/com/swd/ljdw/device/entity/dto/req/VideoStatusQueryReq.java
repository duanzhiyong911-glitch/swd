package com.swd.ljdw.device.entity.dto.req;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author lrk
 * @date 2025/4/28
 */
@Data
public class VideoStatusQueryReq {

    @NotEmpty
    private List<Long> carIds;

}
