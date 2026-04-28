package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/3/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MachineChannelVo {

    private String channelName;

    private Integer channelNumber;

}
