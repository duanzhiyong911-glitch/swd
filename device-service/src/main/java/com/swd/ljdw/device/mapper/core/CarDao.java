package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.device.DepartmentDeviceCountResDto;
import com.swd.ljdw.api.pojo.device.EnterpriseDeviceCountResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarFenceBoundGroupResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarImeiDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarStatisticResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarUserDTO;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListReqDto;
import com.swd.ljdw.api.pojo.device.api.CountDeviceByParentLinkListResDto;
import com.swd.ljdw.api.pojo.user.enterprise.EntCountResDto;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.device.entity.dto.CarBaseResDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarGroupSimpleDto;
import com.swd.ljdw.device.entity.dto.CarGroupStatDto;
import com.swd.ljdw.device.entity.dto.CarPastDto;
import com.swd.ljdw.device.entity.dto.CarUserBase;
import com.swd.ljdw.device.entity.dto.DeptVersionResDto;
import com.swd.ljdw.device.entity.dto.SummaryDeviceCountDto;
import com.swd.ljdw.device.entity.dto.SummaryUserLossCountDto;
import com.swd.ljdw.device.entity.dto.SummaryUserWaitRenewalDto;
import com.swd.ljdw.device.entity.dto.mid.DeptStockCountDto;
import com.swd.ljdw.device.entity.dto.mid.EntStockCountDto;
import com.swd.ljdw.device.entity.dto.mid.SearchDistributorDevicePageDto;
import com.swd.ljdw.device.entity.dto.mid.SearchGovernmentEnterpriseDevicePageDto;
import com.swd.ljdw.device.entity.dto.mid.SearchServiceProviderDevicePageDto;
import com.swd.ljdw.device.entity.dto.mid.UserCount;
import com.swd.ljdw.device.entity.dto.req.FleetCarRequestDto;
import com.swd.ljdw.device.entity.dto.req.OverviewReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchDistributorDevicePageReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchGovernmentEnterpriseDevicePageReqDto;
import com.swd.ljdw.device.entity.fleet.FleetCarSta;
import com.swd.ljdw.device.entity.fleet.FleetDownloadExpiredCarInfoListDto;
import com.swd.ljdw.device.entity.fleet.FleetExpiredCarInfoListDto;
import com.swd.ljdw.device.entity.fleet.NotExpireActiveCarVO;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.pojo.CarAllMessage;
import com.swd.ljdw.device.entity.pojo.CarAllStatus;
import com.swd.ljdw.device.entity.pojo.CarBase;
import com.swd.ljdw.device.entity.pojo.CarBaseActive;
import com.swd.ljdw.device.entity.pojo.CarChangeInfoDto;
import com.swd.ljdw.device.entity.pojo.CarCount;
import com.swd.ljdw.device.entity.pojo.CarGroupCount;
import com.swd.ljdw.device.entity.pojo.CarPast;
import com.swd.ljdw.device.entity.pojo.CarSta;
import com.swd.ljdw.device.entity.pojo.SaleArchive;
import com.swd.ljdw.device.entity.pojo.appToClient.car.ServiceStatusUpdateDTO;
import com.swd.ljdw.device.entity.pojo.business.MachineTypeSta;
import com.swd.ljdw.device.entity.pojo.carTask.CarTaskDto;
import com.swd.ljdw.device.entity.pojo.dto.pathPlan.CarBusinessPathPlanOriginDto;
import com.swd.ljdw.device.entity.pojo.message.CarUserDTO;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorCar;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarFind;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarStatus;
import com.swd.ljdw.device.entity.pojo.vo.StaticStatisticsNewVo;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author admin
 */
@Mapper
public interface CarDao extends BaseMapper<Car> {

    /**
     * 添加
     *
     * @param car 设备实体
     * @return 插入成功数量
     */
    int insert(Car car);

    int insertBatch(@Param("list")List<Car> list);


    List<Map<String, Object>> testMabtis(@Param("sql") String sql);

    /**
     * 根据车牌号查找
     *
     * @param params
     * @return
     */
    CarDto getByCarNO(Map<String, Object> params);

    /**
     * 获取所有激活未过期的设备
     */
    List<String> getActiveAndUnExpiredCars(@Param("nowTime") String nowTime);

    /**
     * 根据imei号查找
     * @param imei imei
     * @return Car
     */
    CarDto getByImei(@Param("imei") String imei);

    /**
     * 根据simNO查找
     * */
    CarDto getBySimNO(@Param("simNO") String simNO);

    CarDto getByImeiServiceTime(Map<String, Object> params);

    /**
     * 根据imei批量查询
     *
     * @param params
     * @return
     */
    List<CarDto> getByImeis(Map<String, Object> params);

    List<com.swd.ljdw.api.pojo.location.third.CarDto> listByCondition(@Param("versionIdList") List<Long> versionIdList,
                                                                      @Param("entId")  Long entId,
                                                                      @Param("subFlag") Integer subFlag,
                                                                      @Param("groupId") Long groupId,
                                                                      @Param("active") Boolean active,
                                                                      @Param("machineTypes") List<Integer> machineTypes,
                                                                      @Param("utcTime") String utcTime,
                                                                      @Param("parentLink") String parentLink,
                                                                      @Param("searchContent") String searchContent,
                                                                      @Param("offset") Integer offset,
                                                                      @Param("pageSize") Integer pageSize);

    Long listByConditionCount(@Param("versionIdList") List<Long> versionIdList,
                                                                      @Param("entId")  Long entId,
                                                                      @Param("subFlag") Integer subFlag,
                                                                      @Param("groupId") Long groupId,
                                                                      @Param("active") Boolean active,
                                                                      @Param("machineTypes") List<Integer> machineTypes,
                                                                      @Param("utcTime") String utcTime,
                                                                      @Param("parentLink") String parentLink,
                                                                      @Param("searchContent") String searchContent,
                                                                      @Param("offset") Integer offset,
                                                                      @Param("pageSize") Integer pageSize);

    /**
     * 根据车辆id查找
     *
     * @param carId
     * @return
     */
    Car getByCarId(@Param("carId") Long carId);

    /**
     * 根据车辆id查找
     *
     * @param carId
     * @return
     */
    String getCustomExpireTimeByCarId(@Param("carId") Long carId);

    Integer findByImei(@Param("carId") Long carId);

    CarDto getByCarIdServiceTime(@Param("carId") Long carId);

    /**
     * 根据车辆Id批量查询
     *
     * @param params
     * @return
     */
    List<CarDto> getByCarIds(Map<String, Object> params);

    List<CarBusinessPathPlanOriginDto> getCarBusinessPathPlanByCarIds(Map<String, Object> params);

    /**
     * 根据用户Id批量查询-不含未激活
     * @param userIds
     * @return
     */
    List<Long> getCarIdsByUserIds(@Param("userIds") String userIds);

    /**
     * 根据用户id查询
     *
     * @param userId
     * @return
     */
    List<Car> getByUserId(@Param("entId") Long entId);

    List<Car> getCarsByImeiWithEntId (@Param("imeiList") List<String> imeiList, @Param("entId") Long entId);


    /**
     * 根据用户id查询 设备carId
     * @param userId
     * @return
     */
    List<Long> findCarIdByUserId(@Param("userId") Long userId);

    /**
     * 根据车辆id查用户id
     * @param carId
     * @return
     */
    Long getUserIdByCarId(@Param("carId") Long carId);

    /**
     * 根据用户id和群组id查询树车辆
     *
     * @return
     */
    List<String> getImeiByEntIdAndGroupId(@Param("entId") Long entId, @Param("carGroupId") Long carGroupId);

    /**
     * 根据用户id和群组id查询树车辆
     *
     * @return
     */
    List<TreeCar> getTreeByUserIdAndGroupIdLimit(Map<String, Object> params);

    /**
     * 根据用户id和群组id查询树车辆
     *
     * @return
     */
    List<TreeCar> getTreeVideoCarByObjectTypeAndGroupId(Map<String, Object> params);


    /**
     * 根据用户id和群组id查询树车辆
     *
     * @return
     */
    List<TreeCarFind> getTreeByUserIdAndGroupIdPage(Map<String, Object> params);

    /**
     * 根据用户id和群组id查询树车辆
     *
     * @return
     */
    List<TreeCarFind> getTreeByObjectTypeAndGroupIdPage(Map<String, Object> params);

    /**
     * 根据用户id和群组id查询树车辆
     *
     * @return
     */
    List<TreeCarFind> getTreeBySubFlagAndGroupIdPage(Map<String, Object> params);

    /**
     * 根据用户id和群组id查询树车辆（不包含未用车辆）
     *
     * @param params
     * @return
     */
    List<CarAllMessage> getTreeByUserIdAndGroupIdNews(Map<String, Object> params);

    /**
     * 根据分组id分组统计
     *
     * @param params
     * @return
     */
    List<CarGroupCount> getCarGroupCount(Map<String, Object> params);

    /**
     * 根据车辆id查询树车辆
     *
     * @param carId
     * @return
     */
    TreeCar getTreeByCarId(@Param("carId") Long carId);

    /**
     * 根据车辆id查询树车辆
     *
     * @param carId
     * @return
     */
    TreeCarFind getTreeByCarIdTreeCarFind(@Param("carId") Long carId);

    /**
     * 根据名称搜索
     *
     * @param params
     * @return
     */
    List<TreeCar> queryByName(Map<String, Object> params);

    /**
     * 在指定用户中根据名称搜索
     *
     * @param params
     * @return
     */
    List<TreeCar> queryByNameInUserIds(Map<String, Object> params);

    /**
     * 根据imei或者设备名称查询
     *
     * @param params
     * @return
     */
    List<TreeCar> queryByNameAndImei(Map<String, Object> params);

    /**
     * 根据imei或者设备名称查询
     *
     * @param params
     * @return
     */
    List<TreeCar> queryBySubAndNameAndImei(Map<String, Object> params);

    /**
     * 更新
     *
     * @param carDto
     */
    void update(CarDto carDto);

    void updateWithServiceTime(CarDto car);

    void updatePlatformTime(CarDto carDto);

    /**
     * 更新密码
     *
     * @param params
     */
    void updatePsw(Map<String, Object> params);

    /**
     * 批量重置密码
     * @param params 参数列表
     */
    void resetPsws(Map<String, Object> params);

    /**
     * 删除
     *
     * @param carId
     */
    void del(@Param("carId") Long carId);

    /**
     * 批量删除
     */
    void delByCarIds(@Param("carIds") List<Long> carIds);

    /**
     * 根据用户id查询总数
     *
     * @param params
     * @return
     */
    Integer queryByUserIdPageCount(Map<String, Object> params);

    /**
     * 根据用户id和组id查询总数
     *
     * @return
     */
    Integer queryByUserIdAndGroupIdPageCount(Map<String, Object> params);

    /**
     * 根据部门id和组id查询总数
     *
     * @return
     */
    Integer queryByEntIdAndGroupIdPageCount(Map<String, Object> params);

    /**
     * 根据用户id查询总数包含下级
     *
     * @param params
     * @return
     */
    Integer queryBySubUserIdSPageCount(Map<String, Object> params);

    /**
     * 根据用户id分页查询
     *
     * @param params
     * @return
     */
    List<Car> queryByUserIdPage(Map<String, Object> params);

    /**
     * 根据用户id和组id查询车辆
     *
     * @param params
     * @return
     */
    List<CarDto> queryByUserIdAndGroupIdPage(Map<String, Object> params);

    List<CarDto> queryByEntIdAndGroupIdPage(Map<String, Object> params);

    @Deprecated
    List<Long> queryAllCarIdsByEntIdAndGroupId(Map<String, Object> params);

    List<CarDto> queryAllCarsByEntIdPage(@Param("parentLink") String parentLink, @Param("offset")int offset, @Param("pageSize")int pageSize);

    /**
     * 根据用户id分页查询
     *
     * @param params
     * @return
     */
    List<CarDto> queryBySubUsersIdPage(Map<String, Object> params);

    /**
     * 根据用户id分页查询
     *
     * @param parmas
     * @return
     */
    List<CarAllStatus> queryStateByUserIdPage(Map<String, Object> parmas);

    /**
     * 设置分组id
     *
     * @param params
     */
    void setCarGroupId(Map<String, Object> params);

    void setCarGroupIdBatch(Map<String, Object> params);


    /**
     * 重置分组id
     *
     * @param carGroupId
     */
    void resetCarGroupId(@Param("carGroupId") Long carGroupId);

    /**
     * 设置分组id为空
     *
     * @param carId
     */
    void resetCarGroupIdNull(@Param("carId")Long carId);

    /**
     * 根据设备名称或者IMEI号查询
     *
     * @param params
     * @return
     */
    List<CarDto> queryByMachineNameOrImei(Map<String, Object> params);

    /**
     * 根据设备名称或者IMEI号 组织ID查询
     *
     * @param params
     * @return
     */
    List<CarDto> queryByMachineNameOrImeiAndObjectType(Map<String, Object> params);

    /**
     * 根据设备名称或者IMEI号 组织ID查询
     *
     * @param params
     * @return
     */
    List<CarDto> queryBySubFlagAndMachineNameOrImei(Map<String, Object> params);

    List<CarDto> queryByUserIdAndNameAndImei(Map<String, Object> params);

    /**
     * 根据设备名称或者IMEI号 SIM CarNO 查询
     *
     * @param params
     * @return
     */
    List<CarDto> queryByMNameOrImeiOrSimOrCarNO(Map<String, Object> params);

    /**
     * 根据设备名称模糊查询指定组织列表下面的设备
     *
     * @param machineName 设备名称
     * @param entIdList   组织列表id
     * @param deptIdList  所属部门id列表
     * @return List<CarDto>
     */
    List<Car> queryByMachineName(Map<String, Object> params);

    /**
     * 通过imei号模糊查询指定组织列表下的设备
     *
     * @param imei       imei
     * @param entIdList  组织id列表
     * @param deptIdList 所属部门id列表
     * @return List<CarDto>
     */
    List<Car> queryByImei(Map<String, Object> params);

    /****************************查询所有分页数据****************************/

    /**
     * 根据用户Id批量查询车辆总数
     *
     * @param params
     * @return
     */
    Integer queryAllCarsByUserIdsPageCount(Map<String, Object> params);

    /**
     * 根据用户id查询车辆
     *
     * @param params
     * @return
     */
    List<Car> queryAllCarsByUserIdsPage(Map<String, Object> params);

    /****************************查询激活分页数据****************************/
    /**
     * 根据用户id批量查询未激活总数
     *
     * @param params
     * @return
     */
    Integer queryNotUseByUserIdsPageCount(Map<String, Object> params);

    /**
     * 根据用户id批量查询未激活分页数据
     *
     * @param params
     * @return
     */
    List<CarDto> queryNotUseByUserIdsPage(Map<String, Object> params);

    Integer queryExpireCount(Map<String, Object> params);

    /**
     * 按条件查询  平台 或者 用户过期
     */
    Integer findExpireCount(Map<String, Object> params);

    /****************************查询过期分页数据****************************/
    /**
     * 根据条件查询过期总数
     *
     * @param params
     * @return
     */
    Integer queryExpireCarPageCount(Map<String, Object> params);

    /**
     * 根据条件查询过期总数-
     *
     * @param params
     * @return
     */
    Integer queryExpireCarPageCountWihtLink(Map<String, Object> params);

    /**
     * 根据组织id查询过期情况
     * @param entId 组织id
     * @param expired 是否过期
     * @return 设备数量
     */
    Integer getExpireCarCountByEntId(@Param("entId") Long entId, @Param("expired") Boolean expired);

    /**
     * 根据组织id查询过期情况
     * @param deptId 组织id
     * @param expired 是否过期
     * @return 设备数量
     */
    @Deprecated
    Integer getExpireCarCountByDeptId(@Param("deptId") Long deptId, @Param("expired") Boolean expired);

    /**
     * 根据条件查询过期分页数据
     *
     * @param params
     * @return
     */
    List<CarSta> queryExpireCarPage(Map<String, Object> params);

    /**
     * 货期即将/已到期设备数量
     *
     * @author: saiuna
     * @Date: 2020/11/20  10:55
     */
    Integer getExpireCarListCount(Map<String, Object> params);

    /**
     * 获取本月新增设备数量（含子用户）
     * @param params
     * @return
     */
    Integer getIncreaseMachine(Map<String, Object> params);

    /**
     * 货期即将/已到期设备
     *
     * @author: saiuna
     * @Date: 2020/11/20  10:55
     */
    List<CarBaseResDto> getExpireCarList(Map<String, Object> params);

    List<CarBaseResDto> getExpireCarListSub(Map<String, Object> params);

    /****************************查询离线分页数据****************************/
    /**
     * 根据条件查询离线总数
     *
     * @param params
     * @return
     */
    Integer queryOfflineCarPageCount(Map<String, Object> params);

    /****************************查询离线分页数据****************************/
    /**
     * 根据条件查询离线总数
     *
     * @param params
     * @return
     */
    Integer queryOfflineCarPageCountV2(Map<String, Object> params);


    /**
     * 根据条件查询离线分页数据
     *
     * @param params
     * @return
     */
    List<CarSta> queryOfflineCarPage(Map<String, Object> params);

    /**
     * 根据条件查询单个离线数据
     */
    CarSta queryOfflineCarSingle(Map<String, Object> params);

    /**
     * 查询在线总数
     * @Deprecated 因pc端和app端各自调用的设备统计接口不一致，且数据统计逻辑混乱，改用#queryOnlineCarCountV3(java.util.Map)替换
     */
    @Deprecated
    Integer queryOnlineCarCount(Map<String, Object> params);

    /**
     * 查询在线总数
     */
    Integer queryOnlineCarCountV3(Map<String, Object> params);

    /**
     * 分页查询在线设备
     * @Deprecated 因pc端和app端各自调用的设备统计接口不一致，且数据统计逻辑混乱，改用#queryOnlineCarPageV3(java.util.Map)替换
     */
    @Deprecated
    List<CarDto> queryOnlineCarPage(Map<String, Object> params);

    /**
     * 分页查询在线设备
     */
    List<CarDto> queryOnlineCarPageV3(Map<String, Object> params);

    /**
     * 查询离线总数：包括未激活
     * @Deprecated 因pc端和app端各自调用的设备统计接口不一致，且数据统计逻辑混乱，改用#queryOfflineAndUnActiveCarCountV3(java.util.Map)替换
     */
    @Deprecated
    Integer queryOfflineAndUnActiveCarCount(Map<String, Object> params);

    /**
     * 查询离线总数：包括未激活
     */
    Integer queryOfflineAndUnActiveCarCountV3(Map<String, Object> params);

    /**
     * 分页查询离线设备+未激活设备
     * @Deprecated 因pc端和app端各自调用的设备统计接口不一致，且数据统计逻辑混乱，改用#queryOfflineAndUnActiveCarPageV3(java.util.Map)替换
     */
    @Deprecated
    List<CarDto> queryOfflineAndUnActiveCarPage(Map<String, Object> params);

    /**
     * 分页查询离线设备+未激活设备
     */
    List<CarDto> queryOfflineAndUnActiveCarPageV3(Map<String, Object> params);

    /**
     * 查询离线总数：不包括未激活
     * @Deprecated 因pc端和app端各自调用的设备统计接口不一致，且数据统计逻辑混乱，改用#queryOfflineCarCountV3(java.util.Map)替换
     */
    @Deprecated
    Integer queryOfflineCarCountV2(Map<String, Object> params);

    /**
     * 查询离线总数：不包括未激活，但包括未定位
     */
    Integer queryOfflineCarCountV3(Map<String, Object> params);

    /**
     * 分页查询离线设备
     * @Deprecated 因pc端和app端各自调用的设备统计接口不一致，且数据统计逻辑混乱，改用#queryOfflineCarPageV3(java.util.Map)替换
     */
    @Deprecated
    List<CarDto> queryOfflineCarPageV2(Map<String, Object> params);

    /**
     * 分页查询离线设备
     */
    List<CarDto> queryOfflineCarPageV3(Map<String, Object> params);

    /**
     * 查询未激活总数
     */
    Integer queryUnActiveCarCount(Map<String, Object> params);


    List<CarDto> queryUnActiveCarPage(Map<String, Object> params);



    /****************************查询静止分页数据****************************/
    /**
     * 根据条件查询离线总数
     *
     * @param params
     * @return
     */
    Integer queryStopCarPageCount(Map<String, Object> params);

    /**
     * 根据条件查询离线分页数据
     *
     * @param params
     * @return
     */
    List<CarSta> queryStopCarPage(Map<String, Object> params);

    /**
     * 根据imei后几位搜索车辆
     *
     * @param params
     * @return
     */
    CarDto queryTop1ByImei(Map<String, Object> params);

    /**
     * 销售车辆
     *
     * @param car
     */
    void updateSale(CarDto car);

    /**
     * 批量更新服务日期
     *
     * @param params
     */
    void updateCustomExpireTimeBatch(Map<String, Object> params);

    void updateServiceStateBatch(@Param("carIdListStr") String carIdListStr);

    /**
     * 批量转移
     *
     * @param params
     */
    void updateTransferBatch(Map<String, Object> params);

    /**
     * 获取用户
     * @author: saiuna
     * @Date: 2020/11/13  17:34
     */
    List<CarPast> getListWithoutParam();

    /**
     * 获取用户
     * @author: saiuna
     * @Date: 2020/11/13  17:34
     */
    List<CarPastDto> getList(@Param("array") List<Long> carId);

    /**
     * 根据imei号批量查询
     *
     * @param params
     * @return
     */
    List<CarDto> queryByImeiBatch(Map<String, Object> params);

    /**
     * 根据imei号批量查询
     * @param params
     * @return
     */
    List<CarDto> selectByImeiBatch(Map<String, Object> params);

    Integer getImeiCount(Map<String, Object> params);

    Integer getImeiCountIncludeChild(Map<String, Object> params);

    /**
     * 根据用id批量查询
     *
     * @return
     */
    List<CarDto> getByObjectIds(@Param("objectIdList") List<Long> objectIdList, @Param("objectType") Integer objectType);

    /**
     * 根据用id批量查询
     *
     * @return
     */
    List<CarDto> getBySubFlag(@Param("entId") Long entId, @Param("subFlag") Integer subFlag, @Param("parentLink") String parentLink);

    /**
     * 根据用id批量查询
     *
     * @return
     */
    Long countCarVersionStatic(@Param("versionId")Long versionId, @Param("expired") Integer expired, @Param("entId") Long entId, @Param("parentLink") String parentLink, @Param("subFlag") Integer subFlag, @Param("days") Integer days);


    List<CarDto> getByObjectIdsAndGroupId(@Param("objectIdList") List<Long> objectIdList, @Param("objectType") Integer objectType, @Param("carGroupId") Long carGroupId, @Param("deviceType") Integer deviceType, @Param("active") Boolean active);

    List<CarDto> getBySubFlagAndGroupId(@Param("objId") Long objId, @Param("objType") Integer objType, @Param("carGroupId") Long carGroupId, @Param("active") Boolean active, @Param("subFlag") Integer subFlag, @Param("parentLink") String parentLink);

    List<CarDto> getByObjectIdsAndGroupIds(@Param("objectIdList") List<Long> objectIdList, @Param("objectType") Integer objectType, @Param("carGroupIds") List<Long> carGroupIds, @Param("deviceType") Integer deviceType, @Param("active") Boolean active);

//    List<CarDto> listActiveByObjIdsGroupIdMachineTypesStandard(@Param("objectIdList") List<Long> objectIdList, @Param("objectType") Integer objectType, @Param("carGroupId") Long carGroupId, @Param("deviceType") Integer deviceType, @Param("active") Boolean active, @Param("machineTypes") List<Integer> machineTypes,@Param("packVersion")  Integer packVersion, @Param("offeset")  Integer offeset);

//    List<CarDto> getByObjectIdsAndGroupIdPage(@Param("objectIdList") List<Long> objectIdList, @Param("objectType") Integer objectType, @Param("carGroupId") Long carGroupId, @Param("deviceType") Integer deviceType, @Param("rowIndex") Integer rowIndex, @Param("rowCount") Integer rowCount);

    List<TreeCar> getByObjectIdsAndGroupIdLimit(@Param("objectIdList")List<Long> objectIdList,@Param("objectType")Integer objectType,@Param("carGroupId") Long carGroupId,@Param("size")Integer size);

    /**
     * 根据分组id查询车辆
     */
    List<CarGroupSimpleDto> getCarByGroupId(@Param("entId") Long entId, @Param("carGroupId") Long carGroupId);

    /**
     * 根据分组id查询车辆
     */
    List<CarGroupSimpleDto> getCarByObjectTypeAndGroupId(@Param("objectId") Long objectId, @Param("objectType") Integer objectType, @Param("carGroupId") Long carGroupId);

    /**
     * 查询上个月设备导入量
     * @param params 请求参数
     * @return 设备量
     */
    Integer getLastMonthImportCount(Map<String, Object> params);

    List<CarGroupStatDto> statisticCountByUserId(@Param("userId") Long userId);

    List<TreeCarStatus> queryTopNotActive(Map<String, Object> params);

    List<TreeCarStatus> queryTopOnlineOffline(Map<String, Object> params);

    /**
     * 批量更新设备类型
     *
     * @param params
     */
    void updateCarMachineTypeBatch(Map<String, Object> params);

    /**
     * 批量更新设备类型
     *
     * @param params
     */
    void updateTcarTypeBatch(Map<String, Object> params);
    /**
     * 获取所有未用的车辆
     *
     * @param params
     * @return
     */
    List<TreeCar> getAllNotActiveCar(Map<String, Object> params);

    List<Long> getByImeiBatch(@Param("array") String[] imeis);

    /**
     * 批量获取carId 和 激活时间
     *
     * @author: saiuna
     * @Date: 2020/12/24  15:18
     */
    List<CarDto> getActiveTimeByImeiBatch(@Param("array") String[] imeis, @Param("parentLink") String parentLink);

    /**
     * 根据carId 批量获取用户车辆信息
     *
     * @author: saiuna
     * @Date: 2020/10/10  9:58
     */
    List<CarUserDTO> getCarUserBatchByCarId(@Param("array") Long[] carIds);

    List<CarUserDTO> getCarUserBatchByImei(@Param("imeis")List<String> imeis);

    Integer getCarsByUserCount(Map<String, Object> params);

    List<CarDto> getCarsByUser(Map<String, Object> params);

    List<CarDto> getCarsByEnt(@Param("entId") Long entId, @Param("active") Boolean active);

    List<String> getImeisByUser(Map<String, Object> params);

    List<CarDto> queryCarWithPage(Map<String, Object> map);

    @Deprecated
    Long queryCarBaseTotal(Map<String, Object> map);

    @Deprecated
    List<CarBaseResDto> queryCarBasePage(Map<String, Object> map);

    CarDto getNewCarbyUser(@Param("userId") Long userId);

    CarDto getNewCarbyObjectId(@Param("objectId") Long objectId,@Param("objectType") Integer objectType);

    List<Long> getActiveCarIdsByUser(@Param("userId") Long userId);

    /**
     * 获取已激活的数量
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param objectIdList 对象列表
     * @param objectType 对象类型
     * @return 数量
     */
    Integer getActiveCarCount(@Param("startTime") String startTime,
                              @Param("endTime") String endTime,
                              @Param("parentLink") String parentLink,
                              @Param("entId") Long entId,
                              @Param("subFlag") Boolean subFlag);

    List<CarDto> getActiveImeiAndCarIdByUser(@Param("userId") Long userId);

    List<String> getActiveImeisByUser(@Param("userId")Long userId);
    Integer getActiveCountByUserId(@Param("userId")Long userId);

    @Deprecated
    Integer getActiveCountByDeptId(@Param("deptId")Long deptId);
    List<CarDto> getActiveCarMsg(Map<String, Object> map);

    @Deprecated
    List<CarDto> getActiveByDeptId(Map<String, Object> map);

    /**
     * 设备类型统计
     */
    @Deprecated
    List<MachineTypeSta> getMachineTypeSta(Map<String, Object> map);

    /**
     * 基础数据--续费
     *
     * @author saiuna
     * @Date: 2021/2/23  18:43
     */
    List<CarDto> getBasebyCarIds(Map<String, Object> params);

    /**
     * 根据用户 获取（含下级的）已激活的设备车辆
     * @author saiuna
     * @Date: 2021/3/9  13:45
     */
    List<TreeCar> getCarsWithSub(@Param("userIds") String userIds);

    /**
     * 根据用户 获取（含下级的）已激活的设备车辆
     * @author ljy
     * @Date: 2022/10/25  13:45
     */
    List<TreeCar> getVideoCarsWithSub(@Param("userIds") String userIds,@Param("name") String name);

    /**
     * 根据用户 获取（含下级的）已激活的设备车辆总数
     */
    Long countCarsWithSub(@Param("userIds") String userIds);

    /**
     * 根据用户 分页获取（含下级的）已激活的设备车辆
     * @author saiuna
     * @Date: 2021/3/9  13:45
     */
    List<TreeCar> getCarsWithSubPage(Map<String, Object> params);


    /**
     * carGroupId 为null时转化为0
     * @author saiuna
     * @Date: 2021/4/8  10:31
     */
    List<CarAllStatus> getComplexList(Map<String, Object> map);

    Integer getComplexListCount(Map<String, Object> map);

    /***
     * 获取指定型号的imeis
     * @param map
     * @return
     */
    List<String> getImeisByMachineType(Map<String, Object> map);

    /***
     * 获取指定型号的imeis
     * @param map
     * @return
     */
    List<CarDto> listCarDtoByMachineType(Map<String, Object> map);

    /***
     * 获取指定型号的imeis
     * @param map
     * @return
     */
    List<CarDto> listSubFlagAndCarDtoByMachineType(Map<String, Object> map);

//    List<CarDto> getMachineNameAndImei(Map<String,Object> params);

    List<TreeCar> getCarsByBaseCndition(Map<String, Object> params);

    CarDto getBasebyCarId(@Param("carId") Long carId);

    CarDto getBasebyImei(@Param("imei") String imei);

    List<TreeCar> getTopCarByMap(Map<String, Object> map);

    List<TreeCar> getTopVideoCarByMap(Map<String, Object> map);

    @Deprecated
    List<CarBaseResDto> getUserNameByCarIds(Map<String, Object> map);

    /**获取用户名称及设备Imie， machineName， carId*/
    @Deprecated
    List<CarBaseResDto> getCarUserByCarIds(Map<String, Object> map);

    List<CarBaseResDto> getCarDtoByCarIds(@Param("carIds") List<Long> carIds);

    void updateCustomExpireTimeAndServiceTime(CarDto carDto);

    @Deprecated
    List<CarBaseResDto> getUserNameByImeis(Map<String, Object> map);

    /**
     * 通过carId查询imei
     * @param carId 设备id
     * @return imei
     */
    String getImeiByCarId(@Param("carId") Long carId);

    Long getCarIdByImei(@Param("imei") String imei);

    List<String> getImeisByCarIds(@Param("carIds") List<Long> carIds);

    List<String> checkImeisByImeis(@Param("imeis") List<String> imeis);

    List<Long> getCarIdsByImeis(@Param("imeis") List<String> imeis);

    List<Long> checkCarIdsByCarIds(@Param("carIds") List<Long> carIds);

    Integer getCountByMap(Map<String, Object> params);

    List<CarTaskDto> getAllTaskCarInfo(Map<String, Object> params);

    List<CarTaskDto> getTaskCarByPage(Map<String, Object> params);

    /**获取指定类型的设备数量*/
    Integer getMachineTypeCount(Map<String, Object> map);

    @Deprecated
    List<CarBaseResDto> queryAllCarBase(Map<String, Object> params);

    List<TreeCar> queryByNameInUserId(Map<String, Object> params);

    List<TreeCar> queryBySubFlagAndNameInUserId(Map<String, Object> params);

    List<CarDto> findByCarNo(@Param("entIds") String entIds);

    /**
     * 根据imei查找设备类型
     * @param imei
     * @return
     */
    Integer selectDeviceType(@Param("imei") String imei);
    List<Long> getCarIdsByObjectTypeAndKeyword(Map<String, Object> params);
    List<Long> getCarIdsByUserIdAndKeywordIncludeParent(Map<String, Object> params);

    /**
     * 设备状态统计（首页）
     * @param map 参数
     * @return Integer
     */
    @Deprecated
    Integer getCarListStaCount(Map<String, Object> map);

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
    Long getServiceUserIdByCarId(@Param("carId") Long carId);

    MonitorCar getMonitorCarByCarId(@Param("carId") Long carId);

    List<MonitorCar> getMonitorCarsByCarIds(@Param("carIds") String carIds, @Param("carGroupId") Long carGroupId);
    /**
     * 查询车辆信息
     *
     * @param deptIdList         部门列表
     * @param limitSize          条目
     * @param deviceType
     * @param supportFuzzySearch
     *
     * @return List<MonitorCar>
     */
    List<MonitorCar> getMonitorCarsByUserIdWithSub(@Param("entIdList") List<Long> entIdList, @Param("limitSize") Integer limitSize,
                                                   @Param("deviceType") Integer deviceType, @Param("name") String name, @Param("supportFuzzySearch") boolean supportFuzzySearch);
    /**
     * 查询车辆信息
     *
     * @param deptId     部门id
     * @param carGroupId 分组id
     * @param activeFlag 是否激活
     * @param limitSize  条目
     * @param deviceType 设备类型
     * @param supportFuzzySearch
     *
     * @return List<MonitorCar>
     */
    List<MonitorCar> getMonitorCarsByEntId(@Param("entId") Long entId,
                                           @Param("carGroupId") Long carGroupId,
                                           @Param("activeFlag") Integer activeFlag,
                                           @Param("limitSize") Integer limitSize,
                                           @Param("deviceType") Integer deviceType,
                                           @Param("name") String name,
                                           @Param("supportFuzzySearch") boolean supportFuzzySearch);

    List<MonitorCar> getMonitorCarsByObjectType(@Param("objectId") Long objectId, @Param("objectType") Integer objectType, @Param("carGroupId") Long carGroupId, @Param("activeFlag") Integer activeFlag, @Param("limitSize") Integer limitSize,@Param("deviceType") Integer deviceType);

    List<CarDto> getCarListByUserId(@Param("userId") Long userId);

    List<CarBase> getAllExpire();

    /**
     * 单个更新车辆状态
     * @param params
     */
    void updateServiceStateSingle(Map<String,Object> params);

    Long getMaxCarId();

    List<Long> getActiveCarIdsByRand(Map<String,Object> params);

    List<CarCount> carAll(Map<String, Object> params);

    /**
     * 根据imei列表获取已激活的设备信息
     * @param imeiList imei列表
     * @return List<CarDto>
     */
    List<CarDto> getByImeiListActive(@Param("imeiList") List<String> imeiList);

    @Deprecated
    CarUserBase getBaseByCarId(@Param("carId") Long carId);

    /**
     * 获取最大的carId
     * @return
     */
    Long queryMaxCarId();

    /**
     * 根据用户分组获取用户(编号，名称)及数量
     * @Date: 2021/2/20  11:35
     * @param map
     */
    List<RemoteCarFenceBoundGroupResDto> queryGroupBound(Map<String, Object> map);

    /**
     * 获取围栏下用户所绑定的车辆
     * @param map
     * @return List<RemoteCarResDto>
     */
    @Deprecated
    List<RemoteCarResDto> getCarsByMap(Map<String, Object> map);

    List<RemoteCarResDto> getCarsByObjectTypeAndId(Map<String, Object> map);

    /**
     * 根据用户id和设备id统计总数
     * @param map
     * @return Integer
     */
    Integer getCarsByEntIdCount(Map<String, Object> map);

    /**
     * 根据用户id和设备id统计分页查询
     * @param map
     * @return List<RemoteCarResDto>
     */
    List<RemoteCarResDto> getCarsByEntIdPage(Map<String, Object> map);

    void updateActiveTime(Map<String,Object> params);

    List<Car> getActiveCarIdsLimitSize(@Param("carId") Long carId, @Param("activeTime") String activeTime, @Param("size") Integer size);

    List<Long> getActiveCarIdByImeiEnd(@Param("imeiEnd") String imeiEnd);

    @Deprecated
    List<RemoteCarStatisticResDto> statisticByDepartment(@Param("deptIdList") List<Long> deptIdList);

    Boolean hasDevice(@Param("deptId") Long deptId);

    Integer countEnterpriseVideo(@Param("entId") Long entId, @Param("parentLink") String parentLink);

    Integer countEnterpriseOnlineVideo(@Param("entId") Long entId, @Param("parentLink") String parentLink);

    List<EnterpriseDeviceCountResDto> getEnterpriseDeviceCount(@Param("entIdList") List<Long> entIdList);

    List<EnterpriseDeviceCountResDto> getCustomExpireDeviceCounts(@Param("entIdList") List<Long> entIdList, @Param("utcNowTime") String utcNowTime);

    List<EnterpriseDeviceCountResDto> getServiceExpireDeviceCounts(@Param("entIdList") List<Long> entIdList, @Param("utcNowTime") String utcNowTime);

    List<EnterpriseDeviceCountResDto> getAllExpireDeviceCounts(@Param("entIdList") List<Long> entIdList, @Param("utcNowTime") String utcNowTime);

    List<EnterpriseDeviceCountResDto> getEnterpriseDeviceAllCount();

    List<EntStockCountDto> getEnterpriseStockCount(@Param("parentLink") String parentLink);

    Integer getEnterpriseNotUsedCount(@Param("parentLink") String parentLink);

    Integer getEnterpriseExpiredCount(@Param("parentLink") String parentLink);

    Integer getEnterpriseOnlineCount(@Param("parentLink") String parentLink);

    Integer getEnterpriseOfflineCount(@Param("parentLink") String parentLink);

    Integer getOnlineCountByEntId(@Param("entId") Long entId);

    IPage<SearchDistributorDevicePageDto> searchDistributorDevicePage(@Param("page") Page<SearchDistributorDevicePageDto> page, @Param("req") SearchDistributorDevicePageReqDto reqDto);

    @Deprecated
    IPage<SearchDistributorDevicePageDto> searchDistributorDevicePageV2(@Param("page") Page<SearchDistributorDevicePageDto> page, @Param("condition") String condition);

    List<SearchDistributorDevicePageDto> searchDistributorDevicePageV3(@Param("condition") String condition, @Param("offset") long offset, @Param("pageSize") long pageSize);
    Integer searchDistributorDevicePageCountV3(@Param("condition") String condition);

    IPage<SearchServiceProviderDevicePageDto> searchServiceProviderDevicePage(@Param("page") Page<SearchServiceProviderDevicePageDto> page, @Param("list") List<Long> entIdList, @Param("queryType") Integer queryType, @Param("queryStr") List<String> queryStrList, @Param("carId")Long carId);

    List<DepartmentDeviceCountResDto> getDepartmentDeviceCount(List<Long> deptIdList);

    IPage<SearchGovernmentEnterpriseDevicePageDto> searchGovernmentEnterpriseDevicePage(@Param("page") Page<SearchGovernmentEnterpriseDevicePageDto> page, @Param("list") List<Long> entIdList, @Param("req") SearchGovernmentEnterpriseDevicePageReqDto reqDto);

    List<Car> searchForChangeByImei(@Param("entId") Long entId, @Param("imeiList") List<String> imeiList);

    List<String> getImeiMatchEntId(@Param("imeiList") List<String> imeiList, @Param("entId") Long entId);

    void changeEnterpriseBatch(@Param("entId") Long entId, @Param("deptId") Long deptId, @Param("imeiList") List<String> imeiList, @Param("updateTime") String updateTime);
    
    @Deprecated
    List<CarChangeInfoDto> getChangeInfoByImeiList(List<String> imeiList);
    
    @Deprecated
    List<DeptStockCountDto> getDepartmentStockCount(List<Long> deptIdList);
    
    @Deprecated
    Integer getDepartmentNotUsedCount(Long deptId);
    
    @Deprecated
    Integer getDepartmentExpiredCount(Long deptId);
    
    @Deprecated
    Integer getDepartmentOnlineCount(Long deptId);
    
    @Deprecated
    Integer getDepartmentOfflineCount(Long deptId);

    @Deprecated
    List<CarDto> getByImeiAndDeptId(@Param("imeiList") List<String> imeis, @Param("deptIdList") List<Long> deptIdList);

    List<CarDto> getByImeiAndEntId(@Param("imeiList") List<String> imeis, @Param("entId") Long entId);
    
    @Deprecated
    List<Car> searchForAllocationByImei(@Param("deptIdList") List<Long> deptIdList, @Param("imeiList") List<String> imeiList);
    
    @Deprecated
    List<String> getImeiMatchDeptId(@Param("imeiList") List<String> imeiList, @Param("deptId") Long deptId);

    void changeDepartmentBatch(@Param("deptId") Long deptId, @Param("imeiList") List<String> imeiList, @Param("updateTime") String updateTime);

    List<String> getExistsImei(List<String> validFormatImeiList);

    List<Car> searchForUpgradeByImei(@Param("entIdList") List<Long> entIdList, @Param("imeiList") List<String> imeiList);

    Integer getCountByEntId(@Param("entId") Long entId);

    List<EntCountResDto> getCountByEntIdList(@Param("list")List<Long> enterpriseList);

    CarDto getSingleCarForList(Long carId);

    List<CarDto> getCarListForClient(Long userId);

    @Deprecated
    List<CarDto> getCarListForDept(Long deptId);

    List<CarDto> getCarListForEnt(Long entId);

    List<Car> getDeviceByNameOrImeiForSaas(@Param("entId") Long entId, @Param("queryStr") String queryStr, @Param("rowCount") Integer rowCount, @Param("rowIndex") Integer rowIndex, @Param("onlyVideo") Boolean onlyVideo, @Param("supportFuzzySearch") boolean supportFuzzySearch);
    
    List<Car> getDeviceByImeiForSaas(@Param("entId") Long entId, @Param("imeiList") List<String> imeiList, @Param("rowCount") Integer rowCount, @Param("rowIndex") Integer rowIndex, @Param("onlyVideo") Boolean onlyVideo);

    List<Car> getDeviceByNameOrImeiForClient(@Param("userId") Long userId, @Param("queryStr") String queryStr, @Param("rowCount") Integer rowCount, @Param("rowIndex") Integer rowIndex, @Param("onlyVideo")  Boolean onlyVideo);
    Car getByConditionByEntId(@Param("condition") String condition, @Param("entId") Long entId);
    
    List<Car> getCarStatusByParam(Map<String, Object> param);

    List<UserCount> findCarCountAll();

    List<Car> searchByImeiForSaas(@Param("parentLink") String parentLink, @Param("imeiStr") List<String> imeiStr);

    List<Car> searchCarsByImeiForSaas(@Param("parentLink") String parentLink, @Param("imeiStr") List<String> imeiStr);

    List<Car> searchByImeiForClient(@Param("userId") Long userId, @Param("imeiList") List<String> imeiList);

    void updateDetail(Car car);

    List<String> getDirectlyImeiListForSaas(@Param("entId") Long entId);

    List<String> getDirectlyImeiListForClient(Long userId);

    int getExpireCarCountForClient(@Param("userId") Long userId, @Param("expired") Boolean expired);

    List<CarBaseResDto> getExpireCarListForClient(@Param("params") OverviewReqDto params, @Param("userId") Long userId);

    int getExpireCarCountForSaas(@Param("entId") Long entId, @Param("expired") Boolean expired, @Param("subFlag") Boolean subFlag, @Param("expiredDays") Integer expiredDays, @Param("parentLink") String parentLink);

    int getExpireCarCountForSaasV2(@Param("parentLink") String parentLink, @Param("expired") Boolean expired);

    IPage<CarBaseResDto> getExpireCarListForSaas(Page<CarBaseResDto> page, @Param("params") OverviewReqDto params);

    List<DeptVersionResDto> getDeptVersionList(@Param("deptIdList") List<Long> deptIdList);

    @Deprecated
    List<Car> getDeviceByDept(@Param("deptId") Long deptId);

    List<Car> getDeviceByEnt(@Param("entId") Long entId);

    void updateCardInfoByImei(CarDto car);

    int countAll(@Param("entId") Long entId, @Param("parentLink") String parentLink);

    int underCount(@Param("entId") Long entId);

    int notActiveCount(@Param("entId") Long entId);

    int countAllV2ByParentLink(@Param("parentLink") String parentLink, @Param("deviceType") Integer deviceType);

    int countAllNotActiveByParentLink(@Param("parentLink") String parentLink, @Param("deviceType") Integer deviceType);
    int countAllOnlineByParentLink(@Param("parentLink") String parentLink, @Param("deviceType") Integer deviceType);

    Integer getAllCountForClient(@Param("userId") Long userId);

    List<Long> getActiveCarIdsByEnId(Map<String, Object> params);

    List<NotExpireActiveCarVO> getActiveAndNotExpiredCarIdsByEntId(Map<String, Object> params);

    FleetCarSta queryOfflineCarByImei(Map<String, Object> params);

    void updateFleetDetails(@Param("param") FleetCarRequestDto fleetCarRequestDto, @Param("updateTime") String updateTime);

    Integer countCarsByObjectTypeLimit(@Param("objectIds")List<Long> objectIds,
                                       @Param("objectType") Integer objectType,
                                       @Param("isActive") Boolean isActive,
                                       @Param("machineTypes") List<Integer> machineTypes);

    List<CarDto> getCarsByObjectTypeLimit(@Param("objectIds")List<Long> objectIds,
                                          @Param("objectType") Integer objectType,
                                          @Param("isActive") Boolean isActive,
                                          @Param("offset") Integer offset,
                                          @Param("pageSize") Integer pageSize,
                                          @Param("machineTypes")List<Integer> machineTypes);

    Integer countCarsBySubFlagLimit(@Param("entId")Long entId,
                                    @Param("isActive") Boolean isActive,
                                    @Param("machineTypes") List<Integer> machineTypes,
                                    @Param("subFlag")Integer subFlag,
                                    @Param("parentLink")String parentLink);

    List<CarDto> getCarsBySubFlagLimit(@Param("entId")Long entId,
                                       @Param("isActive") Boolean isActive,
                                       @Param("offset") Integer offset,
                                       @Param("pageSize") Integer pageSize,
                                       @Param("machineTypes")List<Integer> machineTypes,
                                       @Param("subFlag")Integer subFlag,
                                       @Param("parentLink")String parentLink);

    Integer countByObjectTypeAndNameAndImei(@Param("objectIds")List<Long> objectIds,
                                            @Param("objectType") Integer objectType,
                                            @Param("likeSQL") String likeSQL);

    Integer countBySubFlagAndNameAndImei(@Param("entId")Long entId,
                                            @Param("likeSQL") String likeSQL,
                                            @Param("subFlag")Integer subFlag,
                                            @Param("parentLink")String parentLink);

    List<CarDto> queryBySubFlagAndNameAndImei(@Param("entId")Long entId,
                                                 @Param("likeSQL") String likeSQL,
                                                 @Param("pageSize") Integer pageSize,
                                                 @Param("offset") Integer offset,
                                              @Param("subFlag")Integer subFlag,
                                              @Param("parentLink")String parentLink);

//    Integer countByObjectTypeAndNameAndImeiBatch(@Param("objectIds")List<Long> objectIds,
//                                            @Param("objectType") Integer objectType,
//                                            @Param("likeSQL") String likeSQL);

    List<CarDto> queryByObjectTypeAndNameAndImei(@Param("objectIds")List<Long> objectIds,
                                                 @Param("objectType") Integer objectType,
                                                 @Param("likeSQL") String likeSQL,
                                                 @Param("pageSize") Integer pageSize,
                                                 @Param("offset") Integer offset);

//    List<CarDto> queryByObjectTypeAndNameAndImeiBatch(@Param("objectIds")List<Long> objectIds,
//                                                 @Param("objectType") Integer objectType,
//                                                 @Param("likeSQL") String likeSQL,
//                                                 @Param("pageSize") Integer pageSize,
//                                                 @Param("offset") Integer offset);

    IPage<FleetExpiredCarInfoListDto> getFleetExpiredCarInfoListDto(@Param("page") Page<FleetExpiredCarInfoListDto> page, @Param("parentLink") String parentLink);

    List<FleetDownloadExpiredCarInfoListDto> selectDownloadFleetExpireCarList(@Param("parentLink") String parentLink);

    Integer getActiveCountByEntId(@Param("entId")Long entId);

    List<CarDto> getActiveByEntId(Map<String, Object> params);

    List<CarDto> getRecentExpireByEntId(Map<String, Object> params);

    List<CarDto> getRecentExpireByEntIdIncludeSub(Map<String, Object> params);

    List<CarBaseActive> getAllActive();

    CarDto getByImeiForActive(@Param("imei") String imei);

    List<Car> getByServiceTime(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    List<Car> getByCarIdAndServiceTime(@Param("carIdList") List<Long> carIdList, @Param("serviceTime") LocalDateTime serviceTime);

    List<CarDto> queryActiveCarsByEntIds(@Param("entIds") List<Long> entIds);

    List<CarDto> getByImeisForShip(@Param("imeis") List<String> imeis);

    CarDto getByImeiServiceTimeOrigin(@Param("imei") String imei);

    List<CarDto> getByImeisServiceTimeOrigin(@Param("imeis") List<String> imeis);

    int selectCountByMachineTypeId(Integer machineTypeId);
    
    Integer getActiveCountDeviceByMachineType(@Param("machineTypeIds")List<Integer> machineTypeIds);
    
    List<RemoteCarImeiDto> getActivateDeviceByMachineType(Map<String, Object> page);

    List<Long> getExpireAfterCarId(@Param("lastCarId") Long lastCarId, @Param("batchSize") Integer batchSize);

    void updateServiceTimeAndVersion(CarDto carDto);

    void updateServiceTimeAndVersionV2(CarDto carDto);


    List<CarDto> listCustomExpireTimeByCarIds(@Param("carIds") List<Long> carIds);
    
    Integer getAllCountForSwd();
    
    int getIncreaseMachineForSwd(@Param("firstDay") String firstDay);

    List<String> getClientDeviceLimit(@Param("count") Integer count);

    void delByImeiList(@Param("imeiList") List<String> imeiList);

    CarDto checkEntVersionCar(@Param("params") Map<String, Object> params);

    IPage<com.swd.ljdw.api.pojo.device.api.CarAllStatus> getComplexListApi(@Param("page") Page<com.swd.ljdw.api.pojo.device.api.CarAllStatus> page, @Param("map") Map<String, Object> map);

    void updateWithCustomExpireTime(CarDto car);

    Integer getIncreaseMachineByEntIdBefore(@Param("entId") Long entId, @Param("firstDay") String firstDay);

    Integer getStockCountByEntId(@Param("entId") Long entId);

    Integer getAllCountByEntId(@Param("entId") Long entId);

    void updateVersionId(@Param("carIds") List<Long> carIds,@Param("versionId") Long versionId,@Param("packVersion") Integer packVersion);
    
    List<CarJoin> getAllCarJoin();

    List<SaleArchive> getDeviceSaleArchiveList(@Param("nowDate") String nowDate, @Param("futureDate") String futureDate, @Param("beginOfMonth") String beginOfMonth, @Param("endOfDate") String endOfDate);

    List<String> getClientDevice();

    void delByImeiStr(@Param("imeiStr") String imeiStr);
    
    List<Long> queryAllCarIdsByEntIdAndActive(@Param("targetEntId") Long targetEntId, @Param("isActive") boolean isActive);
    
    Integer getActiveImeisCount();
    
    List<String> getActiveImeisByPage(@Param("page") Map<String, Object> page);

    List<CarDto> getCarsMatchentIdAndImes(@Param("imeis") List<String> imeis, @Param("entId") Long entId);

    List<CarDto> queryCarByEntIdAndNameAndImeiAndGroupId(@Param("params") Map<String, Object> params);

    List<RemoteCarUserDTO> listCarUserBatchByImei (@Param("imeiList") List<String> imeiList);

    Integer getEnterpriseSpecificExpiredCount(@Param("entId") Long entId, @Param("subFlag") Boolean subFlag, @Param("expiredType") Integer expiredType);

    Integer getEnterpriseSpecificExpiringCount(@Param("entId") Long entId, @Param("subFlag") Boolean subFlag, @Param("expiredType") Integer expiredType, @Param("expiredDays") Integer expiredDays);

	Integer summaryNewImportDevice (@Param("monthStartTime") String monthStartTime,@Param("monthEndTime") String monthEndTime);

    List<Long> summaryNewImportCarIds (@Param("monthStartTime") String monthStartTime,@Param("monthEndTime") String monthEndTime);

    Integer summaryActiveDevice (@Param("monthStartTime") String monthStartTime,@Param("monthEndTime") String monthEndTime);

    Integer summaryLossCountDevice (@Param ("currentMonthBeginTime") String currentMonthBeginTime, @Param ("currentMonthEndTime") String currentMonthEndTime, @Param ("lastMonthBeginTime") String lastMonthBeginTime, @Param ("lastMonthEndTime") String lastMonthEndTime);

    List<SummaryUserLossCountDto> summaryLossCountDeviceByEntIds (@Param("entIds") List<Long> entIds, @Param ("currentMonthBeginTime") String currentMonthBeginTime, @Param ("currentMonthEndTime") String currentMonthEndTime, @Param ("lastMonthBeginTime") String lastMonthBeginTime, @Param ("lastMonthEndTime") String lastMonthEndTime);

    Integer summaryWaitRenewalCount (@Param ("currentMonthBeginTime") String currentMonthBeginTime, @Param ("currentMonthEndTime") String currentMonthEndTime);

    List<String> listWaitRenewalDevice (@Param("currentMonthBeginTime") String currentMonthBeginTime, @Param("currentMonthEndTime") String currentMonthEndTime);

    List<SummaryUserWaitRenewalDto> summaryUserWaitRenewalCount (@Param("entIds") List<Long> entIds,@Param ("currentMonthBeginTime") String currentMonthBeginTime, @Param ("currentMonthEndTime") String currentMonthEndTime);

    /**
     * 获取客户当月待续费设备详情列表
     * @param batchEntIds 客户id列表
     * @param currentMonthBeginTime 当月开始时间
     * @param currentMonthEndTime 当月结束时间
     * @return 客户当月待续费设备详情列表
     */
    List<SummaryUserWaitRenewalDto> listWaitRenewalDeviceByEntIds (@Param("entIds") List<Long> batchEntIds, @Param("currentMonthBeginTime") String currentMonthBeginTime, @Param("currentMonthEndTime") String currentMonthEndTime);

    Integer getEnterpriseSpecificExpiredCountWithTime(@Param("entId") Long entId, @Param("subFlag") Boolean subFlag, @Param("expiredType") Integer expiredType, @Param("startTime") String startTime, @Param("endTime") String endTime);

    Integer getEnterpriseSpecificExpiringCountWithTime(@Param("entId") Long entId, @Param("subFlag") Boolean subFlag, @Param("expiredType") Integer expiredType, @Param("expiredDays") Integer expiredDays, @Param("startTime") String startTime, @Param("endTime") String endTime);


    List<Car> queryPage(@Param("rowIndex")Integer rowIndex,@Param("rowCount") Integer rowCount);
    List<CarDto> getCarListByEntIds (@Param("entIds") List<Long> entIds);
    List<RemoteCarResDto> getAllVideoCars(@Param("entId") Long entId, @Param("parentLink") String parentLink, @Param("packVersion") Integer packVersion);

    Integer getCarIdsByMachineTypesCount(@Param("machineTypeIds") List<Integer> machineType);

    List<RemoteCarResDto> getCarIdsByMachineTypes(@Param("machineTypeIds") List<Integer> machineType, @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    List<CountDeviceByParentLinkListResDto> countDeviceByParentLinkListApi(CountDeviceByParentLinkListReqDto countDeviceByParentLinkListReqDto);

    List<CarDto> getCarsByUserIdMachineTypeId(@Param ("allChildId")List<Long> allChildId, @Param ("machineTypeId")Integer machineTypeId);

    int countByEntIdsAndExcludeCarIds(@Param("entIds") List<Long> entIds, @Param("existCarIds") List<Long> existCarIds,
                                      @Param("searchValue") String searchValue);

    List<CarDto> pageListByEntIdsAndExcludeCarIds(@Param("entIds") List<Long> entIds, @Param("existCarIds") List<Long> existCarIds,
                                                  @Param("searchValue") String searchValue, @Param("offset") int offset,
                                                  @Param("pageSize") Integer pageSize);

    /**
     * 根据企业层级关系查询所有 carId（支持传参）
     */
    @MapKey("carId")
    List<Map<String, Object>> getCarIdsByEnterpriseLink(@Param("parentLink") String parentLink);

    void updateBatch(List<CarDto> carList);

    List<Map<String, Object>> selectCarIdMapByImeis(@Param("imeiList") List<String> imeiList);

    List<Long> summaryLossCarIds (@Param ("currentMonthBeginTime") String currentMonthBeginTime, @Param ("currentMonthEndTime") String currentMonthEndTime, @Param ("lastMonthBeginTime") String lastMonthBeginTime, @Param ("lastMonthEndTime") String lastMonthEndTime);

    List<String> getCarIccIdsByLastOnlineTime (@Param("currentMonthBeginTime") String currentMonthBeginTime,@Param("currentMonthEndTime")  String currentMonthEndTime, @Param("twoMonthsAgoEndTime") String twoMonthsAgoEndTime,@Param("entId") Long entId);

    Integer countDeviceOnlineByTimeRange (@Param("carIds") List<Long> carIds, @Param("beginTime") String beginTime,@Param("endTime")  String endTime);

    List<String> getImeisByEntId(@Param("entId") Long entId);

    List<CarSta> queryOfflineCarAll(Map<String, Object> params);

    /**
     * 统计企业下的设备总数（包含子企业）
     * @param entIds 企业id列表
     * @return 设备总数
     */
    Integer summaryTotalDevice (@Param("entIds") List<Long> entIds);
    /**
     * 统计企业下的设备总数 分组统计到每个企业对应的设备总数
     * @param entIds 企业id列表
     * @return 设备总数
     */
    List<SummaryDeviceCountDto> summaryOwnedDevice (@Param("entIds") List<Long> entIds);

    /**
     * 统计企业下的设备总数 分组统计到每个企业对应的设备总数
     * @param entIds 企业id列表
     * @return 设备总数
     */
    List<SummaryDeviceCountDto> summaryMonthActiveCount (@Param ("entIds") List<Long> entIds, @Param ("monthStartTime") String monthStartTime, @Param ("monthEndTime") String monthEndTime);

    /**
     *
     * @param params
     */
    IPage<StaticStatisticsNewVo> queryStaticCarPage(Page<StaticStatisticsNewVo> page,@Param("params") HashMap<String, Object> params);

    /**
     * 统计企业下的设备总数 分组统计到每个企业对应的下个月到期设备总数
     *
     * @param entIds             企业id列表
     * @param nextMonthBeginTime 下个月开始时间
     * @param nextMonthEndTime   下个月结束时间
     * @return 企业下的设备总数 分组统计到每个企业对应的下个月到期设备总数
     */
    List<SummaryDeviceCountDto> summaryNextMonthExpireCount (@Param("entIds") List<Long> entIds, @Param("nextMonthBeginTime") String nextMonthBeginTime, @Param("nextMonthEndTime") String nextMonthEndTime);

    /**
     * 获取客户当月月末待续费设备总量（当月最后一天的待续费设备数量）
     * @param entIds 客户id列表
     * @param beginTime 当月开始时间
     * @param endTime 当月结束时间
     * @return 客户当月月末待续费设备总量
     */
    List<SummaryUserWaitRenewalDto> getUserEndOfMonthWaitRenewal (@Param("entIds") List<Long> entIds, @Param("beginTime") String beginTime, @Param("endTime") String endTime);

    List<CarDto> getRunningAndNotActivatedDevices();


    List<CarDto> getActiveCars(@Param("carId") Long carId,@Param("offset") Integer offset);
}
