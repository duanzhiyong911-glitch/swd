package com.swd.ljdw.device.service;


import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.CarWorkTimerDto;
import com.swd.ljdw.device.entity.dto.WorkBatchVerifyDto;
import com.swd.ljdw.device.entity.pojo.vo.CarWorkTimerVo;
import com.swd.ljdw.device.entity.pojo.vo.WorkBatchVerifyVo;
import com.swd.ljdw.device.entity.pojo.vo.WorkVerifyListVo;

import java.util.List;

/**
 * 车辆定时任务管理业务接口
 */
public interface CarWorkTimerService {

    /**
     * 根据imei获取定时任务信息
     *
     * @param name
     * @param imei      设备唯一标识
     * @param userToken
     * @return 定时任务信息
     */
    CarWorkTimerVo getWorkTimerByImei(String imei, TokenUser userToken);

    /**
     * 批量判断传入的设备是否合规
     *
     * @param workBatchVerifyDto 需要校验任务的参数
     * @param userToken
     * @return 符合规则的设备
     */
    List<WorkBatchVerifyVo> checkWorkBatchVerify(WorkBatchVerifyDto workBatchVerifyDto, TokenUser userToken);

    /**
     * 批量保存或更新定时任务信息
     *
     * @param carWorkTimerDto 定时任务信息
     * @param userToken
     * @return 批量更新结果
     */
    WorkVerifyListVo saveOrUpdateWorkBatch(CarWorkTimerDto carWorkTimerDto, TokenUser userToken);

    void carWorkTimerAdapt();

}
