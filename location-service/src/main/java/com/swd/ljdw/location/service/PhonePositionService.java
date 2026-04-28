package com.swd.ljdw.location.service;

import com.swd.ljdw.location.entity.po.PhonePosition;

import java.util.List;

/**
 * @author yanzu
 * @description 手机定位服务
 * @create 2023-06-19 14:18
 **/
public interface PhonePositionService {
    /**
     * 处理位置信息
     * @param phonePosition
     */
    void handlePosition(PhonePosition phonePosition);

    List<Double> getDistanceList(PhonePosition phonePosition, List<PhonePosition> hisPosition);

    String rectifyStatus(PhonePosition hisPosition);

    Long calculateTimeSpan(String pointDt, String pointDt1);

    /**
     * 位置信息放入缓存
     * @param phonePosition
     */
    void inputStatusChangeCache(PhonePosition phonePosition);

    /**
     * 批量更新状态缓存
     * @param list
     * @param status
     */
    void batchInputStatusChangeCache(List<PhonePosition> list, String status);

    void batchRemoveStatusChangeCache(List<PhonePosition> sToMs);
}
