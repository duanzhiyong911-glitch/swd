package com.swd.ljdw.device.entity.dto.mid;

import com.swd.ljdw.device.entity.po.TerminalOrder;
import com.swd.ljdw.device.entity.po.TerminalOrderParameter;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/10
 */
@Data
public class MachineOrderDto {
    private TerminalOrder order;
    private List<TerminalOrderParameter> parameterList;
}
