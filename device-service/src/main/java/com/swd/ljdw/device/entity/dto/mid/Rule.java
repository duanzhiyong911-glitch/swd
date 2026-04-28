package com.swd.ljdw.device.entity.dto.mid;

import com.swd.ljdw.device.entity.dto.LimitValue;
import com.swd.ljdw.device.entity.dto.Range;
import com.swd.ljdw.device.entity.dto.UnitConstraint;
import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/24
 */
@Data
public class Rule {
    private List<UnitConstraint> unitConstraint;
    private List<LimitValue> limitValue;
    private Range valueRange;
    private Range countRange;
}
