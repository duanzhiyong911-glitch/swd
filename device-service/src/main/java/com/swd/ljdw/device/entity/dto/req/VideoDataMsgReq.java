package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import lombok.Data;

/**
 * @author lrk
 * @date 2025/5/12
 */
@Data
public class VideoDataMsgReq extends CommonBaseReq {

    /**
     * 3：流量耗尽 2：流量预警
     */
    private Integer minorKind;

}
