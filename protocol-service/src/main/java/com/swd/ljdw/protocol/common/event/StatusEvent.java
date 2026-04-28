package com.swd.ljdw.protocol.common.event;

import com.swd.ljdw.protocol.pojo.TerminalStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author LSY
 * @since 2021/11/26
 */
@Data
@AllArgsConstructor
public class StatusEvent {
    TerminalStatus terminalStatus;
}
