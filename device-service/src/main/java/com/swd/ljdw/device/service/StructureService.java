package com.swd.ljdw.device.service;

import com.swd.ljdw.api.pojo.device.RemotGetCarsByObjectTypeReq;
import com.swd.ljdw.api.pojo.device.RemoteGetCarGroupReqDto;
import com.swd.ljdw.api.pojo.device.RemoteMonitorCarsVo;
import com.swd.ljdw.api.pojo.device.RemoteUser;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.pojo.StaticStatisticsDto;
import com.swd.ljdw.device.entity.pojo.StaticStatisticsVo;
import com.swd.ljdw.device.entity.pojo.monitor.*;
import com.swd.ljdw.device.entity.pojo.structure.CarGroupStructBo;
import com.swd.ljdw.device.entity.pojo.structure.VideoCarGroupStructBo;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarGroup;
import com.swd.ljdw.device.entity.pojo.tree.TreeUser;
import com.swd.ljdw.device.entity.pojo.vo.StaticStatisticsNewVo;
import com.swd.ljdw.device.entity.pojo.vo.UserVo;

import javax.servlet.http.HttpServletResponse;
import java.text.ParseException;
import java.util.List;

/**
 * 结构service
 *
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface StructureService {

    /**
     * 获取下级机构
     * @param userId
     * @param targetUserId
     */
    List<TreeUser> getChildStruc(Long userId, Long targetUserId, Integer dataType, Boolean self);

    /**
     * 获取下级过期用户结构
     * @param userId
     * @param targetUserId
     */
    List<TreeUser> getPastDueChildStruc(Long userId,Long targetUserId,Integer expireMaxDay,Integer dataType,Boolean self);

    /**
     * 获取车辆分组结构
     * @param userId
     * @param targetUserId
     * @return
     */
    TreeCarGroup getCarGroup(Integer userType, Long userId, Long targetUserId);

    /**
     * 查询用户车辆树结构数据
     * @param userId
     * @param targetUserId
     * @return
     */
    List<UserDto> getParentUserTree(Long userId, Long targetUserId);

    /**
     * 获取分组、车辆和状态数据
     *
     * @param userType 用户类型
     * @param userId 用户id
     * @param reqDto 请求
     * @return List<CarGroup>
     */
    List<CarGroupDto> getCarGroupAndStatus(Integer userType, Long userId, RemoteGetCarGroupReqDto reqDto, String lang);

    /**
     * 获取分组、车辆和状态数据
     *
     * @param userType 用户类型
     * @param userId 用户id
     * @param reqDto 请求
     * @return List<CarGroup>
     */
    List<CarGroupDto> getCarGroupAndStatusV2(Integer userType, Long userId, RemoteGetCarGroupReqDto reqDto, String lang);

    /**
     * 获取分组、车辆和状态数据
     *
     * @param reqDto 请求
     * @return List<CarGroup>
     */
    List<CarGroupDto> doGetCarGroupAndStatusV2(RemoteGetCarGroupReqDto reqDto);

    /**
     * 根据分组id查询
     * @param targerUserId
     * @param carGroupId
     * @param mapType
     * @return
     */
    List<TreeCar> getTreeCarByGroupId(Integer userType, Long targerUserId, Long carGroupId, Integer mapType);

    /**
     * 获取分组、车辆和状态数据  （新）
     * @param userType
     * @param userId
     * @param targetUserId
     * @param groupId
     * @param mapType
     * @param orderType
     * @param statusFlag
     * @return
     */
    List<CarGroupDto> getCarGroupAndStatusNews(Integer userType,Long userId,Long targetUserId,Long groupId,Integer mapType,Boolean statusFlag,Integer status,Integer pageNO,Integer rowCount);


    /**
     * 获取车辆分组及状态 （多分组）
     * @see CarGroupStructBo
     * @author saiuna
     * @Date: 2021/3/8  11:27
     */
    List<CarGroupDto> queryCarGroupAndStatus(CarGroupStructBo carGroupStruct, TokenUser tokenUser);

    List<CarGroupDto> queryCarsStatusByObjectId(CarGroupStructBo carGroupStruct, TokenUser tokenUser);

    /**
     * 获取车辆分组及状态 （多分组）
     * 获取视频设备接口用
     *
     * @param req
     * @param tokenUser
     * @return
     */
    List<CarGroupDto> queryVideoCarGroupAndStatus(VideoCarGroupStructBo req, TokenUser tokenUser);

    /**
     * 获取单车用户的车辆状态信息
     * @param carId 车辆id
     * @param mapType 地图类型
     * @return CarGroup
     */
    List<CarGroupDto> getCarGroupsByAccountCar(Long carId, Integer mapType);

    /**
     * 首页-状态统计
     * @param user           用户
     * @param includeSubFlag 是否包含下级
     * @param targetUserId   目标用户id
     * @return userVo
     */
    UserVo getCarStatusCount(RemoteUser user, Boolean includeSubFlag, Long targetUserId);

    JsonResult<List<StaticStatisticsVo>> getStaticCarTimeList(StaticStatisticsDto statisticsDto, String lang) throws ParseException;

    JsonResult<List<StaticStatisticsNewVo>> getStaticCarTimeListV2(StaticStatisticsDto statisticsDto, String lang,Boolean isExport);


    /**
     * 定位监控-查询车辆分组和分组数量
     * @param monitorCarGroupDto 定位监控-车辆分组入参
     * @param user 当前登录用户信息
     * @return List<MonitorCarGroupVo>
     */
    List<MonitorCarGroupVo> getMonitorCarGroupsV2(MonitorCarGroupDto monitorCarGroupDto, TokenUser user);

    /**
     * 根据设备分组id查询分组下的设备信息
     * @param monitorCarsDto 车辆信息入参
     * @param user 当前登录用户信息
     * @return List<MonitorGroupVo>
     */
    List<MonitorGroupVo> getMonitorCars(MonitorCarsDto monitorCarsDto, TokenUser user);

    RemoteMonitorCarsVo getMonitorCar(Long carId, TokenUser tokenUser, Integer isQueryDeviceImage);

    List<MonitorGroupVo> getMonitorCarsByObjectType(RemotGetCarsByObjectTypeReq req, TokenUser user);

    void fixCarGroupVoListData(List<TreeCar> cars);

    void fixCarGroupVoListCount(MonitorCarGroupVo monitorGroupVo);

    void fixGroupVoListData(List<MonitorCarsVo> monitorCarsVoList);

    /**
     * 填充视频设备流量使用情况
     */
    void fillUserVideoDataUsage(List<MonitorGroupVo> monitorGroupVos);

    /**
     * 填充视频设备流量使用情况
     */
    void fillCarGroupDtoUserVideoDataUsage(List<CarGroupDto> monitorGroupVos);

    void getStaticStatisticsExportV2(HttpServletResponse response, StaticStatisticsDto statisticsDto,TokenUser user);

    List<MonitorGroupVo> getCustomizeUserMonitorCars(MonitorCarsDto monitorCarsDto, List<Long> carIds, TokenUser user);

    List<MonitorCarGroupVo> getCustomizeMonitorCarGroups(MonitorCarGroupDto reqDto, List<Long> carIds, TokenUser user);

    List<CarGroupDto> getCustomizeCarGroupAndStatus(RemoteGetCarGroupReqDto reqDto, List<Long> carIds, TokenUser user);
}