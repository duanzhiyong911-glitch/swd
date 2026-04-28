package com.swd.ljdw.protocol.common.event;

import com.swd.ljdw.protocol.pojo.Voice;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author LSY
 * @since 2021/12/21
 */
@Data
@AllArgsConstructor
public class VoiceChunkEvent {
    private Voice voice;
}
