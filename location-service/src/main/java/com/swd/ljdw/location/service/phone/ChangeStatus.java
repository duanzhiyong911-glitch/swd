package com.swd.ljdw.location.service.phone;

import com.swd.ljdw.location.entity.po.PhonePosition;

import java.util.List;

/**
 * @author yanzu
 * @description 更新状态
 * @create 2023-06-20 10:09
 **/
public interface ChangeStatus {

    /**
     * 定位状态更新
     * @param phonePosition
     * @param list
     */
    void changeStatus(PhonePosition phonePosition, List<PhonePosition> list);
}
