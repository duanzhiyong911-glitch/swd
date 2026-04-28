package com.swd.ljdw.location.service.phone;

import com.swd.ljdw.location.entity.po.PhonePosition;

import java.util.List;

/**
 * @author yanzu
 * @description 手机定位行为
 * @create 2023-06-19 14:03
 **/
public interface PositionBehaviour {

    /**
     * 定位状态更新
     * @param phonePosition
     * @param list
     */
    void changeStatus(PhonePosition phonePosition, List<PhonePosition> list);
}
