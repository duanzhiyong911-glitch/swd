package com.swd.ljdw.location.consumer.service.transfer;

import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.location.consumer.service.TerminalCacheService;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.dto.comsumer.Terminal;
import com.swd.ljdw.location.entity.vo.CarInfoVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LSY
 * @since 2022/4/24
 */
@Component
@Slf4j
public class UnknownPositionTransferServiceImpl implements PositionTransferService {
    @Autowired
    private TerminalCacheService terminalCacheService;

    @Override
    public int supportPointType() {
        return PositionEumDef.POINT_TYPE_UNKNOWN;
    }

    @Override
    public GwPosition transfer(GwPosition prePosition, GwPosition position, CarInfoVo carInfoVo) {
        String imei = position.getImei();
//        Terminal ter = terminalCacheService.getTypeByImei(imei);

        //20210331 初次定位若为“未定位”需过滤
        if (Objects.isNull(prePosition)) {
            log.warn("imei={},定位类型未知，无前一次定位复用，\n新数据={}", imei, position);
            return null;
        }
        //S13-B阿里云设备，不过滤未定位数据；
        //20210621 S05不解析未定位类型的定位数据
        if (!MachineTypeID.UNKNOWN_POINT_TYPE_WITHOUT_FILTERING.contains(carInfoVo.getMachineTypeId())) {
            return null;
        }
        if (MachineTypeID.UNKNOWN_POINT_TYPE_REUSE_LAST_POS.contains(carInfoVo.getMachineTypeId())) {
            reuseLastPos(prePosition, position);
        }
        if (MachineTypeID.G480_SERIES.contains(carInfoVo.getMachineTypeId())) {
            reusePretPos(prePosition, position);
        }
        return position;
    }

    private void reuseLastPos(GwPosition prePosition, GwPosition position) {
        position.setLat(prePosition.getLat());
        position.setLon(prePosition.getLon());
        position.setPointType(prePosition.getPointType());
        log.warn("复用上次定位位置[reuseLastPos]，prePos:[{}]，pos:[{}]", prePosition, position);
    }

    private void reusePretPos(GwPosition prePosition, GwPosition position) {
        BeanUtils.copyProperties(prePosition,position);
        log.warn("复用上次定位位置[reuseLastPos]，prePos:[{}]，pos:[{}]", prePosition, position);
    }
}
