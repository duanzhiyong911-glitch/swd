package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.RemoteCarUserReqDto;
import com.swd.ljdw.api.pojo.device.CarStatusDto;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.device.api.*;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.api.RemoteExportResDto;
import com.swd.ljdw.api.pojo.user.enterprise.EntCountResDto;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.BaseResult;
import com.swd.ljdw.commons.result.JsonResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 11:13
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarService.PATH)
public interface RemoteCarService {
    
    String PATH = "/car";
    
    /**
     * 根据imei号查询设备信息
     *
     * @param imei imei
     * @return RemoteCarResDto
     */
    @GetMapping(value = "/getByImeiFeign")
    JsonResult<RemoteCarResDto> getByImeiFeign(@RequestParam("imei") String imei);
    
    /**
     * 根据carId查询设备信息
     *
     * @param carId 车辆id
     * @return RemoteCarResDto
     */
    @GetMapping(value = "/getByCarIdFeign")
    JsonResult<RemoteCarResDto> getByCarIdFeign(@RequestParam("carId") Long carId);

    /**
     * 根据carId查询设备信息
     *
     * @param carId 车辆id
     * @return RemoteCarResDto
     */
    @GetMapping(value = "/getOpenCarByCarId")
    JsonResult<RemoteCarResDto> getOpenCarByCarId(@RequestParam("carId") Long carId);
    
    @GetMapping(value = "/getCustomExpireTimeByCarId")
    JsonResult<String> getCustomExpireTimeByCarId(@RequestParam("carId") Long carId);
    
    @PostMapping(value = "/getCarAndStatusFeign")
    JsonResult<RemoteCarResDto> getCarAndStatusFeign(@RequestParam("carId") Long carId, @RequestParam(value = "mapType", defaultValue = "1", required = false) Integer mapType);
    
    /**
     * 根据用户id查询设备信息
     *
     * @param userId 用户id
     * @return RemoteCarResDto
     */
    @GetMapping(value = "/getByUserId")
    JsonResult<List<RemoteCarResDto>> getByUserId(@RequestParam("userId") Long userId);
    
    /**
     * 根据条件获取特定型号的imei号
     *
     * @param punchRecordReqDto feign调用打卡记录入参
     * @return RemotePunchRecordResDto
     */
    @PostMapping(value = "/getImeisByMachineType")
    JsonResult<RemotePunchRecordResDto> getImeisByMachineType(@RequestBody RemotePunchRecordReqDto punchRecordReqDto);
    
    /**
     * 根据条件获取特定型号的imei号
     *
     * @param punchRecordReqDto feign调用打卡记录入参
     * @return RemotePunchRecordResDto
     */
    @PostMapping(value = "/listCarDtoByMachineType")
    JsonResult<RemoteListCarDtoByMachineTypeResDto> listCarDtoByMachineType(@RequestBody RemotePunchRecordReqDto punchRecordReqDto);
    
    /**
     * 统计过期车辆数量
     *
     * @param expireCarCountReqDto 过期车辆数量入参
     * @return RemoteExpireCarCountResDto
     */
    @PostMapping(value = "/queryExpireCarPageCount")
    JsonResult<RemoteExpireCarCountResDto> queryExpireCarPageCount(@RequestBody RemoteExpireCarCountReqDto expireCarCountReqDto);
    
    /**
     * 统计过期数量
     *
     * @param expireCarCountReqDto 过期车辆数量入参
     * @return RemoteExpireCarCountResDto
     */
    @PostMapping(value = "/queryExpireCount")
    JsonResult<RemoteExpireCarCountResDto> queryExpireCount(@RequestBody RemoteExpireCarCountReqDto expireCarCountReqDto);
    
    /**
     * 统计过期设备数量（概览）
     *
     * @param user 过期设备数量概览入参
     * @return RemoteExpireCarCountOverviewResDto
     */
    @PostMapping("/getExpireCarCount")
    JsonResult<RemoteExpireCarCountOverviewResDto> getExpireCarCount(@RequestBody TokenUser user);
    
    /**
     * 统计过期设备数量（概览）
     *
     * @param user 过期设备数量概览入参
     * @return RemoteExpireCarCountOverviewResDto
     */
    @PostMapping("/getExpireCarCountV2")
    JsonResult<RemoteExpireCarCountOverviewResV2Dto> getExpireCarCountV2(@RequestBody TokenUser user);
    
    /**
     * 根据车辆id列表查找
     *
     * @param reqDto 车辆id列表
     * @return List<Car>
     */
    @PostMapping("/getByCarIds")
    JsonResult<List<RemoteCarResDto>> getByCarIds(@RequestBody RemoteCarIdReqDto reqDto);
    
    /**
     * 通过用户查询已激活的imei和carId
     *
     * @param userId 用户id
     * @return List<RemoteCarResDto>
     */
    @GetMapping("/getActiveImeiAndCarIdByUser")
    JsonResult<List<RemoteCarResDto>> getActiveImeiAndCarIdByUser(@RequestParam("userId") Long userId);
    
    /**
     * 统计设备类型数量
     *
     * @param machineTypeStaReqDto 设备类型统计入参
     * @return RemoteMachineTypeStaResDto
     */
    @PostMapping("/getMachineTypeSta")
    JsonResult<List<RemoteMachineTypeStaResDto>> getMachineTypeSta(@RequestBody RemoteMachineTypeStaReqDto machineTypeStaReqDto);
    
    /**
     * 根据carId查询设备信息（处理用户服务时间）
     *
     * @param carId 车辆id
     * @return RemoteCarResDto
     */
    @GetMapping(value = "/getByCarIdServiceTime")
    JsonResult<RemoteCarResDto> getByCarIdServiceTime(@RequestParam("carId") Long carId);
    
    /**
     * 更新设备平台服务时间
     *
     * @param platformUpdateReqDto 平台服务时间更新入参
     * @return Void
     */
    @PostMapping("/updatePlatformTime")
    JsonResult<Void> updatePlatformTime(@RequestBody RemotePlatformUpdateReqDto platformUpdateReqDto);
    
    /**
     * 批量更新设备平台服务时间
     *
     * @param platformUpdateReqDtoList 平台服务时间更新入参列表
     * @return Void
     */
    @PostMapping("/batchUpdateServiceTime")
    JsonResult<Void> batchUpdateServiceTime(@RequestBody List<RemotePlatformUpdateReqDto> platformUpdateReqDtoList);
    
    /**
     * 根据车辆id列表查找（处理用户服务时间）
     *
     * @param reqDto 车辆id列表
     * @return List<RemoteCarResDto>
     */
    @PostMapping("/getBaseByCarIds")
    JsonResult<List<RemoteCarResDto>> getBaseByCarIds(@RequestBody RemoteCarIdReqDto reqDto);
    
    /**
     * 根据车辆id集合获取过期车辆信息
     *
     * @param reqDto 车辆id列表
     * @return List<RemoteCarPastResDto>
     */
    @PostMapping("/getList")
    JsonResult<List<RemoteCarPastResDto>> getList(@RequestBody RemoteCarIdReqDto reqDto);
    
    /**
     * 根据imei号列表获取车辆信息（处理用户服务时间）
     *
     * @param reqDto imei列表
     * @return List<RemoteCarResDto>
     */
    @PostMapping("/queryByImeiBatch")
    JsonResult<List<RemoteCarResDto>> queryByImeiBatch(@RequestBody RemoteCarImeiReqDto reqDto);
    
    /**
     * 根据imei号列表查询车辆列表信息
     *
     * @param reqDto imei列表
     * @return List<RemoteCarResDto>
     */
    @PostMapping("/getByImeis")
    JsonResult<List<RemoteCarResDto>> getByImeis(@RequestBody RemoteCarImeiReqDto reqDto);

    /**
     * 根据企业ID列表获取车辆列表信息
     *
     * @param reqDto 包含企业ID列表的请求参数对象
     * @return 包含车辆列表的JsonResult对象，数据结构为List<RemoteCarResDto>
     */
    @PostMapping("/getCarListByEntIds")
    JsonResult<List<RemoteCarResDto>> getCarListByEntIds (@RequestBody RemoteCarImeiReqDto reqDto);


    /**
     * 统计设备（在线/未激活）状态数量
     *
     * @param reqDto 在线状态入参
     * @return RemoteOnlineStatusResDto
     */
    @PostMapping("/getOnlineStatusCar")
    JsonResult<RemoteOnlineStatusResDto> getOnlineStatusCar(@RequestBody RemoteOnlineStatusReqDto reqDto);
    
    /**
     * 统计过期设备数量
     *
     * @param reqDto 在线状态入参
     * @return RemoteExpireCarCountResDto
     */
    @PostMapping("/queryExpireCarCount")
    JsonResult<RemoteExpireCarCountResDto> queryExpireCarCount(@RequestBody RemoteExpireCarCountReqDto reqDto);
    
    /**
     * 根据imei号查询是否属于视频设备
     *
     * @param imei imei号
     * @return RemoteDeviceTypeResDto
     */
    @GetMapping("/selectDeviceType")
    JsonResult<RemoteDeviceTypeResDto> selectDeviceType(@RequestParam("imei") String imei);
    
    /**
     * 获取当前最大的设备id
     *
     * @return Long
     */
    @GetMapping("/getMaxId")
    JsonResult<Long> getMaxId();
    
    /**
     * 根据用户分组获取用户(编号，名称)及数量
     *
     * @param reqDto 车辆围栏绑定组入参
     * @return List<RemoteCarFenceBoundGroupResDto>
     */
    @PostMapping("/queryGroup")
    JsonResult<List<RemoteCarFenceBoundGroupResDto>> queryGroup(@RequestBody RemoteCarFenceBoundGroupReqDto reqDto);
    
    /**
     * 根据用户id和设备id列表获取设备信息
     *
     * @param reqDto 用户id
     * @return List<RemoteCarResDto>
     */
    @PostMapping("/getCarsByUserAndId")
    JsonResult<List<RemoteCarResDto>> getCarsByUserAndId(@RequestBody RemoteCarsByUserAndIdReqDto reqDto);
    
    @PostMapping("/getCarsByObjectTypeAndId")
    JsonResult<List<RemoteCarResDto>> getCarsByObjectTypeAndId(@RequestBody RemoteCarsByObjectTypeAndIdReq req);
    
    /**
     * 根据设备id列表获取业务线路规划信息
     *
     * @param reqDto 设备id列表
     * @return List<RemoteCarPathPlanResDto>
     */
    @PostMapping("/getCarBusinessPathPlanByCarIds")
    JsonResult<List<RemoteCarPathPlanResDto>> getCarBusinessPathPlanByCarIds(@RequestBody RemoteCarIdReqDto reqDto);
    
    /**
     * 根据用户id和设备id列表获取设备列表(分页)
     *
     * @param reqDto 入参
     * @return List<RemoteCarResDto>
     */
    @PostMapping("/getCarsByEntIdPage")
    JsonResult<List<RemoteCarResDto>> getCarsByEntIdPage(@RequestBody RemoteCarsByDeptPageReqDto reqDto);
    
    /**
     * 根据用户id获取直属设备id列表
     *
     * @param userId 用户id
     * @return List<Long>
     */
    @GetMapping("/getCarIdsByUserId")
    JsonResult<List<Long>> getCarIdsByUserId(@RequestParam("userId") Long userId);
    
    /**
     * 根据用户获取设备id列表（用于车辆告警）
     *
     * @param reqDto 入参
     * @return List<Long>
     */
    @PostMapping("/getCarAlarmCarIdsByUser")
    JsonResult<List<Long>> getCarAlarmCarIdsByUser(@RequestBody RemoteCarIdsByUserReqDto reqDto);
    
    /**
     * 修改车辆用户密码
     *
     * @param carId    车辆id
     * @param password 密码
     * @return
     */
    @PostMapping("/resetPsw")
    JsonResult<Void> resetPsw(@RequestParam("carId") Long carId, @RequestParam("password") String password);
    
    /**
     * 修改车辆用户密码
     *
     * @param carId    车辆id
     * @param password 密码
     * @return
     */
    @PostMapping("/updatePsw")
    JsonResult<Void> updatePsw(@RequestParam("carId") Long carId, @RequestParam("password") String password);
    
    /**
     * 根据imei号查询车辆信息（处理用户服务时间）
     *
     * @param imei imei号
     * @return RemoteCarResDto
     */
    @GetMapping(value = "/getByImeiServiceTime")
    JsonResult<RemoteCarResDto> getByImeiServiceTime(@RequestParam("imei") String imei);
    
    /**
     * 根据用户id和车辆分组id查询车辆列表
     *
     * @param reqDto 入参
     * @return List<RemoteCarResDto>
     */
    @PostMapping("/queryByUserIdAndGroupIdPage")
    JsonResult<List<RemoteCarResDto>> queryByUserIdAndGroupIdPage(@RequestBody RemoteCarsByUserIdPageReqDto reqDto);
    
    /**
     * 根据部门id和车辆分组id查询车辆列表
     *
     * @param reqDto
     * @return
     */
    @PostMapping("/queryByEntIdAndGroupIdPage")
    JsonResult<List<RemoteCarResDto>> queryByEntIdAndGroupIdPage(@RequestBody RemoteCarsByEntIdPageReqDto reqDto);

    /**
     * 根据部门id和车辆分组id查询车辆列表
     *
     * @param reqDto
     * @return
     */
    @PostMapping("/queryByEntIdAndGroupIdAndVersionIdsPage")
    JsonResult<List<RemoteCarResDto>> queryByEntIdAndGroupIdAndVersionIdsPage(@RequestBody RemoteCarsByEntIdPageReqDto reqDto);

    @PostMapping("/queryAllCarsByEntIdsPage")
    List<RemoteCarResDto> queryAllCarsByEnIdFixPage(@RequestParam("entId") Long entId, @RequestParam("pageIndex") Integer pageIndex, @RequestParam("pageSize") Integer pageSize);
    
    
    @GetMapping("/queryAllCarIdsByEntIdAndGroupId")
    JsonResult<List<Long>> queryAllCarIdsByEntIdAndGroupId(@RequestParam("entId") Long entId, @RequestParam(value = "carGroupId", required = false) Long carGroupId);
    
    @GetMapping("/queryAllCarIdsByEntIdAndGroupIdFegin")
    JsonResult<List<Long>> queryAllCarIdsByEntIdAndGroupId(@RequestParam("entId") Long entId, @RequestParam("carGroupId") Long carGroupId, @RequestParam("subFlag") Boolean subFlag);
    
    // Long objectId,Integer objectType ,Long groupId
//    @GetMapping("/queryAllCarIdsByObjectIdAndGroupId")
//    JsonResult<List<Long>> queryAllCarIdsByObjectIdAndGroupId(@RequestParam("objectId") Long objectId, @RequestParam("objectType") Integer objectType, @RequestParam(value = "groupId", required = false) Long groupId);
    
    /**
     * 根据用户id查询已激活的imei列表
     *
     * @param userId 用户id
     * @return List<String>
     */
    @GetMapping("/getActiveImeisByUser")
    JsonResult<List<String>> getActiveImeisByUser(@RequestParam("userId") Long userId);
    
    /**
     * 根据用户id列表查询车辆列表信息
     *
     * @param remoteCarReqDto 对象id列表
     * @return List<RemoteCarResDto>
     */
    @PostMapping("/getByObjectIds")
    JsonResult<List<RemoteCarResDto>> getByObjectIds(@RequestBody RemoteCarReqDto remoteCarReqDto);

    @GetMapping("/getBySubFlag")
    JsonResult<List<RemoteCarResDto>> getBySubFlag(@RequestParam("entId") Long entId, @RequestParam("subFlag") Integer subFlag, @RequestParam("parentLink") String parentLink);
    
//    @PostMapping("/getByToken")
//    JsonResult<List<RemoteCarResDto>> getByToken(@RequestBody RemoteGetByTokenReqDto reqDto);
    
    /**
     * 获取用户及其所有下级的车辆列表信息
     *
     * @param userId 用户id
     * @return List<RemoteCarResDto>
     */
    @GetMapping("/getCarsWithSub")
    JsonResult<List<RemoteCarResDto>> getCarsWithSub(@RequestParam("userId") Long userId);

    @PostMapping("/getAllVideoCars")
    JsonResult<List<RemoteCarResDto>> getAllVideoCars(@RequestBody RemoteCarsByUserReqDto reqDto);

    @PostMapping("/getAllVideoProCars")
    JsonResult<List<RemoteCarResDto>> getAllVideoProCars(@RequestBody RemoteCarsByUserReqDto reqDto);

    /**
     * 根据条件查询车辆列表信息
     *
     * @param reqDto 入参
     * @return List<RemoteCarResDto>
     */
    @PostMapping("/getCarsByBaseCondition")
    JsonResult<List<RemoteCarResDto>> getCarsByBaseCondition(@RequestBody RemoteCarGroupReqDto reqDto);
    
    /**
     * 根据用户id获取最新一台已激活的车辆信息
     *
     * @param userId 用户id
     * @return RemoteCarResDto
     */
    @GetMapping("/getNewCarByUser")
    JsonResult<RemoteCarResDto> getNewCarByUser(@RequestParam("userId") Long userId);
    
    @GetMapping("/getNewCarbyObjectId")
    JsonResult<RemoteCarResDto> getNewCarbyObjectId(@RequestParam("objectId") Long objectId, @RequestParam("objectType") Integer objectType);
    
    /**
     * 根据用户id获取设备列表
     *
     * @param carsByUserReqDto 入参
     * @return RemoteCarResDto
     */
    @PostMapping("/getCarsByUser")
    JsonResult<List<RemoteCarResDto>> getCarsByUser(@RequestBody RemoteCarsByUserReqDto carsByUserReqDto);
    
    /**
     * 根据部门id获取设备列表
     *
     * @param remoteCarsByDeptReqDto 入参
     * @return RemoteCarResDto
     */
    @PostMapping("/getCarsByEnt")
    JsonResult<List<RemoteCarResDto>> getCarsByEnt(@RequestBody RemoteCarsByDeptReqDto remoteCarsByDeptReqDto);
    
    @GetMapping("/getActiveCountByUserId")
    JsonResult<Integer> getActiveCountByUserId(@RequestParam("userId") Long userId);

    
    @GetMapping("/getActiveCountByEntId")
    JsonResult<Integer> getActiveCountByEntId(@RequestParam("entId") Long entId);
    
    @GetMapping("/getActiveCarMsg")
    JsonResult<List<RemoteCarResDto>> getActiveCarMsg(@RequestParam("userId") Long userId,
                                                      @RequestParam("pageIndex") int pageIndex,
                                                      @RequestParam("pageSize") int pageSize);

    
    @GetMapping("/getActiveImeiByEnd")
    JsonResult<List<Long>> getActiveCarIdByImeiEnd(@RequestParam("imeiEnd") String imeiEnd);
    
    @PostMapping("/statisticByDepartment")
    JsonResult<List<RemoteCarStatisticResDto>> statisticByDepartment(@RequestParam("deptIdList") List<Long> deptIdList);
    
    @GetMapping("/hasDevice")
    JsonResult<Boolean> hasDevice(@RequestParam("deptId") Long deptId);
    
    @PostMapping("/getEnterpriseDeviceCount")
    JsonResult<List<EnterpriseDeviceCountResDto>> getEnterpriseDeviceCount(@RequestBody EnterpriseDeviceCountReqDto enterpriseDeviceCountReqDto);
    
    @PostMapping("/getEnterpriseDeviceAllCount")
    JsonResult<List<EnterpriseDeviceCountResDto>> getEnterpriseDeviceAllCount();
    
    @PostMapping("/getDepartmentDeviceCount")
    JsonResult<List<DepartmentDeviceCountResDto>> getDepartmentDeviceCount(@RequestBody DepartmentDeviceCountReqDto departmentDeviceCountReqDto);
    
    
    @GetMapping("/getCountByEntId")
    JsonResult<Integer> getCountByEntId(@RequestParam("entId") Long entId);
    
    @PostMapping("/getCountByEntIdList")
    JsonResult<List<EntCountResDto>> getCountByEntIdList(@RequestBody RemoteCountByEntIdReqDto countByEntIdReqDto);
    
    @GetMapping("/existsBound")
    JsonResult<Integer> existsBound(@RequestParam("userId") Long userId, @RequestParam("carId") Long carId);
    
    @GetMapping("/queryOfflineCarSingle")
    JsonResult<RemoteCarStaVo> queryOfflineCarSingle(@RequestParam("carId") Long carId,
                                                     @RequestParam("startTime") Integer startTime,
                                                     @RequestParam("endTime") Integer endTime);
    
    @PostMapping("/getDirectlyImeiList")
    JsonResult<List<String>> getDirectlyImeiList(@RequestBody TokenUser user);
    
    @PostMapping("/getDeviceOverview")
    JsonResult<DeviceOverviewVo> getDeviceOverview(@RequestBody TokenUser user, @RequestParam(value = "targetEntId", required = false) Long targetEntId);
    
    @PostMapping("/getAllCount")
    JsonResult<Integer> getAllCount(@RequestBody TokenUser user);
    
    @GetMapping("/getCarIdByImei")
    JsonResult<Long> getCarIdByImei(@RequestParam("imei") String imei);
    
    @GetMapping("/queryOfflineCarByImei")
    JsonResult<RemoteFleetCarSta> queryOfflineCarByImei(@RequestParam("imei") String imei);
    
    @PostMapping("/getCarsByObjectTypeLimit")
    JsonResult<List<CarDto>> getCarsByObjectTypeLimit(@RequestBody RemoteGetCarsByObjectTypeLimitDto remoteGetCarsByObjectTypeLimitDto);

    @PostMapping("/getCarsBySubFlagLimit")
    JsonResult<List<CarDto>> getCarsBySubFlagLimit(@RequestBody RemoteGetCarsBySubFlagLimitDto remoteGetCarsBySubFlagLimitDto);
    
    @PostMapping("/queryByObjectTypeAndNameAndImei")
    JsonResult<List<CarDto>> queryByObjectTypeAndNameAndImei(@RequestBody RemoteQueryByObjectTypeAndNameAndImeiDto reqDto);

    @PostMapping("/queryBySubFlagAndNameAndImei")
    JsonResult<List<CarDto>> queryBySubFlagAndNameAndImei(@RequestBody RemoteQueryBySubFlagAndNameAndImeiDto reqDto);
    
//    @PostMapping("/queryByObjectTypeAndNameAndImeiBatch")
//    JsonResult<List<CarDto>> queryByObjectTypeAndNameAndImeiBatch(@RequestBody RemoteQueryByObjectTypeBatchReqDto reqDto);
    
    @GetMapping("/getActiveByEntId")
    JsonResult<List<RemoteCarResDto>> getActiveByEntId(@RequestParam("entId") Long entId,
                                                       @RequestParam("pageIndex") Integer pageIndex,
                                                       @RequestParam("pageSize") Integer pageSize);
    
    @PostMapping("/fallbackVersion")
    JsonResult<Void> fallbackVersion(@RequestBody RemoteFallbackVersionReqDto remoteFallbackVersionReqDto);
    
    /**
     * 判断是否是视频设备
     * `deviceType` 0：普通设备，1：视频设备',
     *
     * @param imei imei号（单设备用户账号）
     * @return 视频设备 true：是，false：不是
     */
    @PostMapping("/isVideoDevice")
    BaseResult<Boolean> isVideoDevice(@RequestParam("imei") String imei);
    
    @PostMapping("/getByImeisForShip")
    JsonResult<List<RemoteCarResDto>> getByImeisForShip(@RequestBody RemoteCarImeiReqDto reqDto);
    
    @PostMapping("/getActiveCountDeviceByMachineType")
    Integer getActiveCountDeviceByMachineType(@RequestBody List<Integer> machineTypeIdList);
    
    @PostMapping("/getActivateDeviceByMachineType")
    List<RemoteCarImeiDto> getActivateDeviceByMachineType(@RequestBody Map<String, Object> page);
    
    @PostMapping("/queryByMachineNameOrImei")
    JsonResult<List<RemoteCarResDto>> queryByMachineNameOrImei(@RequestParam("searchValue") String searchValue);
    
    @PostMapping("/getCarGroupById")
    JsonResult<RemoteGetCarGroupResDto> getCarGroupById(Long groupId);
    
    @GetMapping("/getDeviceByEnt")
    JsonResult<List<RemoteCarImeiDto>> getDeviceByEnt(@RequestParam("entId") Long entId);
    
    @PostMapping("/validImei")
    JsonResult<RemoteValidInfoResVo> validImei(@RequestBody RemoteValidImeiReqDto reqDto);
    
    @PostMapping("/deleteRecordFegin")
    void deleteRecord(@RequestParam("batchId") Long batchId, @RequestParam("operateType") Integer operateType);

    @PostMapping("/findByCarNo")
    Map<String, List<RemoteCarInfoApi>> findByCarNo(@RequestBody RemoteCarInfoApiVo carInfoApiVo);
    
    @PostMapping("/fillCarInfo")
    JsonResult<CarDto> fillCarInfo(@RequestBody CarDto car);
    
    @GetMapping("/getCarStatusByImei")
    JsonResult<CarStatusDto> getCarStatusByImei(@RequestParam("imei") String imei, @RequestParam("mapOri") Integer mapOri);
    
    @PostMapping("/getS711LCarMileages")
    JsonResult<List<RemoteS711LMileageVo>> getS711LCarMileages(@RequestBody RemoteS711LMileageDto mileageDto);
    
    @PostMapping("/getS722LCarInfo")
    JsonResult<List<RemoteS722LCarInfoVO>> getS722LCarInfo(@RequestBody RemoteS722LCarDTO remoteS722LCarDTO);
    
    @PostMapping("/getComplexListApi")
    JsonResult<List<CarAllStatus>> getComplexListApi(@RequestBody CarListReq req);
    
    @GetMapping("/getByCarIdApi")
    JsonResult<com.swd.ljdw.api.pojo.device.api.CarDto> getByCarIdApi(@RequestParam("carId") Long carId);
    
    @PostMapping("/getByImeiApi")
    JsonResult<com.swd.ljdw.api.pojo.device.api.CarDto> getByImeiApi(@RequestParam("imei") String imei, @RequestBody TokenUser user);
    
    @PostMapping("/updateApi")
    JsonResult<Void> updateApi(@RequestBody com.swd.ljdw.api.pojo.device.api.CarDto car);
    
    @GetMapping("/getAllSyncCarJoinMsgFeign")
    JsonResult<List<CarJoin>> getAllSyncCarJoinMsgFeign();
    
    @GetMapping("/queryAllCarIdsByEntIdAndActive")
    JsonResult<List<Long>> queryAllCarIdsByEntIdAndActive(@RequestParam("targetEntId") Long targetEntId, @RequestParam("isActive") boolean isActive);

    @PostMapping("/getByUserIdPageApi")
    JsonResult<List<RemoteCarDto>> getByUserIdPageApi(@RequestBody TokenUser user, @RequestParam("userId") Long userId, @RequestParam("rowCount") Integer rowCount, @RequestParam("pageNO") Integer pageNO, @RequestParam("recursion") Boolean recursion, @RequestParam("mapType") Integer mapType);
    
    @GetMapping("/addImageAndBoundDevice")
    JsonResult<Boolean> addImageAndBoundDevice(@RequestParam("carId") Long carId, @RequestParam("imageId") String imageId, @RequestParam("deviceImageType") Integer deviceImageType);
    
    @GetMapping("/getActiveImeisCountFeign")
    JsonResult<Integer> getActiveImeisCountFeign();
    
    @GetMapping("/getActiveImeisByPageFeign")
    JsonResult<List<String>> getActiveImeisByPageFeign(@RequestBody Map<String, Object> page);

    @GetMapping("/listCarUserBatchByImei")
    JsonResult<List<RemoteCarUserDTO>> listCarUserBatchByImei (@RequestBody RemoteCarUserReqDto reqDto);

    @PostMapping("/getVideoCountStat")
    JsonResult<RemoteVideoCountStatResDto> getVideoCountStat(@RequestBody RemoteVideoCountStatReqDto reqDto);

    @PostMapping("/getCarIdsByMachineTypesCount")
    Integer getCarIdsByMachineTypesCount(@RequestBody RemoteMachineTypesReqDto machineTypesReqDto);

    @PostMapping("/getCarIdsByMachineTypes")
    List<RemoteCarResDto> getCarIdsByMachineTypes(@RequestBody RemoteMachineTypesReqDto machineTypesReqDto);

    @PostMapping("/countDeviceByParentLinkListApi")
    JsonResult<List<CountDeviceByParentLinkListResDto>> countDeviceByParentLinkListApi(@RequestBody CountDeviceByParentLinkListReqDto countDeviceByParentLinkListReqDto);

    @PostMapping("/resetPswForApi")
    JsonResult<Void> resetPswForApi(@RequestParam("id") Long id, @RequestParam("password") String password);

    @GetMapping("/getByUserIdForExport")
    JsonResult<RemoteExportResDto> getByUserIdForExport(@RequestParam("recursion") Boolean recursion, @RequestParam("userId") Long userId);

    @GetMapping("/queryByUserIdAndGroupIdPageCount")
    JsonResult<Integer> queryByUserIdAndGroupIdPageCount(@RequestParam("objectId") Long objectId,
                                                         @RequestParam("objectType") Integer objectType,
                                                         @RequestParam("carGroupId") Long carGroupId);
    @GetMapping("/getCarsByUserIdMachineTypeId")
    JsonResult<List<RemoteCarResDto>> getCarsByUserIdMachineTypeId(@RequestParam("allChildId") List<Long> allChildId,
                                                                   @RequestParam("machineTypeId")Integer machineTypeId);

    @GetMapping("/queryExpireCarPageApi")
    JsonResult<List<RemoteCarStaDto>> queryExpireCarPage(@RequestParam (required = false, value = "token")String token,
                                                         @RequestParam (required = false, value = "userId")Long userId,
                                                         @RequestParam(required = false,defaultValue = "false", value = "recursion")Boolean recursion,
                                                         @RequestParam (required = false, value = "serviceState")Integer serviceState,
                                                         @RequestParam (required = false, value = "type")Integer type,
                                                         @RequestParam (required = false, value = "startTime")Integer startTime,
                                                         @RequestParam (required = false, value = "endTime")Integer endTime,
                                                         @RequestParam (required = false,defaultValue = "20", value = "rowCount")Integer rowCount,
                                                         @RequestParam (required = false,defaultValue = "1", value = "pageNO")Integer pageNO,
                                                         @RequestParam (required = false,defaultValue = "1", value = "mapType") Integer mapType);


    @PostMapping("/queryExpireCarExportApi")
    void queryExpireCarExport(@RequestBody RemoteQueryExpireCarExport carExport);

    @PostMapping("/queryOfflineCarPageApi")
    JsonResult<List<RemoteCarStaDto>> queryOfflineCarPageApi(@RequestBody RemoteOfflineCarVo offlineCarVo);

    @GetMapping("/queryStopCarPageApi")
    JsonResult<List<RemoteCarStaDto>> queryStopCarPageApi(@RequestParam(value = "userId", required = false) Long userId,
                                                          @RequestParam(required = false,  defaultValue = "false", value = "recursion") Boolean recursion,
                                                          @RequestParam(required = false, value = "startTime") Integer startTime,
                                                          @RequestParam(required = false, value = "endTime") Integer endTime,
                                                          @RequestParam(required = false, defaultValue = "20", value = "rowCount")Integer rowCount,
                                                          @RequestParam (required = false, defaultValue = "1", value = "pageNO")Integer pageNO);

    @GetMapping("/getNotUseByUserIdsPageApi")
    JsonResult<List<CarDto>> getNotUseByUserIdsPageApi(@RequestParam(required = false, value = "userId")Long userId,
                                                       @RequestParam(required = false,defaultValue = "false", value = "recursion") Boolean recursion,
                                                       @RequestParam(required = false,defaultValue = "20", value = "rowCount") Integer rowCount,
                                                       @RequestParam(required = false,defaultValue = "1", value = "pageNO") Integer pageNO);

    @GetMapping("/infoForApi")
    JsonResult<com.swd.ljdw.api.pojo.device.api.CarDto> infoForApi(@RequestParam("carId") Long carId);

    @PostMapping("/queryOnlyMachineNameByUserIdAndGroupIdPage")
    JsonResult<List<RemoteCarResDto>> queryOnlyMachineNameByUserIdAndGroupIdPage(@RequestBody RemoteCarsByUserIdPageReqDto remoteCarsByUserIdPageReqDto);
}
