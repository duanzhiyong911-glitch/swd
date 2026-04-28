package com.swd.ljdw.location.consumer.service.transfer;


import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.vo.CarInfoVo;

/**
 * @author LSY
 * @since 2022/4/24
 */
public interface PositionTransferService {

    /**
     * 支持的定位类型
     * @return 支持的定位类型
     */
    int supportPointType();

    /**
     * 定位信息转换
     * @param prePosition 上次定位
     * @param position 当前定位
     * @return 转换后的定位信息
     */
    GwPosition transfer(GwPosition prePosition, GwPosition position, CarInfoVo carInfoVo);
}
