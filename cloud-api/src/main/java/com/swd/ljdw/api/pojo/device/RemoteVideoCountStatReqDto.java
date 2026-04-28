package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/5/19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteVideoCountStatReqDto {

    private Boolean includeSub;

    private Long entId;

}
