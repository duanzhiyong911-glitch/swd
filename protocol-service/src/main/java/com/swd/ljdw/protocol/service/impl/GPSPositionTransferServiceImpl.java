package com.swd.ljdw.protocol.service.impl;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.PositionLatitude;
import com.swd.ljdw.protocol.service.PositionTransferService;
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
        return LocationEumDef.POINT_TYPE_GPS;
    }

    @Override
    public Position transfer(PositionLatitude positionLatitude, Position position) {
        // NOOP
        position.setCalculateType(LocationEumDef.POINT_TYPE_GPS);
        return position;
    }
}
