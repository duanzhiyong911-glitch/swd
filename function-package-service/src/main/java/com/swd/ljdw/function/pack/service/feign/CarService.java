package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author zcone
 */
public interface CarService {

    /**
     * 根据imei号查找
     * @param imei
     * @return
     */
    CarDto getByImei(String imei);


    /**
     * 根据imei批量查询
     * @param imeis
     * @return
     */
    List<CarDto> getByImeis(List<String> imeis);

    /**
     * 根据车辆id查找
     * @param carId
     * @return
     */
    CarDto getByCarId(Long carId);

    CarDto getByCarIdServiceTime(Long carId);

    /**
     * 根据用户id查询
     * @param userId
     * @return
     */
    List<CarDto> getByUserId(Long userId);

    Integer queryExpireCount(Long userId, Integer serviceState);

    /**
     * 根据条件查询过期总数
     * @param userId
     * @param recursion
     * @param serviceState
     * @param type
     * @param startTime
     * @param endTime
     * @return
     */
    Integer queryExpireCarPageCount(Long userId,Boolean recursion,Integer serviceState,Integer type,Integer startTime,Integer endTime);

    /**
     * 根据条件查询过期总数 升级版
     * @author: saiuna
     * @Date: 2020/12/4  10:09
     * @Date: 2020/12/4  10:09
     */
    Integer queryExpireCarCount(Long parentId, Long userId,Boolean recursion,Integer serviceState);

    /**
     * 仅获取imei 和carId
     * @Date: 2021/2/22  11:42
     */
    List<CarDto> getActiveImeiAndCarIdByUser(Long userId);

    /**
     * 获取基础车辆信息  >> imei,carId, 时间字段
     * @author saiuna
     * @Date: 2021/2/23  18:42
     */
    List<CarDto> getBaseByCarIds(List<Long> carIds);

    /**
     * 根据imei查找设备类型
     * @param imei
     * @return
     */
    int selectDeviceType(String imei);

    void updatePlatformTime(RemotePlatformUpdateReqDto platformUpdateReqDto);

    void batchUpdateServiceTime(List<RemotePlatformUpdateReqDto> platformUpdateReqDtoList);

//    List<RemoteCarResDto> getCarsByUserAndId(RemoteCarsByUserAndIdReqDto reqDto);

    void fallbackVersion(List<Long> carIdList, LocalDateTime deliverTime, Long versionId);

    List<CarDto> getByImeisForShip(List<String> imeis);
    
    JsonResult<RemoteValidInfoResVo> validImei(@RequestBody RemoteValidImeiReqDto reqDto, TokenUser tokenUser);
    
    void saveUpgradeLog(List<CarDto> carDtoList, SaasOrder saasOrder);
    
    void deleteImportRecord(Long batchId, Integer operateType);
}
