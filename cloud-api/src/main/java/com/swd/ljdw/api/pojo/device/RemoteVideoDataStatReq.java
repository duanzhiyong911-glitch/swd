package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/6/3
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteVideoDataStatReq {

    private Long carId;

    private String detailTime;

}
