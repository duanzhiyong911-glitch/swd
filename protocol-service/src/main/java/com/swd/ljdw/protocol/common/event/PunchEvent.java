package com.swd.ljdw.protocol.common.event;

import com.swd.ljdw.protocol.pojo.PunchMsg;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author Jaffer
 */
@Data
@AllArgsConstructor
public class PunchEvent {
    private PunchMsg punchMsg;
}
