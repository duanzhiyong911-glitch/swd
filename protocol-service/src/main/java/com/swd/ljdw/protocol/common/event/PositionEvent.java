package com.swd.ljdw.protocol.common.event;

import com.swd.ljdw.protocol.pojo.Position;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author LSY
 * @since 2021/11/24
 */
@Data
@AllArgsConstructor
public class PositionEvent {
    private Position position;
}
