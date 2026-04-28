package com.swd.ljdw.multimedia.service.feign;

import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.CarImeiDto;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import lombok.NonNull;

import java.util.List;
import java.util.Map;

public interface CarService {

    /**
     * 根据carIds设备id列表批量获取车辆信息
     */
    List<RemoteCarResDto> queryByCarIdBatch(List<Long> carIds);


    /**
     * 根据对象列表列表批量获取车辆信息
     */
//    List<RemoteCarResDto> getByObjectIds(RemoteCarReqDto remoteCarReqDto);

    /**
     * 根据imei号获取车辆信息
     */
    CarDto getByImei(String imei);

    /**
     * 根据imei号获取车辆信息
     */
    Long getCarIdByImei(String imei);


    /**
     * 下发指令
     */
    RemoteRemoteControlResDto remoteControl(RemoteRemoteControlReqDto remoteRemoteControlReqDto);


    /**
     * 下发指令，不需要token
     */
    RemoteRemoteControlResDto remoteControlWithOutToken(RemoteRemoteControlReqDto remoteRemoteControlReqDto);


    /**
     * 根据车辆id获取imei
     * @param carId
     * @return
     */
    CarDto getCarDtoByCarId(Long carId);

    /**
     * 获取资源列表
     */
    VideoList getVideoListRes(String serNO);

    /**
     * 更新指令日志附件批次id
     * @param remoteAttachmentReqDto
     */
    void updateAttachmentBatchId(RemoteAttachmentReqDto remoteAttachmentReqDto);

    /**
     * 获取下发指令结果
     * @param serNO
     * @param controlType
     * @return
     */
    RemoteRemoteControlReqDto getRes(String serNO,Integer controlType);

    Integer existsBound(Long userId, Long carId);

    List<Long> queryAllCarIdsByEntIdAndGroupId(Long entId, Long groupId, boolean subFlag);

    List<String> getDirectlyImeiList(TokenUser user);
    
    List<CarDto> queryByMachineNameOrImei(String searchValue);

    Integer getActiveCountDeviceByMachineType(List<Integer> machineTypeIds);

    List<CarImeiDto> getActivateDeviceByMachineType(Map<String, Object> page);
    
    List<com.swd.ljdw.api.pojo.location.third.CarDto> listCarDtoByMachineType(@NonNull List<Integer> machineTypes, Long entId, Boolean active, Boolean subFlag, Integer groupId);
}
