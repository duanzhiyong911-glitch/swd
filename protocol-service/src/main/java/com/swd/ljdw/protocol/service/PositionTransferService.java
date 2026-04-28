package com.swd.ljdw.protocol.service;

import com.swd.ljdw.protocol.pojo.PositionLatitude;
import com.swd.ljdw.protocol.pojo.Position;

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
     * @param positionLatitude 上次定位
     * @param position 当前定位
     * @return 转换后的定位信息
     */
    Position transfer(PositionLatitude positionLatitude, Position position);
}
