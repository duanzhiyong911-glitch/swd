package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.cache.Terminal;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.api.pojo.alarm.CarBusinessPathPlanVo;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.result.JsonResult;

import java.util.HashMap;
import java.util.List;

/**
 * @author LSY
 * @since 2023/8/17
 */
public interface DeviceService {
    String getImeiByCarId(Long carId);

    CarVo getByCarId(Long carId);

    List<CarVo> getByCarIds(List<Long> carIdList);

    List<TreeCarVo> searchCars(Long entId, Boolean recursion, String name, Integer mapType);

    List<CarStatusVo> getStatusByCarIds(List<Long> carIds, Integer mapType);

    List<CarGroupVo> getCarGroupAndStatusV2(Long targetEntId, Long groupId, Integer mapType, Integer orderType, Long objectId, Integer objectType);

    List<MonitorGroupVo> getMonitorCarsByObjectType(Long objectId, Integer objectType, Long groupId, Integer mapType, Integer orderType);

//    List<CarVo> getCarsByUserAndId(Long userId, String search, List<Long> carIdList);

    List<CarVo> getCarsByObjectTypeAndId(Long objectId, Integer objectType, String search, List<Long> carIdList);

    List<GroupFenceBoundVo> queryGroup(String search, List<Long> carIds);

    List<CarBusinessPathPlanVo> getCarBusinessPathPlanByCarIds(List<Long> carIdList);

    JsonResult<List<RemoteCarResDto>> getCarByEntIdPage(Long entId, List<Long> inCarIds, List<Long> notInCarIds, Integer pageNO, Integer rowCount);

    List<Long> getCarIdsByUserId(Long userId);

    List<Long> getCarAlarmCarIdsByUser(Long objectId, Integer objectType, String searchValue, Boolean includeChild);

    JsonResult<List<CarVo>> queryByUserIdAndGroupIdPage(Long userId, Long groupId, Integer rowCount, Integer pageNO, boolean active);

//    JsonResult<List<CarVo>> queryByUserIdAndGroupId(Long userId, Long groupId);

    @Deprecated
    List<Long> getCarIdsByUser(Long userId, Boolean active);

    List<RemoteCarResDto> getCarsByUser(RemoteCarsByUserReqDto remoteCarsByUserReqDto);

    CarVo getBasebyImei(String imei);

    List<RemoteCarResDto> getByEntIds(List<Long> entIds);

    List<RemoteCarResDto> getBySubFlag(Long entId, Integer subFlag, String parentLink);

    List<RemoteCarResDto> queryByCarIdBatch(List<Long> carIds);

    Long findMaxCarId();

    List<RemoteOrderLogResDto> queryByUserPage(Integer userType, Long userId, List<Integer> orderTypes, Integer rowCount, Integer pageNO);

    RemoteOrderLogResDto getBySerNo(String field);

    RemoteOrderLogResDto getTop1ByType(Integer userType, Long userId, List<Integer> orderTypes);

    List<RemoteMachineTypeResDto> getAll();

    RemoteCarResDto getByImei(String imei);

    List<RemoteCarResDto> getByImeis(List<String> imeis);

    List<Long> getCarIdsByUserAndLink(Long userId, Boolean subFlag);

    List<RemoteCarResDto> queryCarBasePage(Long userId, Boolean subFlag, Boolean active, Integer pageSize, int offset);

    List<RemoteCarResDto> getBaseByCarIds(List<Long> carIds);

    void sendOilCmd(Integer userType, Long userId, Terminal ter);

    void updateStopDtAndSpeed(PositionDto positionDto);

    /** 查询某组织下某分组的设备集合*/
    JsonResult<List<CarVo>> queryByEntIdAndGroupIdPage(Long entId, Long groupId, Integer rowCount, Integer pageNO);
    JsonResult<List<CarVo>> queryByEntIdAndGroupIdAndVersionIdsPage(Long entId, Long groupId, Integer rowCount, Integer pageNO, List<Long> versionIds);
    List<CarVo> getAllDeviceByEntId(long entId, Integer pageIndex, Integer pageSize);
    List<Long> queryAllCarIdsByEntIdAndGroupId(Long entId, Long carGroupId);

    Integer updateCarRemindMsgReadByIdsBatch(List<String> ids, Long userId, Integer userType);

    Integer deleteByIdsBatch(String ids, Long userId, Integer userType);

    Integer deleteAllByUser(Long userId, Integer userType, Boolean readFlag);

    void removeCarMaintenanceByIds(List<String> maintainMsgIds, Long userId, Integer userType);

    void deleteAllMaintenanceMsg(Long userId, Integer userType, Boolean readFlag);

    void updateReadByIdsBatch(List<String> sub, Long userId, Integer userType);

//    List<RemoteCarResDto> getByToken(Boolean includeSubFlag, TokenUser user);

    List<RemoteCarResDto> getByObjectIds(RemoteCarReqDto remoteCarReqDto);

    List<RemoteCarImeiDto> getDeviceByEnt(Long entId);

    void insertLastPosBatch(HashMap<String, PositionDto> positionHashMap);
    
    List<Long> queryAllCarIdsByEntIdAndActive(Long targetUserId, boolean isActive);

    Integer queryByUserIdAndGroupIdPageCount(Long objectId, Integer objectType, Long carGroupId);

    List<CarVo> queryOnlyMachineNameByUserIdAndGroupIdPage(Long entId, Long groupId, Integer rowCount, Integer pageNO, boolean active);
}
