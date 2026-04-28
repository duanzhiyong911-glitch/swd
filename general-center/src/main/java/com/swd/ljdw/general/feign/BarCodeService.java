package com.swd.ljdw.general.feign;

import com.swd.ljdw.general.entity.pojo.BarCode;

import java.util.List;

/**
 * @author zcone
 */
public interface BarCodeService {

    List<BarCode> query(String imei, String startTime, String endTime, String barCode, Integer pageSize, Integer pageNo);

    /**
     * 查询总数
     * @param carId
     * @param startTime
     * @param endTime
     * @return
     */
    Integer queryCount(String imei,String startTime,String endTime,String barCode);

}
