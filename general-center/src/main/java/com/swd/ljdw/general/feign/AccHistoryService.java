package com.swd.ljdw.general.feign;

import com.swd.ljdw.general.entity.pojo.AccHistory;

import java.util.List;

/**
 * @author zcone
 */
public interface AccHistoryService {

    /**
     * 查询Acc历史详情
     */
    List<AccHistory> query(Long carId, Integer accState, String startTime, String endTime, Integer rowCount, Integer pageNO);

    /**
     * 查询详情总数
     */
    Integer queryCount(Long carId, Integer accState, String startTime, String endTime);

}
