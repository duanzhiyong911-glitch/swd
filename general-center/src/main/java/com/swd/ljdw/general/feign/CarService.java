package com.swd.ljdw.general.feign;

import com.swd.ljdw.api.pojo.device.CarStatusDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByDeptReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByUserReqDto;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.CarSta;
import com.swd.ljdw.general.entity.pojo.CarUserDTO;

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

    /**
     * 根据车辆id查找
     * @param carId
     * @return
     */
    CarDto getOpenCarByCarId(Long carId);

    CarDto getByCarIdServiceTime(Long carId);

    List<CarDto> queryByEntIdAndGroupIdPage(Long entId, Long carGroupId);

    /**
     * @deprecated 04.14 待改造，实际这里没有用到该方法，目前先标记废弃
     */
    @Deprecated
    List<CarUserDTO> getCarUserBatchByImei(List<String> imeis);

    /**
     * 批量获取车辆用户信息
     * @param imeiList imeis列表
     */
    List<CarUserDTO> listCarUserBatchByImei (List<String> imeiList);


    List<RemoteCarResDto> getCarsByUser(RemoteCarsByUserReqDto remoteCarsByUserReqDto);

    List<RemoteCarResDto> getCarsByEnt(RemoteCarsByDeptReqDto remoteCarsByDeptReqDto);

    CarSta queryOfflineCarSingle(Long carId, Integer startTime, Integer endTime);

    CarDto fillCarInfo(CarDto car);

    CarStatusDto getCarStatusByImei(String imei, Integer mapOri);

    /**
     * 根据用户id查询
     *
     * @param entId
     * @return
     */
    List<CarDto> getByUserId(Long entId);

    com.swd.ljdw.api.pojo.device.api.CarDto infoForApi(Long carId);
}
