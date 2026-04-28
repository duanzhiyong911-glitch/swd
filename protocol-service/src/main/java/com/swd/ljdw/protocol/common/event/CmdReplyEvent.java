package com.swd.ljdw.protocol.common.event;

import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author LSY
 * @since 2021/12/20
 */
@Data
@AllArgsConstructor
public class CmdReplyEvent {
    private CmdReplyMsg cmdReplyMsg;
}
