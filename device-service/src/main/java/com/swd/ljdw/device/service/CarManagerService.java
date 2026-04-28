package com.swd.ljdw.device.service;

import com.swd.ljdw.api.pojo.device.MutiError;
import com.swd.ljdw.api.pojo.device.RemoteCarAddBatchReqDto;
import com.swd.ljdw.api.pojo.device.api.TransferBatchReqDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarMachineTypeReq;
import com.swd.ljdw.device.entity.dto.req.AllocateBatchReqDto;
import com.swd.ljdw.device.entity.dto.req.SaleBatchReqDto;
import com.swd.ljdw.device.entity.dto.req.UpdateCustomExpireTimeBatchReqDto;
import com.swd.ljdw.device.entity.dto.res.SaleBatchResDto;

import java.util.List;
import java.util.Map;

/**
 * 车辆管理service
 *
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarManagerService {

    void transferBatch(TokenUser user, TransferBatchReqDto reqDto);

    /**
     * 批量更新服务日期
     *
     * @param user        用户
     * @param carIds      设备id
     * @param serviceTime 平台到期时间
     * @return 平台到期时间少于修改后的用户到期时间的设备id列表
     */
    List<Long> updateCustomExpireTimeBatch(TokenUser tokenUser, UpdateCustomExpireTimeBatchReqDto reqDto);

    /**
     * 批量修改
     *
     * @param user       用户
     * @param carStrings carStrings
     * @return List<String>
     */
    List<String> editCarBatch(TokenUser user, List<String> carStrings);

    /**
     * 重置
     * @param userType     用户类型
     * @param userId       用户id
     * @param imeis        imeis
     * @param funcPackId 功能包id
     */
    void resetBatch(Long userId,List<String> imeis, Long funcPackId);

    void resetBatch(List<CarDto> carDtos);

    void resetBatch(CarDto car);

    /**
     * 批量更新设备类型
     *
     * @param params 请求参数
     * @return JsonResult<Map<String, Object>>
     */
    JsonResult<Map<String, Object>> updateCarMachineTypeBatch(TokenUser tokenUser, CarMachineTypeReq params);

    SaleBatchResDto saleBatch(TokenUser tokenUser, SaleBatchReqDto reqDto);
    
    @Deprecated
    void allocateBatch(TokenUser tokenUser, AllocateBatchReqDto reqDto);


    List<MutiError> addBatch(RemoteCarAddBatchReqDto reqDto);

    void deleteCarPrefillBatch(Long carBatchId);

    void deleteCarPreUpgradeBatch(Long carBatchId);

    void updateCarJoin(List<Long> carIds);

}