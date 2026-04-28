package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.device.CarStatusDto;
import com.swd.ljdw.api.pojo.device.DepartmentDeviceCountResDto;
import com.swd.ljdw.api.pojo.device.DeviceOverviewVo;
import com.swd.ljdw.api.pojo.device.EnterpriseDeviceCountResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarFenceBoundGroupResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarImeiDto;
import com.swd.ljdw.api.pojo.device.RemoteCarPageDto;
import com.swd.ljdw.api.pojo.device.RemoteCarReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarStatisticResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarUserDTO;
import com.swd.ljdw.api.pojo.device.RemoteCarsByDeptPageReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByUserReqDto;
import com.swd.ljdw.api.pojo.device.RemoteExpireCarCountOverviewResDto;
import com.swd.ljdw.api.pojo.device.RemoteExpireCarCountOverviewResV2Dto;
import com.swd.ljdw.api.pojo.device.RemoteFallbackVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemotePlatformUpdateReqDto;
import com.swd.ljdw.api.pojo.device.RemoteSaasCarBatchProcessDto;
import com.swd.ljdw.api.pojo.device.RemoteVideoCountStatReqDto;
import com.swd.ljdw.api.pojo.device.RemoteVideoCountStatResDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListReqDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListResDto;
import com.swd.ljdw.api.pojo.device.api.RemoteS711LMileageDto;
import com.swd.ljdw.api.pojo.device.api.RemoteS711LMileageVo;
import com.swd.ljdw.api.pojo.device.api.RemoteS722LCarDTO;
import com.swd.ljdw.api.pojo.device.api.RemoteS722LCarInfoVO;
import com.swd.ljdw.api.pojo.user.api.RemoteExportResDto;
import com.swd.ljdw.api.pojo.user.enterprise.EntCountResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.CarBaseResDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarExpireReq;
import com.swd.ljdw.device.entity.dto.CarGroupReq;
import com.swd.ljdw.device.entity.dto.CarGroupSimpleDto;
import com.swd.ljdw.device.entity.dto.CarGroupStatDto;
import com.swd.ljdw.device.entity.dto.CarListReq;
import com.swd.ljdw.device.entity.dto.CarPastDto;
import com.swd.ljdw.device.entity.dto.CarUserBase;
import com.swd.ljdw.device.entity.dto.mid.SaleBatchDto;
import com.swd.ljdw.device.entity.dto.mid.SearchDistributorDevicePageDto;
import com.swd.ljdw.device.entity.dto.mid.UserCount;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.mid.ValidImportInfoDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarImportReqDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarRefillReqDto;
import com.swd.ljdw.device.entity.dto.req.DeleteCarUpgradeReqDto;
import com.swd.ljdw.device.entity.dto.req.ExportDistributorDeviceReqDto;
import com.swd.ljdw.device.entity.dto.req.ExportGovernmentEnterpriseDeviceReqDto;
import com.swd.ljdw.device.entity.dto.req.ExportServiceProviderDeviceReqDto;
import com.swd.ljdw.device.entity.dto.req.FleetCarRequestDto;
import com.swd.ljdw.device.entity.dto.req.GetCarListReqDto;
import com.swd.ljdw.device.entity.dto.req.OverviewReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchDistributorDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchForRefillByImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchForUpgradeByImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchGovernmentEnterpriseDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchServiceProviderDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.UpdateDetailReqDto;
import com.swd.ljdw.device.entity.dto.res.CarBriefInfoResDto;
import com.swd.ljdw.device.entity.dto.res.DeviceDetailResDto;
import com.swd.ljdw.device.entity.dto.res.ImportInfoResDto;
import com.swd.ljdw.device.entity.dto.res.RefillInfoResDto;
import com.swd.ljdw.device.entity.dto.res.SearchDistributorDevicePageResDto;
import com.swd.ljdw.device.entity.dto.res.SearchForAllocationByImeiResDto;
import com.swd.ljdw.device.entity.dto.res.SearchForChangeByImeiResDto;
import com.swd.ljdw.device.entity.dto.res.SearchForRefillByImeiResDto;
import com.swd.ljdw.device.entity.dto.res.SearchForUpgradeByImeiResDto;
import com.swd.ljdw.device.entity.dto.res.SearchGovernmentEnterpriseDevicePageResDto;
import com.swd.ljdw.device.entity.dto.res.SearchServiceProviderDevicePageResDto;
import com.swd.ljdw.device.entity.dto.res.StatisticDepartmentDeviceCount;
import com.swd.ljdw.device.entity.dto.res.StatisticEnterpriseDeviceCount;
import com.swd.ljdw.device.entity.dto.res.UpgradeInfoResDto;
import com.swd.ljdw.device.entity.fleet.FleetCarSta;
import com.swd.ljdw.device.entity.fleet.FleetDownloadExpiredCarInfoListDto;
import com.swd.ljdw.device.entity.fleet.FleetExpiredCarInfoListDto;
import com.swd.ljdw.device.entity.fleet.NotExpireActiveCarVO;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.po.CarPreimportBatch;
import com.swd.ljdw.device.entity.po.CarPrerefillBatch;
import com.swd.ljdw.device.entity.po.CarPreupgradeBatch;
import com.swd.ljdw.device.entity.pojo.BatchSetAlarmSwitchRespDto;
import com.swd.ljdw.device.entity.pojo.CarAllMessage;
import com.swd.ljdw.device.entity.pojo.CarAllStatus;
import com.swd.ljdw.device.entity.pojo.CarBase;
import com.swd.ljdw.device.entity.pojo.CarBaseActive;
import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import com.swd.ljdw.device.entity.pojo.CarCount;
import com.swd.ljdw.device.entity.pojo.CarGroupCount;
import com.swd.ljdw.device.entity.pojo.CarPast;
import com.swd.ljdw.device.entity.pojo.CarSta;
import com.swd.ljdw.device.entity.pojo.CarStatus;
import com.swd.ljdw.device.entity.pojo.SaleArchive;
import com.swd.ljdw.device.entity.pojo.appToClient.car.ServiceStatusUpdateDTO;
import com.swd.ljdw.device.entity.pojo.business.MachineTypeSta;
import com.swd.ljdw.device.entity.pojo.carTask.CarTaskDto;
import com.swd.ljdw.device.entity.pojo.dto.pathPlan.CarBusinessPathPlanOriginDto;
import com.swd.ljdw.device.entity.pojo.message.CarUserDTO;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorCar;
import com.swd.ljdw.device.entity.pojo.openApi.CarInfoApi;
import com.swd.ljdw.device.entity.pojo.openApi.CarInfoApiVo;
import com.swd.ljdw.device.entity.pojo.query.CarTaskReq;
import com.swd.ljdw.device.entity.pojo.statussta.VolSta;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarFind;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarStatus;
import com.swd.ljdw.device.entity.pojo.vo.CarAlarmSwitchVo;
import com.swd.ljdw.device.entity.pojo.vo.CarOverviewVo;
import com.swd.ljdw.device.entity.pojo.vo.CarStatusCountVo;
import com.swd.ljdw.device.entity.pojo.vo.DeviceImageVo;
import com.swd.ljdw.device.entity.pojo.vo.MachineDataViewVo;
import com.swd.ljdw.device.entity.pojo.vo.OfflineCarVo;
import lombok.NonNull;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 账户service
 *
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CarService extends IService<Car> {

    /**
     * 获取图片
     * @param carId
     * @return
     */
    DeviceImageVo getImage(String carId);

    /**
     * 货期即将/已到期设备数量
     *
     * @author: saiuna
     * @Date: 2020/11/20  10:55
     */
    Integer getExpireCarListCount(Map<String, Object> params);

    /**
     * 通过carIds查询过期，即将过期设备数量
     */
    RemoteExpireCarCountOverviewResDto getExpireCarCount(TokenUser user);

    /**
     * 通过carIds查询过期，即将过期设备数量
     */
    RemoteExpireCarCountOverviewResV2Dto getExpireCarCountV2(TokenUser user);

    /**
     * 获取本月新增设备数量（含子用户）
     * @param params
     * @return
     */
    Integer getIncreaseMachine(Map<String,Object> params);

    /**
     * 通过组织id查询过期or即将过期设备数量
     * @param entId 组织id
     * @param expired 是否过期
     * @return 数量
     */
    Integer getExpireCarCountByEntId(Long entId, Boolean expired);

    /**
     * 通过部门id查询过期or即将过期设备数量
     * @param deptId 部门id
     * @param expired 是否过期
     * @return 数量
     */
    Integer getExpireCarCountByDeptId(Long deptId, Boolean expired);

    /**
     * 货期即将/已到期设备
     *
     * @author: saiuna
     * @Date: 2020/11/20  10:55
     */
    List<CarBaseResDto> getExpireCarList(Map<String, Object> params);

    /**
     * 货期即将/已到期设备-包含子级
     */
    List<CarBaseResDto> getExpireCarListSub(CarExpireReq params, Long userId);

    /**
     * 获取车辆状态
     * @author: saiuna
     * @Date: 2020/11/18  18:47
     */
    List<CarStatus> getStatusByCarIds(List<Long> targetCarIds);

    /**
     * 添加
     *
     * @param carDto 传输实体
     * @return boolean
     */
    boolean insert(CarDto carDto);

    boolean batchInsert(List<CarDto> carDtos);

    /**
     * 根据车牌号查找
     * @return
     */
    CarDto getByCarNO(String carNO);

    /**
     * 根据imei号查找
     *
     * @param imei
     * @return
     */
    CarDto getByImei(String imei);

    CarDto getBySimNO(String simNO);

    CarDto getByImeiServiceTime(String imei);

    /**
     * 根据imei批量查询
     *
     * @param imeis
     * @return
     */
    List<CarDto> getByImeis(List<String> imeis);

    /**
     * 查询未激活终端数量
     * 数据库获取修改为从树组件获取数据
     *modify by xuejun on 2019-10-22
     */
    Integer getNotActiveCount(Long userId);

    /**
     * 根据车辆id查找
     *
     * @param carId
     * @return
     */
    CarDto getByCarId(Long carId);

    Integer findByImei(Long carId);

    CarDto getByCarIdServiceTime(Long carId);

    /**
     * 根据车辆id获取用户id
     * @param carId
     * @return
     */
    Long getUserIdByCarId(Long carId);

    /**
     * 根据用户id查询
     *
     * @param userId
     * @return
     */
    List<CarDto> getByUserId(Long entId);

    /**
     * 根据企业ID获取IMEI列表
     */
    List<String> getImeisByEntId(Long entId);

    /**
     * 根据用户id和群组id查询树车辆
     * @param deptId
     * @param carGroupId
     * @return
     */
    List<String> getImeiByEntIdAndGroupId(Long entId, Long carGroupId);

    /**
     * 根据用户id和群组id查询树车辆
     * @return
     */
    List<TreeCar> getTreeByUserIdAndGroupIdLimit(Long userId,Long carGroupId, Integer size);


    /**
     * 根据用户id和群组id查询树视频设备车辆
     *
     * @param userId
     * @param carGroupId
     * @param name
     * @return
     */
    List<TreeCar> getTreeVideoCarByObjectTypeAndGroupId(Long carGroupId, String name, Long objectId, Integer objectType);

    /**
     * 根据用户id和群组id查询树车辆
     * @return
     */
    List<TreeCarFind> getTreeByUserIdAndGroupIdPage(Boolean subFlag, Long userId, List<Long> carGroupId);

    List<TreeCarFind> getTreeByObjectTypeAndGroupIdPage(Boolean subFlag, List<Long> carGroupId, Long objectId, Integer objectType);

    List<TreeCarFind> getTreeBySubFlagAndGroupIdPage(Boolean subFlag, List<Long> carGroupId, Long entId, List<Long> versionIds, String parentLink);


    /**
     * 根据用户id和群组id查询树车辆(不包含未用车辆)
     * @param userId
     * @param carGroupId
     * @return
     */
    List<CarAllMessage> GetTreeByUserIdAndGroupId(Long userId, Long carGroupId, Integer pageNO, Integer rowCount, Integer status);

    /**
     * 根据分组id分组统计
     * @param userId
     * @return
     */
    List<CarGroupCount> getCarGroupCount(Long userId);

    /**
     * 根据车辆id查询树车辆
     * @param carId
     * @return
     */
    TreeCar getTreeByCarId(Long carId);


    /**
     * 根据车辆id查询树车辆
     * @param carId
     * @return
     */
    TreeCarFind getTreeByCarIdTreeCarFind(Long carId);

    /**
     * 更新
     *
     * @param carDto
     */
    void update(CarDto carDto);

    void updateWithServiceTime(CarDto car, TokenUser user, String oldServiceTime);

    void updatePlateformTime(CarDto carDto);

    void updateCustomeExpireTimeAndServiceTime(CarDto carDto);

    /**
     * 删除
     *
     * @param carId
     */
    void del(Long carId);

    /**
     * 批量删除
     *
     * @param carIds
     */
    void del(List<Long> carIds);

    /**
     * 并发批量删除
     * @param parentLink
     */
    void delCarBatchAsync(String parentLink);

//	/**
//	 * 删除
//	 * @param carId
//	 */
//	void del(Long carId, String isRepair);

//	/**
//	 * 删除
//	 * @param carId
//	 */
//	void del(Long carId, String isRepair);

    /**
     * 获取IMEI
     *
     * @param carId
     * @return
     */
    String getImei(Long carId);

    /**
     * 更新密码
     *
     * @param carId
     * @param password
     */
    void updatePsw(Long carId, String password);

    /**
     * 根据用户id查询总数
     *
     * @param userId
     * @return
     */
    Integer queryByUserIdPageCount(Long userId);

    /**
     * 根据用户id和组id查询总数
     *
     * @param userId
     * @param objectType
     * @param carGroupId
     * @return
     */
    Integer queryByUserIdAndGroupIdPageCount(Long objectId, Integer objectType, Long carGroupId);

    /**
     * 根据部门id和组id查询总数
     * @param deptId
     * @param carGroupId
     * @return
     */
    Integer queryByEntIdAndGroupIdPageCount(Long entId, Long carGroupId, Boolean active, List<Long> versionIds);

    /**
     * 根据用户id查询总数包含下级
     * @param userId
     * @param recursion
     * @return
     */
    Integer queryBySubUserIdSPageCount(Long userId,Boolean recursion);

    /**
     * 根据用户id分页查询
     *
     * @param userId
     * @param rowCount
     * @param pageNO
     * @return
     */
    List<CarDto> queryByUserIdPage(Long userId, Integer rowCount, Integer pageNO);

    /**
     * 根据用户id和组id查询
     * @param userId
     * @param carGroupId
     * @param rowCount
     * @param pageNO
     * @return
     */
    List<CarDto> queryByUserIdAndGroupIdPage(Long userId, Integer userType,Long carGroupId,Integer rowCount,Integer pageNO);

    List<CarDto> queryByEntIdAndGroupIdPage(Long entId, Long carGroupId, Integer pageIndex, Integer pageSize, Boolean active, List<Long> versionIds);
    List<Long> queryAllCarIdsByEntIdAndGroupId(Long entId, Long carGroupId);
    
    List<Long> queryAllCarIdsByEntIdAndGroupId(Long entId, Long carGroupId, boolean subFlag);

//    List<Long> queryAllCarIdsByObjectIdAndGroupId(Long objectId,Integer objectType ,Long groupId);
    List<CarDto> queryAllCarsByEntIdPage(Long entIds, Integer pageIndex, Integer pageSize);

    /**
     * 根据用户id分页查询包含下级
     *
     * @param userId
     * @param rowCount
     * @param pageNO
     * @return
     */
    List<CarDto> queryBySubUsersIdPage(Long userId, Integer rowCount, Integer pageNO, Boolean recursion);

    /**
     * 根据用户Id分页查询
     * @param userId
     * @param rowCount
     * @param pageNO
     * @return
     */
    List<CarAllStatus> queryStateByUserIdPage(Long userId, Integer rowCount, Integer pageNO, Integer timeZoneSecond);

    /**
     * 设置分组id
     *
     * @param carId
     * @param carGroupId
     */
    void setCarGroupId(Long carId, Long carGroupId);

    /**
     * 重置分组id
     *
     * @param carGroupId
     */
    void resetCarGroupId(Long carGroupId);

    /**
     * 设置分组id为空
     * @param carId
     */
    void resetCarGroupIdNull(Long carId);

    /**
     * 根据名称搜索
     * @param userId
     * @param name
     * @return
     */
    List<TreeCar> queryByName(Long userId,String name);

    /**
     * 在指定用户中根据名称搜索
     * @param userIds
     * @return
     */
    List<TreeCar> queryByNameInUserIds(List<Long> userIds,String name);

    /**
     * 根据imei或者设备名称查询
     * @param name
     * @return
     */
    List<TreeCar> queryByNameAndImei(String name, Integer objectType, List<Long> objectIds);

    List<TreeCar> queryByNameAndImei(String name, Integer objType, Long objId, Integer subFlag, String parentLink);

    /**
     * 根据设备名称或者IMEI号查询
     * @param condition
     * @return
     */
    List<CarDto> queryByMachineNameOrImei(String condition);

    /**
     * 根据用户id或者IMEI号分页查询
     * @return
     */
    List<CarDto> queryByUserIdAndNameAndImei(TokenUser userToken, Long userId, String search, Integer pageSize, Integer pageNo, Map<String, Object> extraParams);

    /**
     * 根据设备名称或者IMEI号 carNO SIM号查询
     * @param condiion
     * @return
     */
    List<CarDto> queryByMNameOrImeiOrSimOrCarNO(String condiion);

    /**
     * 根据设备名称模糊查询指定组织列表下的设备
     *
     * @param entIdList          组织id列表
     * @param deptIdList         所属部门id列表
     * @param machineName        设备名称
     * @param supportFuzzySearch
     *
     * @return List<CarDto>
     */
    List<CarDto> queryByMachineName(String machineName, Boolean isAdmin, Long entId, boolean supportFuzzySearch);

    /**
     * 通过imei号模糊查询指定组织列表下的设备
     *
     * @param imei       imei
     * @param entIdList  组织id列表
     * @param deptIdList 所属部门id列表
     * @return List<CarDto>
     */
    List<CarDto> queryByImei(String imei, Boolean isAdmin, Long entId);

    /**
     * 根据用户Id批量查询车辆总数
     *
     * @param userId
     * @param recursion
     * @return
     */
    Integer queryAllCarsByUserIdsPageCount(Long userId, Boolean recursion);

    /**
     * 根据用户id查询车辆
     *
     * @param userId    用户id
     * @param recursion 是否包含下级用户 默认false
     * @param rowCount  行数
     * @param pageNO    页数
     * @return List<CarDto>
     */
    List<CarDto> queryAllCarsByUserIdsPage(Long userId, Boolean recursion, Integer rowCount, Integer pageNO);

    /**
     * 根据用户id批量查询未激活总数
     * @param userId
     * @param recursion
     * @return
     */
    Integer queryNotUseByUserIdsPageCount(Long userId,Boolean recursion);

    /**
     * 根据用户id批量查询未激活分页数据
     * @param userId
     * @param recursion
     * @param rowCount
     * @param pageNO
     * @return
     */
    List<CarDto> queryNotUseByUserIdsPage(Long userId,Boolean recursion,Integer rowCount,Integer pageNO);

    Integer queryExpireCount(Long userId, Integer serviceState);

    /**
     * 按条件查询  平台 或者 用户过期
     */
    Integer findExpireCount(Long userId,Boolean recursion,Integer type,Integer expireMaxDay);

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
     * 根据条件查询过期分页数据
     * @param userId
     * @param recursion
     * @param serviceState
     * @param type
     * @param startTime
     * @param endTime
     * @param rowCount
     * @param pageNO
     * @return
     */
    List<CarSta> queryExpireCarPage(Long userId, Boolean recursion, Integer serviceState, Integer type, Integer startTime, Integer endTime, Integer rowCount, Integer pageNO);

    /**
     * 根据条件查询离线总数
     * @return
     */
    Integer queryOfflineCarPageCount(OfflineCarVo offlineCarVo);

    /**
     * 根据条件查询离线分页数据
     * @return
     */
    List<CarSta> queryOfflineCarPage(OfflineCarVo offlineCarVo);

    /**
     * 根据条件查询单个设备离线数据
     */
    CarSta queryOfflineCarSingle(Long carId, Integer startTime, Integer endTime);

    /**
     * 根据条件查询静止总数
     * @param userId
     * @param recursion
     * @param startTime
     * @param endTime
     * @return
     */
    Integer queryStopCarPageCount(Long userId,Boolean recursion,Integer startTime,Integer endTime);

    /**
     * 根据条件查询在线总数
     *
     * @param
     * @param userToken
     *
     * @return
     */
    Integer queryOnlineCarCount(TokenUser userToken, Long userId, String nameOrImei, Map<String, Object> extraParams);

    /**
     * 根据条件分页查询在线车辆
     *
     * @param
     * @param userToken
     *
     * @return
     */
    List<CarDto> queryOnlineCarPage(TokenUser userToken, Long userId, String nameOrImei, Integer rowCount, Integer rowIndex, Map<String, Object> extraParams);

    /**
     * 根据条件查询离线（包括未激活）总数
     * @param
     * @return
     */
    Integer queryOfflineAndUnActiveCarCount(Long userId, String nameOrImei);

    /**
     * 根据条件分页查询离线（包括未激活）车辆
     * @param
     * @return
     */
    List<CarDto> queryOfflineAndUnActiveCarPage(Long userId, String nameOrImei, Integer rowCount, Integer rowIndex);

    /**
     * 根据条件查询离线（不包括未激活，但包括未定位）总数
     *
     * @param
     * @param userToken
     *
     * @return
     */
    Integer queryOfflineCarCount(TokenUser userToken, Long userId, String nameOrImei, Map<String, Object> extraParams);

    /**
     * 根据条件分页查询离线（不包括未激活）车辆
     * @param
     * @return
     */
    List<CarDto> queryOfflineCarPage(TokenUser userToken, Long userId, String nameOrImei, Integer rowCount, Integer rowIndex,Map<String, Object> extraParams);


    /**
     * 根据条件查询未激活总数
     *
     * @param
     * @param userToken
     *
     * @return
     */
    Integer queryUnActiveCarCount(TokenUser userToken, Long userId, String nameOrImei, Map<String, Object> extraParams);

    /**
     * 根据条件分页查询未激活车辆
     *
     * @param
     * @param userToken
     *
     * @return
     */
    List<CarDto> queryUnActiveCarPage(TokenUser userToken, Long userId, String nameOrImei, Integer rowCount, Integer rowIndex, Map<String, Object> extraParams);

    /**
     * 根据条件查询静止分页数据
     * @param userId
     * @param recursion
     * @param startTime
     * @param endTime
     * @param rowCount
     * @param pageNO
     * @return
     */
    List<CarSta> queryStopCarPage(Long userId,Boolean recursion,Integer startTime,Integer endTime,Integer rowCount,Integer pageNO);

    /**
     * 根据imei后几位搜索车辆
     * @param user
     * @param condition
     * @return
     */
    CarDto queryTop1ByImei(UserDto user, String condition);

    /**
     * 销售车辆
     * @param car
     */
    void updateSale(CarDto car);

    /**
     * 批量更新服务日期
     *
     * @param carIds
     * @param customExpireTime
     * @return 平台到期时间少于修改后的用户到期时间的设备id列表
     */
    List<Long> updateCustomExpireTimeBatch(List<Long> carIds, String customExpireTime, TokenUser tokenUser);

    List<Long> filterAndGetInvalidCustomExpireTimeCarIdList(List<CarDto> carDtoList, String customExpireTime);

    /**
     * 批量更新服务日期
     *
     * @param carDtoList
     * @param customExpireTime
     * @param user
     */
    void updateCustomExpireTimeBatchByCar(List<CarDto> carDtoList, String customExpireTime, TokenUser user);

    /**
     * 批量转移车辆
     * @param userId
     * @param carIds
     */
    void updateTransferBatch(Long userId,List<Long> carIds);

    List<CarPast> getList();

    /**
     * 获取用户
     *
     * @author: saiuna
     * @Date: 2020/11/13  17:34
     */
    List<CarPastDto> getList(List<Long> carId);

    /**
     * 根据imei号批量查询
     * @param imeis
     * @return
     */
    List<CarDto> queryByImeiBatch(List<String> imeis);

    /**
     * 根据imei号批量查询
     * @param userId
     * @param userType
     * @param imeis
     * @return
     */
    List<CarDto> selectByImeiBatch(TokenUser user, List<String> imeis);

    Integer getImeiCount(List<String> imeis,Long userId);
    /**包含下级*/
    Integer getImeiCountIncludeChild(List<String> imeis, List<Long> userIds);

    /**
     * 根据用id批量查询
     *
     * @param remoteCarReqDto
     * @return
     */
    List<CarDto> getByObjectIds(RemoteCarReqDto remoteCarReqDto);

    /**
     * 根据用id批量查询
     *
     * @param remoteCarReqDto
     * @return
     */
    List<CarDto> getBySubFlag(Long entId, Integer subFlag, String parentLink);

    /**
     * 根据版本ID进行统计设备数量
     *
     * @param versionId
     * @param expired 是否过期（1：过期 0：未过期）
     * @return
     */
    Long countCarVersionStatic(Long versionId, Integer expired, Long entId, String parentLink, Integer subFlag, Integer days);

    /**
     * 根据车辆Id批量查询
     *
     * @param carIds
     * @return
     */
    List<CarDto> getByCarIds(List<Long> carIds);

    /**
     * 路线规划业务专用
     * */
    List<CarBusinessPathPlanOriginDto> getCarBusinessPathPlanByCarIds(List<Long> carIds);

    /**
     * 根据用户id批量查询
     * @param userId 用户id
     * @return List<Long>
     */
    List<Long> getCarIdsByUserId(Long userId);

    /**
     * 根据用户Id批量查询-不含未激活
     * @param userId
     * @return
     */
    List<Long> getCarIdsByUserIds(Long userId);

    /**
     * 根据用户id和分组id查询车辆
     *
     * @param deptId
     * @param carGroupId
     * @return
     */
    List<CarGroupSimpleDto> getCarByGroupId(Long entId, Long carGroupId);

    List<CarDto> getByObjectIdsAndGroupId(List<Long> objectIdList,Integer objectType,Long carGroupId, Boolean active);

    List<CarDto> getBySubFlagAndGroupId(Long objId,Integer objectType,Long carGroupId, Boolean active, Integer subFlag, String parentLink);

//    List<CarDto> listActiveByObjIdsGroupIdMachineTypes(List<Long> objectIdList,Integer objectType,Long carGroupId, Boolean active, List<Integer> machineTypes, Integer packVersion, Integer offeset);

//    List<CarDto> getByObjectIdsAndGroupIdPage(List<Long> objectIdList,Integer objectType,Long carGroupId, Integer rowIndex, Integer rowCount);

    List<TreeCar> getByObjectIdsAndGroupIdLimit(List<Long> objectIdList,Integer objectType,Long carGroupId,Integer size);

    /**
     * 查询上月导入的设备量
     * @return 设备量
     */
    Integer getLastMonthImportCount();

    Map<Integer, CarGroupStatDto> statisticCountByUserId(Long userId);

    List<TreeCarStatus> getTreeCarStatusByUserIdAndGroupId(Long userId, Long carGroupId);

    /**
     * 批量重置密码
     *
     * @param imeis    imei列表
     * @param password 密码
     */
    void resetPsws(String imeis, String password);

    void setCarGroupIdBatch(List<Long> carIds, Long carGroupId);

    /**
     * 批量修改设备型号
     *
     * @param imeis
     * @param machineTypeId
     */
    void updateCarMachineTypeBatch(String machineTypeName, List<String> imeis, Integer machineTypeId, Boolean wireless, Integer deviceType);

    /**
     * 批量更新设备类型
     *
     * @param deviceType
     */
    void updateTcarTypeBatch(String machineTypeName, List<String> imeis, Integer machineTypeId, Boolean wireless, Integer deviceType);

    /**
     * 批量更新设备信息于 redis
     *
     * @author: saiuna
     * @Date: 2020/9/30  11:06
     */
    void updateBatchCarToRedis(List<String> imeis, Integer machineTypeId, Boolean wireless);

    /**
     * 根据用户ID获取未用车辆
     * @param userId
     * @return
     */
    List<TreeCar> getAllNotActiveCar(Long userId);

    List<Long> getByImeiBatch(String[] imeis);

    /**
     * 批量修改设备名称
     * @author: saiuna
     * @Date: 2020/9/30  11:00
     */
    void updateCarMachineNameBatch(String machineTypeName, List<Long> carIds, Integer machineTypeId, Boolean wireless);

    /**
     * 批量获取设备与用户关联关系
     * @author: saiuna
     * @Date: 2020/10/10  10:06
     */
    List<CarUserDTO> getCarUserBatchByCarId(Long[] carIds);

    List<CarUserDTO> getCarUserBatchByImei(List<String> imeis);

    /**
     * 根据条件查询过期总数 升级版
     *
     * @author: saiuna
     * @Date: 2020/12/4  10:09
     * @Date: 2020/12/4  10:09
     */
    Integer queryExpireCarCount(Long parentId, Long userId, Boolean recursion, Integer serviceState);

    List<CarDto> getActiveTimeByImeiBatch(String[] arr, String parentLink);

    /**
     * 根据用户统计车辆信息
     *
     * @param userIds 用户id列表
     * @param active 是否激活
     * @return Integer
     */
    Integer getCarsByUserCount(List<Long> userIds, Boolean active, List<Long> versionIds);

    /**
     * 根据用户获取车辆信息
     *
     * @param userIds 用户id列表
     * @param active 是否激活
     * @param pageIndex 页数
     * @param pageSize 页数大小
     * @return List<CarDto>
     */
    List<CarDto> getCarsByUser(List<Long> userIds, Boolean active, Integer pageIndex, Integer pageSize, List<Long> versionIds);

    /**
     * 根据部门获取车辆信息
     *
     * @param deptId 部门id
     * @param active 是否激活
     * @return List<CarDto>
     */
    List<CarDto> getCarsByEnt(Long deptId, Boolean active);

    List<String> getImeisByUser(Long userId, Boolean isActice);

    List<CarDto> queryCarWithPage(Map<String, Object> map);

    /**
     * 获取最新的一辆车
     * @Date: 2021/2/1  14:04
     */
    CarDto getNewCarbyUser(Long userId);

    CarDto getNewCarbyObjectId(Long objectId, Integer objectType);

    /**
     * 获取用户下已激活的carIds
     * @Date: 2021/2/4  18:27
     */
    List<Long> getActiveCarIdsByUser(Long userId);

    JsonResult getActiveCount(User user, Boolean recursion, String startTime, String endTime);

    /**
     * 获取已激活的数量
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param objectIdList 对象列表
     * @param objectType 对象类型
     * @return 数量
     */
    Integer getActiveCarCount(String startTime,String endTime, String parentLink, Long entId, Boolean subFlag);

    /**
     * 仅获取imei 和carId
     * @Date: 2021/2/22  11:42
     */
    List<CarDto> getActiveImeiAndCarIdByUser(Long userId);

    List<String> getActiveImeisByUser(Long userId);

    Integer getActiveCountByUserId(Long userId);

    @Deprecated
    Integer getActiveCountByDeptId(Long deptId);

    List<CarDto> getActiveCarMsg(Long userId, int pageIndex, int pageSize);

    List<CarDto> getActiveByDeptId(Long deptId, int pageIndex, int pageSize);

    /**
     * 获取设备类型统计
     * @author saiuna
     * @Date: 2021/2/23  10:38
     * @param map
     */
    List<MachineTypeSta> getMachineTypeSta(Map<String, Object> map);

    /**
     * 获取基础车辆信息  >> imei,carId, 时间字段
     * @author saiuna
     * @Date: 2021/2/23  18:42
     */
    List<CarDto> getBasebyCarIds(List<Long> carIds);

    /**
     * 获取基础车辆信息  >> imei,carId, 时间字段
     *
     * @author saiuna
     * @Date: 2021/2/23  18:42
     */
    CarDto getBasebyCarId(Long carId);

    /**
     * 获取含服务时间的基础信息
     *
     * @author saiuna
     * @Date: 2021/6/8  12:41
     */
    CarDto getBasebyImei(String imei);

    /**
     * 根据用户和分组获取车辆
     * @author saiuna
     * @Date: 2021/3/2  9:40
     */
    List<CarDto> getCarByUserAndGroupId(Long userId, Integer userType, Long groupId);

    /**
     * 根据用户 获取（含下级的）已激活的设备车辆
     * @author saiuna
     * @Date: 2021/3/9  13:45
     */
    List<TreeCar> getCarsWithSub(Long userId);

    List<TreeCar> getVideoCarsWithSub(Long userId,String name);

    Long countCarsWithSub(Long userId);

    List<TreeCar> getCarsWithSubPage(Long userId, Integer pageNo, Integer pageSize);

    Map<String, Object> getComplexList(CarListReq req, UserDto user);

    /**
     * 统计在线当前用户下在线、离线、未使用数量
     *
     * @param req  status  设备状态 1： 在线 2: 离线： 3：未激活
     * @param user
     */
    Integer getOnlineStatusCar(CarListReq req, UserDto user);

    void getComplexListExport(CarListReq req, UserDto user, HttpServletResponse response);

    /***
     * 主要根据设备类型来获取相关设备
     * @param machineTypes 不可为空
     * @param entId
     * @param active
     * @param subFlag 是否包含下级
     * @param groupId 车辆分组
     * @return
     */
    List<String> getImeisByMachineType(@NonNull List<Integer> machineTypes, Long entId, Boolean active, Boolean subFlag, Integer groupId);


    /***
     * 主要根据设备类型来获取相关设备
     * @param machineTypes 不可为空
     * @param entId
     * @param active
     * @param subFlag 是否包含下级
     * @param groupId 车辆分组
     * @return
     */
    List<CarDto> listCarDtoByMachineType(@NonNull List<Integer> machineTypes, Long entId, Boolean active, Boolean subFlag, Integer groupId);
    /**
     * 获取设备名称
     * @author saiuna
     * @Date: 2021/4/2  11:00
     */
//    List<CarDto> getMachineNameAndImei(Collection imeis);

    /**
     * 根据基础条件获取车辆的基本信息
     *
     * @author saiuna
     * @Date: 2021/4/7  15:48
     */
    List<TreeCar> getCarsByBaseCndition(CarGroupReq req);

    List<TreeCar> getTopCarByMap(Integer top, Boolean isActive);

    List<TreeCar> getTopVideoCarByMap(Integer top,String name);

    @Deprecated
    List<CarBaseResDto> getUserNameByCarIds(List<Long> carIds);

    @Deprecated
    List<CarBaseResDto> getUserNameByImeis(List<String> imeis);

    String getImeiByCarId(Long carId);

    Long getCarIdByImei(String imei);

    List<String> getImeisByCarIds(List<Long> carIds);

    List<String> checkImeisByImeis(List<String> imeis);

    List<Long> getCarIdsByImeis(List<String> imeis);

    List<Long> checkCarIdsByCarIds(List<Long> carIds);

    /**任务导出*/
    void handleTaskExport(CarTaskReq req, UserDto userDto);

    Integer getCountByMap(Map<String, Object> params);

    List<CarTaskDto> getTaskCarByPage(Map<String, Object> params, TimeRangePageDto pageDto);

    List<CarTaskDto> getAllTaskCarInfo(Map<String, Object> params);

    /***
     * 主要根据设备类型来获取相关设备
     * @param machineTypes 不可为空
     * @param userId
     * @param userType
     * @param active 是否激活
     * @param subFlag 是否包含下级
     * @param groupId 车辆分组
     * @return
     */
    Integer getMachineTypeCount(List<Integer> machineTypes, Long userId, Integer userType, Boolean active, Boolean subFlag, Integer groupId);

    @Deprecated
    List<CarBaseResDto> getCarUserByCarIds(List<Long> carIds);

    List<CarBaseResDto> getCarDtoByCarIds(List<Long> carIds);

    @Deprecated
    Long queryCarBaseTotal(Map<String, Object> params);

    @Deprecated
    List<CarBaseResDto> queryCarBasePage(Map<String, Object> params);

    /**
     * @deprecated 替换方法
     * 不分页获取
     * @param params
     * @return List<CarBaseResDto>
     */
    @Deprecated
    List<CarBaseResDto> queryAllCarBase(Map<String, Object> params);

    /***
     * 模糊查询设备
     * @param user
     * @param subFlag 是否包含下级
     * @param name
     * @param entId
     * @return
     */
    List<TreeCar> queryByNameInUserType(TokenUser user, Boolean subFlag, String name, Long entId);

    /***
     * 模糊查询设备
     * @param user
     * @param subFlag 是否包含下级
     * @param name
     * @return
     */
    List<TreeCar> queryByNameInUserTypeAndEntId(TokenUser user, Boolean subFlag, String name, Long entId);

    /**
     * 填充车辆信息
     *
     * @param carDto 车辆信息
     */
    void fillCarInfo(CarDto carDto, TokenUser user);

    /**
     * 获取车辆修改模板
     * @param userToken 用户
     * @return 下载地址
     */
    String getDemoModifyExcelUrl(TokenUser userToken);

    Map<String,List<CarInfoApi>> findByCarNo(CarInfoApiVo carInfoApiVo);

    /**
     * 根据imei查找设备类型
     * @param imei
     * @return
     */
    int selectDeviceType(String imei);

    /**
     * 通知树形组件更新数据
     */
    void sendServiceStateToTree(CarDto carDto);

    /**
     * C端-更新设备服务状态
     * @param serviceStatusUpdateDTO C端设备服务状态
     * @return Integer
     */
    Integer updateClientServiceStatus(ServiceStatusUpdateDTO serviceStatusUpdateDTO);

    /**
     * C端-批量更新设备服务状态
     * @param serviceStatusUpdateDTO C端设备服务状态
     * @return Integer
     */
    Integer updateClientServiceStatusBatch(ServiceStatusUpdateDTO serviceStatusUpdateDTO);

    /**
     * 通过carId查询设备所属服务商
     * @param carId 设备id
     * @return 服务商id
     */
    @Deprecated
    Long getServiceUserIdByCarId(Long carId);

    MonitorCar getMonitorCarByCarId(Long carId);

    List<MonitorCar> getMonitorCarsByCarIds(List<Long> carIds, Long carGroupId);

    /**
     * 查询车辆信息
     *
     * @param user       登录用户
     * @param entId      企业id
     * @param limitSize  条目
     * @param deviceType 设备类型
     * @param name       IMEI/设备名称模糊查询
     * @return List<MonitorCar>
     */
    List<MonitorCar> getMonitorCarsByEntIdWithSub(TokenUser user, Long entId, Integer limitSize, Integer deviceType, String name);

    /**
     * 查询车辆信息
     *
     * @param deptId     部门id
     * @param carGroupId 分组id
     * @param activeFlag 是否激活
     * @param limitSize  条目
     * @param deviceType 设备类型
     * @return List<MonitorCar>
     */
    List<MonitorCar> getMonitorCarsByEntId(Long entId, Long carGroupId, Integer activeFlag, Integer limitSize, Integer deviceType, String name);

    List<MonitorCar> getMonitorCarsByObjectType(Long objectId, Integer objectType, Long carGroupId, Integer activeFlag, Integer limitSize, Integer deviceType);

    /**
     * 根据用户id查询
     * @param userId
     * @return
     */
    List<CarDto> getCarListByUserId(Long userId);

    List<CarBase> getAllExpire();

    /**
     * 单个更新车辆状态
     */
    void updateServiceStateSingle(Long carId, Integer serviceState);

    Long getMaxCarId();

    List<Long> getActiveCarIdsByRand(long begin, long end);

    /**
     * 激活数量
     */
    List<CarCount> carAll(String startTime, String endTime);
    /**
     * 根据imei列表获取已激活的设备信息
     * @param imeiList imei列表
     * @return List<CarDto>
     */
    List<CarDto> getByImeiListActive(List<String> imeiList);

    @Deprecated
    CarUserBase getBaseByCarId(Long carId);

    /**
     * 获取当前最大的设备id
     * @return
     */
    Long findMaxCarId();

    /**
     * 根据用户分组获取用户(编号，名称)及数量
     * @param carIds 车辆id列表
     * @param search 搜索条件
     * @return List<RemoteCarFenceBoundGroupResDto>
     */
    List<RemoteCarFenceBoundGroupResDto> queryGroupBound(List<Long> carIds, String search);

    /**
     * 根据用户id和设备id列表获取设备信息
     * @param carIds 设备id列表
     * @param userId 用户id
     * @param search 查询条件
     * @return List<RemoteCarResDto>
     */
    List<RemoteCarResDto> getCarsByUserAndId(List<Long> carIds, Long userId, String search);

    List<RemoteCarResDto> getCarsByObjectTypeAndId(List<Long> carIds, Long objectId, Integer objectType, String search);

    /**
     * 根据用户id和设备id列表获取设备列表(统计总数)
     * @param deptIds
     * @param inCarIds 包含的设备列表(和notInCarIds不共存)
     * @param notInCarIds 不包含的设备列表(和inCarIds不共存)
     * @param pageIndex 页数
     * @param pageSize 页数大小
     * @return Integer
     */
    Integer getCarsByEntIdCount(List<Long> deptIds, List<Long> inCarIds, List<Long> notInCarIds, Integer pageIndex, Integer pageSize);

    /**
     * 根据用户id和设备id列表获取设备列表(分页)
     * @param reqDto
     * @return List<RemoteCarResDto>
     */
    JsonResult<List<RemoteCarResDto>> getCarsByEntIdPage(RemoteCarsByDeptPageReqDto reqDto);

    /**
     * 根据用户获取设备id列表
     * @param objectId 用户id
     * @param objectType 用户类型
     * @param searchValue 查询条件
     * @param includeChild 是否包含下级
     * @return List<Long>
     */
    List<Long> getCarAlarmCarIdsByUser(Long objectId, Integer objectType, String searchValue, Boolean includeChild, TokenUser tokenUser);

    void handleMachineActive(Car car) throws ParseException;

    void handleMachineOnline(Car car);

    void handleMachineOffline(Car car);

    void updateOnline2Tree();

    List<Car> getActiveCarIdsLimitSize(Long carId, String activeTime, Integer size);

    List<Long> getActiveCarIdByImeiEnd(String imeiEnd);

    String improtExcel(MultipartFile file, TokenUser user) throws IOException;

    Object getImportExcelUrl();

    List<RemoteCarStatisticResDto> statisticByDepartment(List<Long> deptIdList);

    Boolean hasDevice(Long deptId);

    List<EnterpriseDeviceCountResDto> getEnterpriseDeviceCount(List<Long> entIdList);
    
    List<EnterpriseDeviceCountResDto> getEnterpriseDeviceAllCount();
    
    StatisticEnterpriseDeviceCount statisticEnterpriseDeviceCount(TokenUser tokenUser, Long entId);

    IPage<SearchDistributorDevicePageResDto> searchDistributorDevicePage(TokenUser tokenUser, SearchDistributorDevicePageReqDto reqDto);

    void exportDistributorDevice(TokenUser tokenUser, ExportDistributorDeviceReqDto reqDto, HttpServletResponse response);

    String getSearchCondition(SearchDistributorDevicePageReqDto reqDto, boolean isExperienceAccount);

    IPage<SearchServiceProviderDevicePageResDto> searchServiceProviderDevicePage(TokenUser tokenUser, SearchServiceProviderDevicePageReqDto reqDto);

    void exportServiceProviderDevice(TokenUser tokenUser, ExportServiceProviderDeviceReqDto reqDto, HttpServletResponse response);

    List<DepartmentDeviceCountResDto> getDepartmentDeviceCount(List<Long> deptIdList);

    StatisticDepartmentDeviceCount statisticDepartmentDeviceCount(TokenUser tokenUser, Long deptId);

    IPage<SearchGovernmentEnterpriseDevicePageResDto> searchGovernmentEnterpriseDevicePage(TokenUser tokenUser, SearchGovernmentEnterpriseDevicePageReqDto reqDto);

    void exportGovernmentEnterpriseDevice(TokenUser tokenUser, ExportGovernmentEnterpriseDeviceReqDto reqDto, HttpServletResponse response);

    SearchForChangeByImeiResDto searchForChangeByImei(TokenUser tokenUser, Set<String> imeiSet);

    List<String> getImeiMatchEntId(List<String> imeiList, Long entId);

    void changeEnterpriseBatch(Long entId, Long deptId, List<String> imeiList, String updateUtcTime);

    List<CarChangeInfoDto> getChangeInfoByImeiList(List<String> imeiList);

    List<CarDto> getByImeis(List<String> imeis, TokenUser user);

    BatchSetAlarmSwitchRespDto updateSwitchBatchByImei(CarAlarmSwitchVo switchVo, TokenUser user);

    SaleBatchDto changeEnterpriseBatch(TokenUser user, Set<String> imeiSet, Long entId, String utcNowTime);
    
    @Deprecated
    SearchForAllocationByImeiResDto searchForAllocationByImei(TokenUser tokenUser, Set<String> imeiSet);
    
    @Deprecated
    List<CarChangeInfoDto> changeDepartmentBatch(Set<String> imeiSet, Long deptId, String utcNowTime);

    String getValidImportInfoExcelUrl(TokenUser tokenUser);

    SearchForRefillByImeiResDto searchForRefillByImei(TokenUser tokenUser, SearchForRefillByImeiReqDto reqDto);

    SearchForUpgradeByImeiResDto searchForUpgradeByImei(TokenUser tokenUser, SearchForUpgradeByImeiReqDto reqDto);

    ImportInfoResDto validImportInfo(TokenUser tokenUser, Long batchId, Integer machineTypeId, Long entId, Long versionId, Integer lifetime, List<ValidImportInfoDto> reqDtoList);

    CarPreimportBatch createCarPreimportBatch(TokenUser tokenUser, Integer machineTypeId, Long entId, LocalDateTime now);

    Integer getCountByEntId(Long entId);

    List<EntCountResDto> getCountByEntIdList(List<Long> enterpriseList);

    /**
     * 通过imei or machineName查询
     *
     * @param condition 查询条件
     * @param entId 所属企业id
     * @param deptId 所属部门id
     * @return CarDto
     */
    CarDto getByConditionByEntId(String condition, Long entId);


    DeviceDetailResDto deviceDetail(TokenUser tokenUser, Long carId);

    Integer existsBound(Long userId, Long carId);

    List<CarDto> getCarList(TokenUser tokenUser, GetCarListReqDto reqDto);

    List<CarBriefInfoResDto> getDeviceByNameOrImei(TokenUser tokenUser, String queryStr, Integer pageSize, Integer pageIndex, Boolean onlyVideo);
    CarOverviewVo getCarOverview(TokenUser user);

    /**
     * 获取设备状态数量
     *
     * @param includeSubFlag 是否包含下级
     * @param user           区分组织类型的请求体
     * @return CarStatusCountVo
     */
    CarStatusCountVo getCarStatusCount(Boolean includeSubFlag, TokenUser user);

    /**
     * 查询所有车辆的信息
     * @return
     */
    List<UserCount> findCarCountAll();

    void deleteCarImportBatch(TokenUser tokenUser, Long batchId);

    RefillInfoResDto validRefillImei(TokenUser tokenUser, Long batchId, Integer lifeTime, List<String> imeiList);

    List<Car> searchByImei(TokenUser tokenUser, List<String> imeiList);

    CarPrerefillBatch createCarPrerefillBatch(TokenUser tokenUser, Long version, LocalDateTime now);

    void deleteCarRefillBatch(TokenUser tokenUser, Long batchId);

    UpgradeInfoResDto validUpgradeImei(TokenUser tokenUser, Long batchId, Long versionId, Integer lifetime, List<String> imeiList);

    void deleteCarUpgradeBatch(TokenUser tokenUser, Long batchId);

    CarPreupgradeBatch createCarPreupgradeBatch(TokenUser tokenUser, LocalDateTime now);

    void deleteCarImport(TokenUser tokenUser, DeleteCarImportReqDto reqDto);

    void deleteCarRefill(TokenUser tokenUser, DeleteCarRefillReqDto reqDto);

    void deleteCarUpgrade(TokenUser tokenUser, DeleteCarUpgradeReqDto reqDto);

    void deleteCarImportBatch(Long batchId);

    void deleteCarRefillBatch(Long batchId);

    void deleteCarUpgradeBatch(Long batchId);

    List<RemoteSaasCarBatchProcessDto> getByCarBatchId(Long carBatchId, Integer operateType);

    void updateDetail(TokenUser tokenUser, UpdateDetailReqDto reqDto);

    List<String> getDirectlyImeiList(TokenUser user);

    int getExpireCarCountForClient(TokenUser tokenUser, Boolean expired);

    List<CarBaseResDto> getExpireCarListForClient(OverviewReqDto params, TokenUser tokenUser);

    int getExpireCarCountForSaas(Long entId, Boolean expired, Boolean subFlag, String parentLink);

    int getExpireCarCountForSaasV2(String parentLink, Boolean expired);

    IPage<CarBaseResDto> getExpireCarListForSaas(Page<CarBaseResDto> page, OverviewReqDto params);

    List<CarBriefInfoResDto> getDeviceByDept(Long deptId);

    List<CarBriefInfoResDto> getDeviceByEnt(Long entId);

    void updateCardInfoByImei(CarDto car);

    DeviceOverviewVo getDeviceOverview(TokenUser user, Long targetEntId);

//    List<String> getImeiByObjectIdAndGroupId(Long objectId, Integer objectType, Long carGroupId, Integer deviceType);

    Map<Long, List<String>> getImeiByObjectIdAndGroupIds(Long objectId, Integer objectType, List<Long> carGroupIds, Integer deviceType);

    Integer getAllCount(TokenUser user);

    Integer getAllCountV2(TokenUser user);

    List<Long> getActiveCarIdsByEnId(Long entId, Boolean active);

    /**
     * 通过用户id获取激活且未过期设备ids
     * @param deptId
     * @param isActice
     * @param isExpire 如果是null则两种状态的都获取
     * @return
     */
    List<NotExpireActiveCarVO> getActiveAndNotExpiredCarIdsByDeptId(Long entId, Boolean isActice, Boolean isExpire, String searchContent);

    FleetCarSta queryOfflineCarByImei(String imei);

    void updateFleetDetails(FleetCarRequestDto fleetCarRequestDto);

    RemoteCarPageDto getCarsByObjectTypeLimit(List<Long> objectIds, Integer objectType, Boolean isActive, Integer offset, Integer pageSize, List<Integer> machineTypes);

    RemoteCarPageDto getCarsBySubFlagLimit(Long entId, Boolean isActive, Integer offset, Integer pageSize, List<Integer> machineTypes, Integer subFlag, String parentLink);

    RemoteCarPageDto queryByObjectTypeAndNameAndImei(List<Long> objectIds, Integer objectType, String searchContent, Integer pageSize, Integer pageIndex);

    RemoteCarPageDto queryBySubFlagAndNameAndImei(Long entId, String searchContent, Integer pageSize, Integer pageIndex, Integer subFlag, String parentLink);

//    RemoteCarPageDto queryByObjectTypeAndNameAndImeiBatch(RemoteQueryByObjectTypeBatchReqDto reqDto);

//    @Deprecated
//    List<TreeCar> queryByNameInUserTypeAndDeptId(TokenUser user, Boolean recursion, String name, Long deptId);

    List<FleetDownloadExpiredCarInfoListDto> selectDownloadFleetExpireCarList(String parentLink);

    IPage<FleetExpiredCarInfoListDto> getFleetExpiredCarInfoListDto(Page<FleetExpiredCarInfoListDto> page, String parentLink);

    Integer getActiveCountByEntId(Long entId);

    List<CarDto> getActiveByEntId(Long entId, Integer pageIndex, Integer pageSize);

    List<CarDto> getRecentExpireByEntIdAndExcludeNoRenewal(Long entId, Integer pageIndex, Integer pageSize);

    List<CarBaseActive> getAllActive();

    void sendDelayFallbackVersionMsgBefore(LocalDateTime endDateTime);

    void fallbackVersion(RemoteFallbackVersionReqDto remoteFallbackVersionReqDto);

    Long getDayMileage(CarDto car, Integer timeZoneSecond);

    Boolean deleteByCarBatchId(Long carBatchId, Integer operateType);

    /**
     * 公通过设备名/imei以及组织ID查询设备
     * @param condition
     * @param entId
     * @return
     */
    List<CarDto> queryByMachineNameOrImeiAndObjectType(String condition, Integer objectType, List<Long> objectIds);

    /**
     * 公通过设备名/imei以及组织ID查询设备
     * @param condition
     * @param entId
     * @return
     */
    List<CarDto> queryBySubFlagAndMachineNameOrImei(String condition, Long objId, Integer subFlag, String parentLink);

    /**
     * 通过设备id查询电压统计信息
     * @param carIds 设备id列表
     * @return
     */
    List<VolSta> queryVolStaByCarIds(List<Long> carIds);

    List<CarDto> queryActiveCarsByEntIds(List<Long> entIds);

    List<CarDto> getByImeisForShip(List<String> imeis);

    CarDto getByImeiServiceTimeOrigin(String imei);

    List<CarDto> getByImeisServiceTimeOrigin(List<String> imeis);
    
    Integer getActiveCountDeviceByMachineType(List<Integer> machineTypeIdList);
    
    List<RemoteCarImeiDto> getActivateDeviceByMachineType(Map<String, Object> page);

    CarDto getCarAndStatus(Long carId, Integer mapType, boolean safeStatus);

    void updateServiceStateBatch(List<Long> carIdList);

    List<Long> getExpireAfterCarId(Long lastCarId, Integer batchSize);

    void updateServiceTimeBatch(List<RemotePlatformUpdateReqDto> platformUpdateReqDtoList);

    String getCustomExpireTimeByCarId(Long carId);

    List<CarDto> listCustomExpireTimeByCarIds(List<Long> carIds);

    List<String> getClientDeviceLimit(Integer count);

    void delByImeiList(List<String> imeiList);

    List<com.swd.ljdw.api.pojo.location.third.CarDto> listByCondition(List<Long> versionIdList, Long entId, Integer subFlag, Long groupId, Boolean active, List<Integer> machineTypes, String parentLink, String searchContent, Integer offset, Integer pageSize);

    Long listByConditionCount(List<Long> versionIdList, Long entId, Integer subFlag, Long groupId, Boolean active, List<Integer> machineTypes, String parentLink, String searchContent, Integer offset, Integer pageSize);


    CarStatusDto getCarStatusByImei(String imei, Integer mapOri);

    CarDto checkEntVersionCar(Long functionId, Long entId, Integer subFlag, Long groupId);

    List<RemoteS711LMileageVo> getS711LCarMileages(RemoteS711LMileageDto mileageDto);

    List<RemoteS722LCarInfoVO> getS722LCarInfo(RemoteS722LCarDTO remoteS722LCarDTO);

    IPage<com.swd.ljdw.api.pojo.device.api.CarAllStatus> getComplexListApi(com.swd.ljdw.api.pojo.device.api.CarListReq req, TokenUser user);

    void updateWithCustomExpireTime(CarDto carDB, TokenUser user, String oldCustomExpireTime);

    void updateVersionId(List<Long> newCarIds, Long oldVersionId, Integer packVersion);

    void clearClientDevice();
    
    List<CarJoin> getAllCarJoin();
    
    MachineDataViewVo getMachineDataViewVo(TokenUser tokenUser, Long entId, Integer expiredType);

    List<SaleArchive> getDeviceSaleArchiveList(String nowDate, String futureDate, String beginOfMonth, String endOfDate);
    
    List<Long> queryAllCarIdsByEntIdAndActive(Long targetEntId, boolean isActive);
    
    Boolean addImageAndBoundDevice(Long carId, String imageId, Integer deviceImageType);

    Integer getActiveImeisCount();

    List<String> getActiveImeisByPage(Map<String, Object> page);

    void fixCarsData(Map<String, Object> complexList);

    List<SearchDistributorDevicePageDto> fixCarsDataV2(boolean isExperienceAccount, List<SearchDistributorDevicePageDto> records, SearchDistributorDevicePageReqDto reqDto);


    boolean getCarOnlineStatus(String imei);

    List<CarDto> getCarsMatchentIdAndImes(List<String> uniqueImeis, Long entId);

    Integer getEnterpriseSpecificExpiredCount(Long entId, Boolean subFlag, Integer expiredType);

    Integer getEnterpriseSpecificExpiringCount(Long entId, Boolean subFlag, Integer expiredType);
    List<CarDto> queryCarByEntIdAndNameAndImeiAndGroupId(Long userId, String nameOrImei, Long groupId, List<Integer> machineTypes,Long offSize);

    List<RemoteCarUserDTO> listCarUserBatchByImei (List<String> imeiList);


    void refreshCarVersionCache(List<String> imeis,TokenUser user);

    void insertBatch(List<Car> carList);

    List<CarDto> getCarListByEntIds (List<Long> entIds);

    RemoteVideoCountStatResDto getVideoCountStatDto(RemoteVideoCountStatReqDto reqDto);

    List<RemoteCarResDto> getAllVideoCars(RemoteCarsByUserReqDto reqDto);

    Integer getCarIdsByMachineTypesCount(List<Integer> machineTypes);

    List<RemoteCarResDto> getCarIdsByMachineTypes(List<Integer> machineTypes, Integer offset, Integer pageSize);

    List<RemoteCarResDto> getAllVideoProCars(RemoteCarsByUserReqDto reqDto);

    Integer getEnterpriseSpecificExpiredCountWithTime(Long entId, Boolean subFlag, Integer expiredType, String startTime, String endTime);

    Integer getEnterpriseSpecificExpiringCountWithTime(Long entId, Boolean subFlag, Integer expiredType, String startTime, String endTime);

    /**
     * 根据企业ID列表和要剔除的设备ID查询设备总数
     */
    int countByEntIdsAndExcludeCarIds(List<Long> entIds, List<Long> existCarIds, String searchValue);

    /**
     * 根据企业ID列表和要剔除的设备ID分页查询设备
     */
    List<CarDto> pageListByEntIdsAndExcludeCarIds(List<Long> entIds, List<Long> existCarIds, String searchValue, int offset, Integer pageSize);


    List<CountDeviceByParentLinkListResDto> countDeviceByParentLinkListApi(CountDeviceByParentLinkListReqDto countDeviceByParentLinkListReqDto);

    RemoteExportResDto getByUserIdForExport(Boolean recursion, Long userId);

    List<CarDto> getCarsByUserIdMachineTypeId(List<Long> allChildId, Integer machineTypeId);

    void updateBatch(List<CarDto> batch);

    Map<String, Long> getCarIdsMapByImeis(List<String> imeiList);

    List<CarDto> getCarsByImeiWithEntId (List<String> imeiList, Long targetUserId);

    List<CarDto> getRecentExpireByEntIdIncludeSubAndExcludeNoRenewal(Long entId, String parentLink, Integer pageIndex, Integer pageSize);

    List<CarDto> getRunningAndNotActivatedDevices();

    List<CarDto> getActiveCars(Long carId, Integer offset);
}