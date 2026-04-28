package com.swd.ljdw.location.consumer.service.transfer;

import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.vo.CarInfoVo;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/4/24
 */
@Component
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GPSPositionTransferServiceImpl implements PositionTransferService {
    @Override
    public int supportPointType() {
        return PositionEumDef.POINT_TYPE_GPS;
    }

    @Override
    public GwPosition transfer(GwPosition prePosition, GwPosition position, CarInfoVo carInfoVo) {
        // NOOP
        return position;
    }
}
