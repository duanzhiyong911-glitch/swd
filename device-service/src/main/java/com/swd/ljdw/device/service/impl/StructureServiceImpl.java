package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.constant.MachineChannelType;
import com.swd.ljdw.api.feign.multimedia.RemoteMachineChannelService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.general.DeviceImageDTO;
import com.swd.ljdw.api.pojo.multimedia.*;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseTreeResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.VideoDataStatusEnum;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.ParameterTranslate;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.*;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarGroupDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.pojo.CarAllMessage;
import com.swd.ljdw.device.entity.pojo.*;
import com.swd.ljdw.device.entity.pojo.monitor.*;
import com.swd.ljdw.device.entity.pojo.structure.CarGroupStructBo;
import com.swd.ljdw.device.entity.pojo.structure.VideoCarGroupStructBo;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarGroup;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarStatus;
import com.swd.ljdw.device.entity.pojo.tree.TreeUser;
import com.swd.ljdw.device.entity.pojo.vo.OfflineCarVo;
import com.swd.ljdw.device.entity.pojo.vo.StaticStatisticsNewVo;
import com.swd.ljdw.device.entity.pojo.vo.UserVo;
import com.swd.ljdw.device.enums.DeviceImageType;
import com.swd.ljdw.device.enums.PointTypeEnum;
import com.swd.ljdw.device.enums.TreeCarStatusEnum;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.service.tree.TreeRestructionService;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.*;
import com.zzc.treecache.pojo.inner.Group;
import com.zzc.treecache.pojo.inner.Node;
import io.swagger.annotations.ApiModelProperty;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.text.Collator;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author admin
 */
@Slf4j
@Service("structureService")
public class StructureServiceImpl implements StructureService {
    @Autowired
    private TreeRestructionService treeService;
//    @Autowired(required = false)
//    private ITreeForRedisToVideoServer treeForRedisToVideoServer;
    @Autowired
    private CarService carService;
    @Autowired
    private CarGroupService carGroupService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private CarStatusService carStatusService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private UserService userService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private CarDao carDao;
    @Autowired
    private CarFuntionService carFuntionService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private ThreadPoolTaskExecutor monitorThreadPool;
    @Autowired
    private AuthService authService;
    @Autowired
    private RemoteMachineChannelService remoteMachineChannelService;
    @Autowired
    private VideoDataService videoDataService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private MachineFunctionService machineFunctionService;

    @Autowired
    private TdeviceImageService tdeviceimageService;

    @Autowired
    private ImageService imageService;

    /** 最大统计数量 */
    private static final Integer MAX_STA_COUNT = 3000;

    /**
     * 国内特殊账号：在这儿
     */
    private static final String specialUserId = "14123";

    /**
     * 最大查询包含下级车辆的数量
     */
    private static final Integer MAX_QUERY_SUB_COUNT = 3000;

    private static final String CAMERA = "camera ";

    @Value("${spring.profiles.active}")
    private String active;

    @Override
    public List<TreeUser> getChildStruc(Long userId, Long targetUserId, Integer dataType, Boolean self) {
        /**权限判断*/
        if (targetUserId != null) {
            treeService.groupAuthCheck(userId, targetUserId);
        }
        List<TreeUser> treeUsers = new ArrayList<TreeUser>();
        /**目标用户id为空，获取当前用户信息*/
        if (targetUserId == null || self) {
            if (targetUserId == null) {
                targetUserId = userId;
            }
            /**查询用户信息*/
            UserDto user = userService.getByUserId(targetUserId);
            /**用户信息*/
            TreeUser treeUser = new TreeUser(user.getUserId(), user.getParentId(), user.getUserType(), user.getName(), user.getUserName());
            /**根据数据类型设置数量*/
            if (dataType == 0) {//车辆总数
                Group group = treeService
                        .getGroupInfo(user.getUserId());
                Node[] nodes = group.nodes == null ? new Node[0] : group.nodes;
                treeUser.setUnderNum(nodes.length);
                treeUser.setTotalNum(group.totalNode);
                if (group.groups.length == 0) {
                    treeUser.setHasChild(false);
                }
            } else if (dataType == 1) {//到期设备
                Integer overServiceCount = treeService.getGroupAttr(user.getUserId(), 0, true);
                if (overServiceCount > 0) {
                    Integer userExpireCount = carService.queryExpireCount(user.getUserId(), 1);
                    treeUser.setUnderNum(userExpireCount);
                    treeUser.setTotalNum(overServiceCount);
                }
                if (overServiceCount == 0) {
                    treeUser.setHasChild(false);
                }
            } else if (dataType == 2) {//离线设备
                Integer offlineCount = treeService.getGroupAttr(user.getUserId(), 24, false) - carService.getNotActiveCount(user.getUserId());
                if (offlineCount > 0) {
                    OfflineCarVo offlineCarVo=new OfflineCarVo();
//                    offlineCarVo.setUserId(user.getUserId());
                    offlineCarVo.setRecursion(false);
                    offlineCarVo.setStartTime("0");
                    offlineCarVo.setEndTime("0");
                    Integer userOfflineCount = carService.queryOfflineCarPageCount(offlineCarVo);
                    treeUser.setUnderNum(userOfflineCount);
                    treeUser.setTotalNum(offlineCount);
                }
                if (offlineCount == 0) {
                    treeUser.setHasChild(false);
                }
            }

            treeUsers.add(treeUser);
        } else {
            /**查询分组信息*/
            Group[] groups = treeService.getChildGroup(targetUserId);
            Map<Long, Group> groupMap = new HashMap<Long, Group>();
            for (Group group : groups) {
                groupMap.put(group.groupId, group);
            }

            /**查询用户信息*/
            List<UserDto> users = userService.getByParentId(targetUserId);
            for (UserDto user : users) {
                Group group = groupMap.get(user.getUserId()) == null ? new Group() : groupMap.get(user.getUserId());
                TreeUser treeUser = new TreeUser(user.getUserId(), user.getParentId(), user.getUserType(), user.getName(), user.getUserName());
                if (dataType == 0) {//车辆总数
                    Node[] nodes = group.nodes == null ? new Node[0] : group.nodes;
                    treeUser.setUnderNum(nodes.length);
                    treeUser.setTotalNum(group.totalNode);
                    if (group.groups.length == 0) {
                        treeUser.setHasChild(false);
                    }
                    treeUsers.add(treeUser);
                } else if (dataType == 1) {//到期设备
                    Integer overServiceCount = treeService.getGroupAttr(user.getUserId(), 0, true);
                    if (overServiceCount > 0) {
                        Integer userExpireCount = carService.queryExpireCount(user.getUserId(), 1);
                        treeUser.setUnderNum(userExpireCount);
                        treeUser.setTotalNum(overServiceCount);
                        treeUsers.add(treeUser);
                    }
                } else if (dataType == 2) {//离线设备
                    Integer offlineCount = treeService.getGroupAttr(user.getUserId(), 24, false);
                    if (offlineCount > 0) {
                        OfflineCarVo offlineCarVo=new OfflineCarVo();
//                        offlineCarVo.setUserId(user.getUserId());
                        offlineCarVo.setRecursion(false);
                        offlineCarVo.setStartTime("0");
                        offlineCarVo.setEndTime("0");
                        Integer userOfflineCount = carService.queryOfflineCarPageCount(offlineCarVo);
                        treeUser.setUnderNum(userOfflineCount);
                        treeUser.setTotalNum(offlineCount);
                        treeUsers.add(treeUser);
                    }
                }
            }

        }

        return treeUsers;
    }

    @Override
    public List<TreeUser> getPastDueChildStruc(Long userId, Long targetUserId, Integer expireMaxDay, Integer dataType, Boolean self) {
        /**权限判断*/
        if (targetUserId != null) {
            treeService.groupAuthCheck(userId, targetUserId);
        }
        List<TreeUser> treeUsers = new ArrayList<>();
        /**目标用户id为空，获取当前用户信息*/
        if (targetUserId == null || self) {
            if (targetUserId == null) {
                targetUserId = userId;
            }
            /**查询用户信息*/
            UserDto user = userService.getByUserId(targetUserId);
            /**用户信息*/
            TreeUser treeUser = new TreeUser(user.getUserId(), user.getParentId(), user.getUserType(), user.getName(), user.getUserName());

            /**设置过期数量*/
            Integer overServiceCount = carService.findExpireCount(user.getUserId(), true, dataType, expireMaxDay);
            if (overServiceCount > 0) {
                Integer userExpireCount = carService.findExpireCount(user.getUserId(), false, dataType, expireMaxDay);
                treeUser.setUnderNum(userExpireCount);
                treeUser.setTotalNum(overServiceCount);
            }
            treeUsers.add(treeUser);
        } else {
            List<Long> childUserIds = userService.getUserIdsByParentId(targetUserId);
            List<TreeExpireUser> treeExpireUsers = new ArrayList<>();
            for (Long id:childUserIds) {
                String userStr=redisService.get(RedisConstant.REDIS_PAST_DUE,id.toString());
                if (StringUtil.isNotBlank(userStr)) {
                    TreeExpireUser treeExpireUser = JSON.parseObject(userStr, TreeExpireUser.class);
                    treeExpireUsers.add(treeExpireUser);
                }
            }
            if (treeExpireUsers != null && treeExpireUsers.size() > 0) {
                treeUsers = convert(treeExpireUsers, dataType + "" + expireMaxDay);
            }
        }
        return treeUsers;
    }

    private List<TreeUser> convert(List<TreeExpireUser> treeExpireUsers, String key) {
        List<TreeUser> treeUsers = new ArrayList<>();
        for (TreeExpireUser treeExpireUser : treeExpireUsers) {
            TreeUser treeUser = BeanUtil.copyToEntity(treeExpireUser, TreeUser.class);
            if("00".equals(key) ){
                treeUser.setTotalNum(treeExpireUser.getTotalServiceTimeExpireNum());
                treeUser.setUnderNum(treeExpireUser.getUnderServiceTimeExpireNum());
                treeUsers.add(treeUser);
            }else if("07".equals(key) ){
                treeUser.setTotalNum(treeExpireUser.getTotalServiceTime7ExpireNum());
                treeUser.setUnderNum(treeExpireUser.getUnderServiceTime7ExpireNum());
                treeUsers.add(treeUser);
            }else if("030".equals(key) ){
                treeUser.setTotalNum(treeExpireUser.getTotalServiceTime30ExpireNum());
                treeUser.setUnderNum(treeExpireUser.getUnderServiceTime30ExpireNum());
                treeUsers.add(treeUser);
            }else if("10".equals(key) ){
                treeUser.setTotalNum(treeExpireUser.getTotalPlatformTimeExpireNum());
                treeUser.setUnderNum(treeExpireUser.getUnderPlatformTimeExpireNum());
                treeUsers.add(treeUser);
            }else if("17".equals(key) ){
                treeUser.setTotalNum(treeExpireUser.getTotalPlatformTime7ExpireNum());
                treeUser.setUnderNum(treeExpireUser.getUnderPlatformTime7ExpireNum());
                treeUsers.add(treeUser);
            }else if("130".equals(key) ){
                treeUser.setTotalNum(treeExpireUser.getTotalPlatformTime30ExpireNum());
                treeUser.setUnderNum(treeExpireUser.getUnderPlatformTime30ExpireNum());
                treeUsers.add(treeUser);
            }else if("20".equals(key) ){
                treeUser.setTotalNum(treeExpireUser.getTotalServerTimeExpireNum());
                treeUser.setUnderNum(treeExpireUser.getUnderServerTimeExpireNum());
                treeUsers.add(treeUser);
            }else if("27".equals(key) ){
                treeUser.setTotalNum(treeExpireUser.getTotalServerTime7ExpireNum());
                treeUser.setUnderNum(treeExpireUser.getUnderServerTime7ExpireNum());
                treeUsers.add(treeUser);
            }else if("230".equals(key) ){
                treeUser.setTotalNum(treeExpireUser.getTotalServerTime30ExpireNum());
                treeUser.setUnderNum(treeExpireUser.getUnderServerTime30ExpireNum());
                treeUsers.add(treeUser);
            }
        }
        return treeUsers;
    }

    @Override
    public TreeCarGroup getCarGroup(Integer userType, Long userId, Long targetEntId) {
        TreeCarGroup treeCarGroup = new TreeCarGroup();
        treeCarGroup.setCars(new ArrayList<TreeCar>());
        treeCarGroup.setGroups(new ArrayList<CarGroupDto>());

        if (userType.equals(UserConstant.ACCOUNT_CAR)) {
            TreeCar treeCar = carService.getTreeByCarId(userId);
            if (treeCar != null) {
                treeCar.setUserId(treeCar.getEntId());
                MachineType machineType = machineTypeService.getByMachineTypeId(treeCar.getMachineType());
                if (machineType != null) {
                    treeCar.setWireless(machineType.getWireless());
                }
                treeCarGroup.getCars().add(treeCar);
            }
        } else {
            List<TreeCar> treeCars = carService.getTreeByUserIdAndGroupIdLimit(targetEntId, 0L, MAX_QUERY_SUB_COUNT);
            if (!treeCars.isEmpty()) {
                /**解析是否是无线*/
                List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
                Map<Integer, MachineType> machineTypeMap = new HashMap<Integer, MachineType>();
                for (MachineType m : machineTypes) {
                    machineTypeMap.put(m.getMachineTypeId(), m);
                }

                for (TreeCar tc : treeCars) {
                    tc.setUserId(tc.getEntId());
                    MachineType m = machineTypeMap.get(tc.getMachineType());
                    if (m != null) {
                        tc.setWireless(m.getWireless());
                    }
                }

                treeCarGroup.getCars().addAll(treeCars);
                treeCarGroup.getGroups().addAll(carGroupService.getByEntId(targetEntId));
            }
        }

        return treeCarGroup;
    }

    @Override
    public List<UserDto> getParentUserTree(Long entId, Long targetEntId) {
        List<UserDto> users = new ArrayList<>();
        List<Long> parentIds = new ArrayList<Long>();
        /**判断是否有权限*/
//        treeService.groupAuthCheck(userId, targetUserId);
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        authService.checkEntAuth(tokenUser, targetEntId);
        /**添加当前用户*/
        parentIds.add(targetEntId);
        /**当前用户id和目标用户id不是一个，请求父id*/
        if (!entId.equals(targetEntId)) {
            LinkedList<Long> parentIdsresult = userService.getLinkedParentIdsWithOwn(targetEntId);
            if (CollectionUtils.isNotEmpty(parentIdsresult)) {
                for (Long parentId : parentIdsresult) {
                    if(!targetEntId.equals(parentId)){
                        parentIds.add(parentId);
                    }
                    /**返回当前用户为最高一级的结构*/
                    if (entId.equals(parentId)) {
                        break;
                    }
                }
            }
        }
        /**批量查询用户信息*/
        if (CollectionUtils.isNotEmpty(parentIds)) {
            List<UserDto> userDBs = userService.getByUserIdBatch(parentIds);
            if (CollectionUtils.isNotEmpty(userDBs)) {
                /**用户排序*/
                Map<Long, UserDto> userMap = new HashMap<>();
                for (UserDto user : userDBs) {
                    userMap.put(user.getUserId(), user);
                }
                for (Long userIdSelect : parentIds) {
                    users.add(userMap.get(userIdSelect));
                }
            }
        }
        Collections.reverse(users);
        return users;
    }

    @Override
    public List<CarGroupDto> getCarGroupAndStatus(Integer userType, Long userId, RemoteGetCarGroupReqDto reqDto, String lang) {
        Long carId = reqDto.getCarId();
        Boolean statusFlag = reqDto.getStatusFlag();
        Long groupId = reqDto.getGroupId();
        Long targetEntId = reqDto.getTargetEntId();
        Integer mapType = reqDto.getMapType();
        Integer orderType = reqDto.getOrderType();
        Integer objectType = reqDto.getObjectType();
        Long objectId = reqDto.getObjectId();
        List<CarGroupDto> carGroups = new ArrayList<>();
        if (userType.equals(UserConstant.USER_TYPE_CAR)) {
            carGroups.addAll(getUserTypeCarGroup(userId, reqDto.getMapType()));
        } else {
            //权限判断
            // treeService.groupAuthCheck(userId, reqDto.getTargetEntId());
            carGroups = carGroupService.getByObjectId(objectId, objectType, lang);
            Map<Long, Long> filterCarGroup = new HashMap<>();
            TreeCar queryCar = new TreeCar();
            if (carId != null) {
                queryCar = carService.getTreeByCarId(carId);
                if (queryCar != null) {
                    Long carGroupId = queryCar.getCarGroupId() == null ? 0L : queryCar.getCarGroupId();
                    CarGroupDto carGroup = new CarGroupDto();
                    carGroup.setCarGroupId(carGroupId);
                    carGroups.add(carGroup);
                    filterCarGroup.put(carGroupId, carId);
                }
            }
            for (CarGroupDto cg : carGroups) {
                if (statusFlag != null && !statusFlag) {
                    continue;
                }
                if (!groupId.equals(cg.getCarGroupId())) {
                    continue;
                }
                //查询车辆信息和最后状态
                List<TreeCar> treeCars;
                List<TreeCar> treeCars2 = new ArrayList<>();
                int n = 0;
                if (PlatformConstant.dbCarStatus) {
                    //数据库直接查询在线200条，离线200条，未用100条
                    treeCars = getTopTreeCarStatus(targetEntId, groupId, mapType);
                } else {
                    //从redis获取最后位置信息，数据库数据更新比redis慢
                    List<TreeCar> cars = getCarAndStatusByGroupId(userType, targetEntId, groupId, mapType);
                    //统计数量
                    extracted(cg, cars);
                    //数量限制
                    treeCars = groupCarsFilter(cars, carId);
                    Long queryCarId = filterCarGroup.getOrDefault(groupId, null);
                    //todo 由于数量限制，查询单台设备时会把该数据添加到列表返回，后续优化不再需要这样做
                    if (Objects.nonNull(queryCarId)) {
                        TreeCar newQueryCar = new TreeCar();
                        BeanUtils.copyProperties(queryCar, newQueryCar);
                        treeCars = treeCars.stream().filter(val -> !Objects.equals(val.getCarId(), queryCarId)).collect(Collectors.toList());
                        List<Long> list = new ArrayList<>();
                        list.add(queryCarId);
                        List<CarStatusDto> statusByCarIds = carStatusService.getStatusByCarIds(list, mapType);
                        if (CollectionUtils.isNotEmpty(statusByCarIds)) {
                            newQueryCar.setCarStatus(statusByCarIds.get(0));
                        }
                        List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
                        for (MachineType m : machineTypes) {
                            if (Objects.equals(newQueryCar.getMachineType(), m.getMachineTypeId())) {
                                newQueryCar.setWireless(m.getWireless());
                            }
                        }
                        //激活/未激活
                        if (newQueryCar.getActiveTime() == null) {
                            newQueryCar.setStatus(0);
                        } else {
                            newQueryCar.setStatus(1);
                        }
                        treeCars.add(newQueryCar);
                    }
                    //默认速度排序
                    if (orderType == null) {
                        Collections.sort(treeCars);
                        Collections.reverse(treeCars);
                    }
                    if (orderType != null && orderType == 1) {
                        Map<Object, List<TreeCar>> carMapmap = treeCars.stream().filter(treeCar -> treeCar.getStatus() != null).collect(Collectors.groupingBy(TreeCar::getStatus));
                        for (Map.Entry<Object, List<TreeCar>> entry : carMapmap.entrySet()) {
                            entry.getValue().sort((o1, o2) -> {
                                Collator c = Collator.getInstance(Locale.CHINA);
                                return c.compare(o1.getMachineName(), o2.getMachineName());
                            });
                            treeCars2.addAll(entry.getValue());
                        }
                        n = 1;
                    }
                }
                if (n == 1) {
                    treeCars2.sort((o1, o2) -> o2.getStatus().compareTo(o1.getStatus()));
                    cg.setCars(treeCars2);
                } else {
                    cg.setCars(treeCars);
                }
            }
        }
        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(carGroups);
        return carGroups;
    }

    @Override
    public List<CarGroupDto> doGetCarGroupAndStatusV2(RemoteGetCarGroupReqDto reqDto) {
        TokenUser user = UserContextHolder.getCurrentUser().get();
        Long targetUserId = reqDto.getTargetEntId();
        Integer mapType = reqDto.getMapType();
        Boolean statusFlag = reqDto.getStatusFlag();
        reqDto.setTargetEntId(Objects.isNull(targetUserId)?user.getEntId():reqDto.getTargetEntId());
        reqDto.setMapType(Objects.isNull(mapType)?MapConstant.MAP_BAIDU:reqDto.getMapType());
        reqDto.setStatusFlag(Objects.isNull(statusFlag)?true:reqDto.getStatusFlag());
        reqDto.setSubFlag(Objects.isNull(reqDto.getSubFlag())?false:reqDto.getSubFlag());
        reqDto.setStatusFlag(Objects.isNull(reqDto.getStatusFlag())?true:reqDto.getStatusFlag());
        if (Objects.isNull(reqDto.getObjectId())||Objects.isNull(reqDto.getObjectType())){
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            reqDto.setObjectId(objectDto.getObjectId());
            reqDto.setObjectType(objectDto.getObjectType());
        }
        return this.getCarGroupAndStatusV2(user.getUserType(), user.getUserId(), reqDto, user.getLang());
    }

    @Override
    public List<CarGroupDto> getCarGroupAndStatusV2(Integer userType, Long userId, RemoteGetCarGroupReqDto reqDto, String lang) {
        Long carId = reqDto.getCarId();
        Boolean statusFlag = reqDto.getStatusFlag();
        Long groupId = reqDto.getGroupId();
        List<Long> groupIds = CollectionUtils.isNotEmpty(reqDto.getGroupIds())?reqDto.getGroupIds():Lists.newArrayList();
        if (Objects.nonNull(groupId)){
            groupIds.add(groupId);
        }
        Long targetEntId = reqDto.getTargetEntId();
        Integer mapType = reqDto.getMapType();
        Integer orderType = reqDto.getOrderType();
        Long objectId = reqDto.getObjectId();
        Integer objectType = reqDto.getObjectType();
        List<CarGroupDto> resultCarGroups = Lists.newArrayList();
        //单车用户
        if (userType.equals(UserConstant.USER_TYPE_CAR)) {
            return getCarGroupsByAccountCar(userId, mapType);
        }
        List<CarGroupDto> carGroups = carGroupService.getByObjectIdsAndGroupIds(objectId, objectType, lang, groupIds, reqDto.getSubFlag());
        Map<Long, Long> filterCarGroup = new HashMap<>();
        TreeCar queryCar = null;
        if (carId != null) {
            queryCar = carService.getTreeByCarId(carId);
            if (queryCar !=null){
                Long carGroupId = queryCar.getCarGroupId() == null ? 0L : queryCar.getCarGroupId();
                CarGroupDto carGroupDto = carGroups.stream().filter(group -> carGroupId.equals(group.getCarGroupId())).findFirst().orElse(null);
                if (carGroupDto == null){
                    carGroups.add(carGroupService.getByCarGroupId(carGroupId));
                }
                filterCarGroup.put(carGroupId, carId);
                groupId = Objects.isNull(groupId)? carGroupId : groupId;
            }
        }
        List<Long> objectIds = Lists.newArrayList(objectId);
        if (reqDto.getSubFlag()) {
            objectIds = enterpriseService.queryChildrenIdsByEntId(objectId, true);
        }
        for (CarGroupDto carGroupDto : carGroups) {
            if (CollectionUtils.isNotEmpty(groupIds) && !groupIds.contains(carGroupDto.getCarGroupId())) {
                continue;
            }
            //查询车辆信息和最后状态
            List<TreeCar> treeCars2 = new ArrayList<>();
            int n = 0;
//            if (PlatformConstant.dbCarStatus) {
//                //数据库直接查询在线200条，离线200条，未用100条
//                treeCars = getTopTreeCarStatus(targetUserId, groupId, mapType);
//            } else {
            //从redis获取最后位置信息，数据库数据更新比redis慢
            List<TreeCar> treeCars = getCarAndStatusByGroupIdV2(targetEntId, carGroupDto.getCarGroupId(), mapType, objectIds, carGroupDto.getObjectType());
            //统计数量
            extracted(carGroupDto, treeCars);
            //数量限制
            treeCars = groupCarsFilter(treeCars, carId);
            Long queryCarId = filterCarGroup.getOrDefault(groupId, null);
            //todo 由于数量限制，查询单台设备时会把该数据添加到列表返回，后续优化不再需要这样做
            if (Objects.nonNull(queryCarId)) {
                treeCars = treeCars.stream().filter(val -> !queryCarId.equals(val.getCarId())).collect(Collectors.toList());
                List<CarStatusDto> statusByCarIds = carStatusService.getStatusByCarIds(Lists.newArrayList(queryCarId), mapType);
                if (CollectionUtils.isNotEmpty(statusByCarIds)) {
                    queryCar.setCarStatus(statusByCarIds.get(0));
                }
                MachineType byMachineTypeId = machineTypeService.getByMachineTypeId(queryCar.getMachineType());
                queryCar.setWireless(Objects.nonNull(byMachineTypeId)?byMachineTypeId.getWireless():null);
                //激活/未激活
                queryCar.setStatus(Objects.isNull(queryCar.getActiveTime())?0:1);
                treeCars.add(queryCar);
            }
            //默认速度排序
            if (orderType == null) {
                Collections.sort(treeCars);
                Collections.reverse(treeCars);
            }
            if (orderType != null && orderType == 1) {
                Map<Object, List<TreeCar>> carMapmap = treeCars.stream().filter(treeCar -> treeCar.getStatus() != null).collect(Collectors.groupingBy(TreeCar::getStatus));
                for (Map.Entry<Object, List<TreeCar>> entry : carMapmap.entrySet()) {
                    entry.getValue().sort((o1, o2) -> {
                        Collator c = Collator.getInstance(Locale.CHINA);
                        return c.compare(o1.getMachineName(), o2.getMachineName());
                    });
                    treeCars2.addAll(entry.getValue());
                }
                n = 1;
            }
//            }
            if (!statusFlag) {
                resultCarGroups.add(carGroupDto);
                continue;
            }
            if (n == 1) {
                treeCars2.sort((o1, o2) -> o2.getStatus().compareTo(o1.getStatus()));
                carGroupDto.setCars(treeCars2);
            } else {
                carGroupDto.setCars(treeCars);
            }
            doWithCarStatus(carGroupDto.getCars());
            resultCarGroups.add(carGroupDto);
        }
        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(resultCarGroups);
        return resultCarGroups;
    }

    @Override
    public void fillUserVideoDataUsage(List<MonitorGroupVo> monitorGroupVos) {
        if (CollectionUtils.isEmpty(monitorGroupVos)) {
            return;
        }

        List<Long> carIds = monitorGroupVos.stream()
                .flatMap(v -> CollectionUtils.isNotEmpty(v.getMonitorCarsVoList())
                        ? v.getMonitorCarsVoList().stream()
                        : Stream.empty())
                .map(MonitorCarsVo::getCarId)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(carIds)) {
            return;
        }
        RemoteVideoDataUsageQueryReq remoteReq = new RemoteVideoDataUsageQueryReq();
        remoteReq.setCarIds(carIds);
        List<RemoteVideoDataUsageVo> videoDataUsageVos = videoDataService.queryMachineDataUsage(remoteReq);
        Map<Long, RemoteVideoDataUsageVo> carId2DataUsageVo = videoDataUsageVos.stream()
                .collect(Collectors.toMap(RemoteVideoDataUsageVo::getCarId, Function.identity(), (a, b) -> a));
        monitorGroupVos.forEach(v -> {
            if (CollectionUtils.isNotEmpty(v.getMonitorCarsVoList())){
                v.getMonitorCarsVoList().forEach(w -> {
                    RemoteVideoDataUsageVo videoDataUsageVo = carId2DataUsageVo.get(w.getCarId());
                    if (Objects.isNull(videoDataUsageVo)) {
                        w.setDataStatus(VideoDataStatusEnum.NORMAL.getType());
                    } else {
                        w.setDataStatus(videoDataUsageVo.getDataStatus());
                        w.setUsedDataSize(videoDataUsageVo.getUsedDataSize());
                        w.setTotalDataSize(videoDataUsageVo.getTotalDataSize());
                    }
                });
            }
        });
    }

    @Override
    public void fillCarGroupDtoUserVideoDataUsage(List<CarGroupDto> monitorGroupVos) {
        if (CollectionUtils.isEmpty(monitorGroupVos)) {
            return;
        }
        List<Long> carIds = monitorGroupVos.stream().flatMap(v -> v.getCars().stream()).map(TreeCar::getCarId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(carIds)) {
            return;
        }
        RemoteVideoDataUsageQueryReq remoteReq = new RemoteVideoDataUsageQueryReq();
        remoteReq.setCarIds(carIds);
        List<RemoteVideoDataUsageVo> videoDataUsageVos = videoDataService.queryMachineDataUsage(remoteReq);
        Map<Long, RemoteVideoDataUsageVo> carId2DataUsageVo = videoDataUsageVos.stream()
                .collect(Collectors.toMap(RemoteVideoDataUsageVo::getCarId, Function.identity(), (a, b) -> a));
        monitorGroupVos.forEach(v -> v.getCars().forEach(w -> {
            RemoteVideoDataUsageVo videoDataUsageVo = carId2DataUsageVo.get(w.getCarId());
            if (Objects.isNull(videoDataUsageVo)) {
                w.setDataStatus(VideoDataStatusEnum.NORMAL.getType());
            } else {
                w.setDataStatus(videoDataUsageVo.getDataStatus());
                w.setUsedDataSize(videoDataUsageVo.getUsedDataSize());
                w.setTotalDataSize(videoDataUsageVo.getTotalDataSize());
            }
        }));
    }

    private List<CarGroupDto> getUserTypeCarGroup(Long userId, Integer mapType) {
        List<CarGroupDto> carGroups = new ArrayList<>();
        List<TreeCar> treeCars = new ArrayList<>();
        TreeCar treeCar = carService.getTreeByCarId(userId);
        if (treeCar == null) {
            return Collections.emptyList();
        }
        //有限无线
        MachineType machineType = machineTypeService.getByMachineTypeId(treeCar.getMachineType());
        if (machineType != null) {
            treeCar.setWireless(machineType.getWireless());
        }
        //查询最后状态
        List<Long> targetCarIds = Lists.newArrayList(userId);
        List<CarStatusDto> carStatuses = carStatusService.getStatusByCarIds(targetCarIds, mapType);
        if (CollectionUtils.isNotEmpty(carStatuses)) {
            treeCar.setCarStatus(carStatuses.get(0));
        }
        treeCars.add(treeCar);
        CarGroupDto carGroup = new CarGroupDto(0L, 0L, null, treeCars, treeCars.size());
        //判断车辆在线、离线或者未激活状态
        if (treeCars.get(0).getActiveTime() == null) {
            carGroup.setNotActiveCount(1);
        } else {
            if (CollectionUtils.isNotEmpty(carStatuses)) {
                CarStatusDto carStatus = carStatuses.get(0);
                if (carStatus.getOnline() == 1) {
                    carGroup.setOnlineCount(1);
                } else {
                    carGroup.setOfflineCount(1);
                }
            } else {
                carGroup.setOfflineCount(1);
            }
        }
        carGroups.add(carGroup);
        return carGroups;
    }

    private void pointTypeCustom(List<CarGroupDto> carGroupList) {
        if (CollectionUtils.isEmpty(carGroupList)) {
            return;
        }
        for (CarGroupDto carGroup : carGroupList) {
            if (CollectionUtils.isEmpty(carGroup.getCars())) {
                continue;
            }
            for (TreeCar treeCar : carGroup.getCars()) {
                if (treeCar.getCarStatus() == null) {
                    continue;
                }
                String pointTypeDes = PositionBusinessUtil.pointTypeDesCustom(treeCar.getMachineType(), treeCar.getCarStatus().getPointType());
                if (StringUtil.isNotBlank(pointTypeDes)) {
                    treeCar.getCarStatus().setPointTypeDes(pointTypeDes);
                }
            }
        }
    }

    /**
     * add by xuejun on 20190614 数据库直接查询在线200条，离线200条，未用100条/
     */
    private List<TreeCar> getTopTreeCarStatus(Long userId, Long carGroupId, Integer mapType) {
        List<TreeCarStatus> treeCarStatuses = carService.getTreeCarStatusByUserIdAndGroupId(userId, carGroupId);
        if (treeCarStatuses == null || treeCarStatuses.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> carIds = new ArrayList<>();
        for (TreeCarStatus tc : treeCarStatuses) {
            carIds.add(tc.getCarId());
        }
        List<TreeCar> treeCars = new ArrayList<>(treeCarStatuses.size());
        for (TreeCarStatus treeCarStatus : treeCarStatuses) {
            TreeCar treeCar = new TreeCar();
            BeanUtils.copyProperties(treeCarStatus, treeCar);
            if (treeCarStatus.getActiveTime() != null) {
                //在线离线
                if (StringUtil.isBlank(treeCarStatus.getHeartTimeStr()) || StringUtil.isBlank(treeCarStatus.getStaticTimeStr())
                        || StringUtil.isBlank(treeCarStatus.getPointTimeStr())) {
                    log.warn("时间异常数据：" + treeCarStatus);
                    continue;
                }
                treeCarStatus.setHeartTime(DateTimeUtil.UTCStringToDateTime(treeCarStatus.getHeartTimeStr()).getTime());
                treeCarStatus.setStaticTime(DateTimeUtil.UTCStringToDateTime(treeCarStatus.getStaticTimeStr()).getTime());
                treeCarStatus.setPointTime(DateTimeUtil.UTCStringToDateTime(treeCarStatus.getPointTimeStr()).getTime());
                Position position = new Position();
                position.setLon(treeCarStatus.getLon());
                position.setLat(treeCarStatus.getLat());
                //校准
                calibrateService.calPosition(position, mapType);
                treeCarStatus.setLonc(position.getLonc());
                treeCarStatus.setLatc(position.getLatc());
                treeCar.setCarStatus(new CarStatusDto());
                BeanUtils.copyProperties(treeCarStatus, treeCar.getCarStatus());
            }
            treeCars.add(treeCar);
        }
        //排序
        Collections.sort(treeCars);
        //逆序
        Collections.reverse(treeCars);
        return treeCars;
    }

    /**
     * 对分组的全量数据进行过滤，在线离线各200，未用100
     *
     * @param treeCars treeCars
     * @param carId 车辆id
     * @return List<TreeCar>
     */
    private List<TreeCar> groupCarsFilter(List<TreeCar> treeCars, Long carId) {
        List<TreeCar> filterCars = new ArrayList<>();
        //在线最多200条、离线最多200条，未用最多100条
        List<TreeCar> notactiveCars = new ArrayList<>(110);
        List<TreeCar> onlineCars = new ArrayList<>(210);
        List<TreeCar> offlineCars = new ArrayList<>(210);
        //初步优化V1.0: 小于500台则直接添加,不做限制
        boolean isMax = treeCars.size() > CarConstant.CAR_MONITOR_MAX;
        //将查询的carId 添加进来， 避免无法搜寻到...
        boolean isFindCar = carId != null;
        for (TreeCar treeCar : treeCars) {
            //特殊， 按车辆查询用
            if (isFindCar && treeCar.getCarId().equals(carId)) {
                filterCars.add(treeCar);
                isFindCar = false;
                continue;
            }
            //未激活
            if (Objects.isNull(treeCar.getCarStatus()) || Objects.isNull(treeCar.getActiveTime())) {
                if (isMax && notactiveCars.size() >= 100) {
                    continue;
                }
                treeCar.setStatus(0);
                notactiveCars.add(treeCar);
            } else {
                treeCar.setStatus(1);
            }
            Integer online = treeCar.getCarStatus() != null?treeCar.getCarStatus().getOnline():null;
            if (treeCar.getCarStatus() != null) {
                online = treeCar.getCarStatus().getOnline();
            }
            //在线
            if (online != null && online == 1) {
                if (isMax && onlineCars.size() >= 450) {
                    continue;
                }
                onlineCars.add(treeCar);
            }
            //离线
            if (online != null && online == 0) {
                if (isMax && offlineCars.size() >= 450) {
                    continue;
                }
                offlineCars.add(treeCar);
            }
            int totalSize = notactiveCars.size() + onlineCars.size() + offlineCars.size();
            if (totalSize >= 1000) {
                break;
            }
        }
        filterCars.addAll(notactiveCars);
        filterCars.addAll(onlineCars);
        filterCars.addAll(offlineCars);
        //不在前五百内 则需要额外加入
        if (isFindCar) {
            for (TreeCar treeCar : treeCars) {
                if (treeCar.getCarId().equals(carId)) {
                    filterCars.add(treeCar);
                    break;
                }
            }
        }
        return filterCars;
    }

    /**
     * 根据用户id和分组id查询车辆信息和状态
     *
     * @param objectId 用户id
     * @param carGroupId 分组id
     * @param mapType 地图类型
     * @return List<TreeCar>
     */
    private List<TreeCar> getCarAndStatusByGroupId(Integer objectType, Long objectId, Long carGroupId, Integer mapType) {
        // 默认限制3000，国内在这儿链路下的限制1000
        int size = MAX_QUERY_SUB_COUNT;
        Boolean isChildFlag = redisService.isMember(TreeCacheConstant.ALL_SUB + specialUserId, String.valueOf(objectId));
        if (isChildFlag) {
            size = BatchLimitConstant.MAX_COUNT_1000;
        }
        List<TreeCar> treeCars = carService.getByObjectIdsAndGroupIdLimit(Lists.newArrayList(objectId), objectType, carGroupId, size);
        if (CollectionUtils.isEmpty(treeCars)) {
            return treeCars;
        }
        //默认分组车辆状态
        List<Long> carIds = new ArrayList<>();
        //查询激活设备的在线状态
        List<Long> activeCarIds = new ArrayList<>();
        for (TreeCar tc : treeCars) {
            Long carId = tc.getCarId();
            carIds.add(carId);
            if (tc.getActiveTime() == null) {
                continue;
            }
            activeCarIds.add(carId);
        }
        //解析是否是无线
        Map<Integer, MachineType> machineTypeMap = machineTypeService.getAllMap();
        List<CarStatusDto> carStatuses = carStatusService.getStatusByCarIds(activeCarIds, mapType);
        Map<Long, CarStatusDto> carStatusMap = carStatuses.stream().collect(Collectors.toMap(CarStatusDto::getCarId, item -> item));
        //拼装数据
        for (TreeCar treeCar : treeCars) {
            treeCar.setExpireDay(CarUtils.getCarExpireDay(treeCar.getServiceState(),treeCar.getCustomExpireTime()));
            MachineType m = machineTypeMap.get(treeCar.getMachineType());
            if (m != null) {
                treeCar.setWireless(m.getWireless());
            }
            //设置最后状态
            CarStatusDto cs = carStatusMap.get(treeCar.getCarId());
            if (cs != null) {
                treeCar.setCarStatus(cs);
            }
        }
        //排序
        Collections.sort(treeCars);
        //逆序
        Collections.reverse(treeCars);
        return treeCars;
    }

    /**
     * 根据组织/部门和分组id查询车辆信息和状态
     *
     * @param entId 用户id
     * @param carGroupId 分组id
     * @param mapType 地图类型
     * @return List<TreeCar>
     */
    private List<TreeCar> getCarAndStatusByGroupIdV2(Long entId, Long carGroupId, Integer mapType, List<Long> objectIds, Integer objectType) {
        // 默认限制3000，国内在这儿链路下的限制1000
        int size = MAX_QUERY_SUB_COUNT;
        Boolean isChildFlag = redisService.isMember(TreeCacheConstant.ALL_SUB + specialUserId, String.valueOf(entId));
        if (isChildFlag) {
            size = BatchLimitConstant.MAX_COUNT_1000;
        }
        List<TreeCar> treeCars = carService.getByObjectIdsAndGroupIdLimit(objectIds, objectType, carGroupId, size);
        if (CollectionUtils.isEmpty(treeCars)) {
            return treeCars;
        }
        //查询激活设备的在线状态
        List<Long> activeCarIds = new ArrayList<>();
        for (TreeCar tc : treeCars) {
            Long carId = tc.getCarId();
            if (tc.getActiveTime() == null) {
                continue;
            }
            activeCarIds.add(carId);
        }
        // 解析是否是无线
        Map<Integer, MachineType> machineTypeMap = machineTypeService.getAllMap();
        Map<Long, CarStatusDto> carStatusMap = carStatusService.getStatusMapByCarIds(activeCarIds, mapType);
        //拼装数据
        for (TreeCar treeCar : treeCars) {
            MachineType machineType = machineTypeMap.get(treeCar.getMachineType());
            if (Objects.nonNull(machineType)) {
                treeCar.setWireless(machineType.getWireless());
            }
            //设置最后状态
            CarStatusDto cs = carStatusMap.get(treeCar.getCarId());
            if (Objects.nonNull(cs)) {
                treeCar.setCarStatus(cs);
            }
        }
        return treeCars;
    }

    private List<CarAllMessage> getCarAllMessage(Long userId, Long carGroupId, Integer mapType, Integer pageNO, Integer rowCount, Integer status) {

        List<CarAllMessage> cars = carService.GetTreeByUserIdAndGroupId(userId, carGroupId, pageNO, rowCount, status);
        if (cars.size() > 0) {
            List<Long> carIds = new ArrayList<>();
            for (CarAllMessage carMess : cars) {
                carIds.add(carMess.getCarId());
            }

            /**解析是否是无线*/
            List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
            Map<Integer, MachineType> machineTypeMap = new HashMap<Integer, MachineType>();
            for (MachineType m : machineTypes) {
                machineTypeMap.put(m.getMachineTypeId(), m);
            }

            //查询激活设备的在线状态
            List<Long> activeCarIds = new ArrayList<>();
            for (CarAllMessage car : cars) {
                if (car.getActiveTime() == null) {
                    continue;
                }
                activeCarIds.add(car.getCarId());
            }
            List<CarStatusDto> carStatuses = carStatusService.getStatusByCarIds(activeCarIds, mapType);
            Map<Long, CarStatusDto> carStatusMap = new HashMap<>();
            for (CarStatusDto cs : carStatuses) {
                carStatusMap.put(cs.getCarId(), cs);
            }
            //拼装数据
            for (CarAllMessage car : cars) {
                MachineType m = machineTypeMap.get(car.getMachineType());
                if (m != null) {
                    car.setWireless(m.getWireless());
                }

                /**设置最后状态*/
                CarStatusDto cs = carStatusMap.get(car.getCarId());
                if (cs != null) {
                }
                    car.setCarStatus(cs);
            }

        }
        Collections.reverse(cars); //逆序
        return cars;
    }

    @Override
    public List<TreeCar> getTreeCarByGroupId(Integer userType, Long targetUserId, Long carGroupId, Integer mapType) {
        return getCarAndStatusByGroupId(userType, targetUserId, carGroupId, mapType);
    }


    @Override
    public List<CarGroupDto> getCarGroupAndStatusNews(Integer userType, Long userId, Long targetUserId, Long groupId, Integer mapType,
                                                   Boolean statusFlag, Integer status, Integer pageNO, Integer rowCount) {

        List<CarGroupDto> carGroups = new ArrayList<>();
        /**权限判断*/
        treeService.groupAuthCheck(userId, targetUserId);
        carGroups = carGroupService.getByEntId(targetUserId);
        /**统计分组内车辆总数、在线数、离线数*/
//			Map<Integer, CarGroupStat> carGroupStat = new HashMap<>();
//			carGroupStat = treeService.statGroup(targetUserId);

//			Integer notActiveCount = 0;
        for (CarGroupDto cg : carGroups) {
//				CarGroupStat cgs = carGroupStat.get(cg.getCarGroupId());
//				if (cgs != null) {
//					notActiveCount += cgs.getNotActiveCount();
//
//					cg.setOnlineCount(cgs.getOnlineCount());
//					cg.setOfflineCount(cgs.getOfflineCount());
//					cg.setNotActiveCount(cgs.getNotActiveCount());
//					Integer allCount = cgs.getOnlineCount() + cgs.getOfflineCount() + cgs.getNotActiveCount();
//					cg.setAllCount(allCount);
//
//					if (!allCount.equals(cgs.getNotActiveCount())) {
//						log.warn("在线离线未用单项汇总:" + allCount + ";总设备数" + cgs.getAllCount() + ";用户ID:" + targetUserId + ";分组ID:" + cgs.getCarGroupId());
//					}
//				}

            if (statusFlag != null && !statusFlag) {
                continue;
            }
            /**查询车辆信息和最后状态*/
            if (groupId.equals(cg.getCarGroupId())) {
                List<CarAllMessage> allCars = getCarAllMessage(targetUserId, groupId, mapType, pageNO, rowCount, status);
                int onlineCount = 0;//在线数量
                int offlineCount = 0;//离线数量
                int notActiveCount = 0;//未激活数量

                //设置未激活、在线、离线数量
                for (CarAllMessage car : allCars){
                    CarStatusDto carStatus = car.getCarStatus();
                    //设备没有状态信息则加入未激活数量
                    if (Objects.isNull(carStatus)) {
                        notActiveCount++;
                        continue;
                    }
                    // 未激活
                    if (TreeCarStatusEnum.UN_STATUS.getCode().toString().equals(car.getStatus())){
                        notActiveCount++;
                    }else if (TreeCarStatusEnum.ONLINE.getCode().equals(carStatus.getOnline())){
                        onlineCount++;
                    }else {
                        offlineCount++;
                    }
                }

                cg.setOnlineCount(onlineCount);//设备在线数量
                cg.setOfflineCount(offlineCount);//设备离线数量
                cg.setNotActiveCount(notActiveCount);//设备未激活数量
                cg.setAllCount(allCars.size());//设置总数量,应等于用户下所持有的设备总数
                cg.setAllCars(allCars);
            }
        }

        return carGroups;
    }

    @Override
    public List<CarGroupDto> queryCarGroupAndStatus(CarGroupStructBo carGroupStruct, TokenUser user) {
        carGroupStruct.setUserId(user.getUserId());
        carGroupStruct.setUserType(user.getUserType());
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        Long objectId = objectDto.getObjectId();
        Integer objectType = objectDto.getObjectType();
        String lang = user.getLang();
        //是否为获取下级- 单车用户除外
        if (carGroupStruct.getSubFlag() != null && carGroupStruct.getSubFlag() && !user.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
            Long userId = user.getUserId();
            if (carGroupStruct.getTargetUserId() != null) {
                userId = carGroupStruct.getTargetUserId();
            } else {
                carGroupStruct.setTargetUserId(userId);
            }
            Group group = treeService.getGroupInfo(userId);
            if (group == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            //旗下总设备数量 大于3000则不展示
            Integer allCount = group.totalNode;
            if (allCount == 0) {
                return Collections.emptyList();
            }
            if (allCount > MAX_QUERY_SUB_COUNT) {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            }
            carGroupStruct.setAllCount(allCount);
        }
        Integer userType = carGroupStruct.getUserType();
        Long userId = carGroupStruct.getUserId();
        Long targetUserId = carGroupStruct.getTargetUserId();
        Integer mapType = carGroupStruct.getMapType();
        //单车用户
        if (userType.equals(UserConstant.USER_TYPE_CAR)) {
            return getCarGroupsByAccountCar(userId, mapType);
        }
        //获取所有车辆 （含下级）
        if (carGroupStruct.getSubFlag() != null && carGroupStruct.getSubFlag()) {
            return getCarGroupsBySub(carGroupStruct);
        }
        /**权限判断*/
        if (targetUserId != null && !userId.equals(targetUserId)) {
            treeService.groupAuthCheck(userId, targetUserId);
        } else {
            targetUserId = userId;
        }
        List<CarGroupDto> carGroups = carGroupService.getByObjectId(objectId, objectType, lang);
        /**统计分组内车辆总数、在线数、离线数、未激活数*/
//			Map<Integer, CarGroupStat> carGroupStat;
//			if (PlatformConstant.dbCarStatus) {
//				//modify by xuejun on 2019-06-06 修改为直接从数据库进行数据统计
//				carGroupStat = carService.statisticCountByUserId(targetUserId);
//			} else {
//				//从树组件获取统计数据
//				carGroupStat = treeService.statGroup(targetUserId);
//			}
        Boolean statusFlag = carGroupStruct.getStatusFlag();
        Integer orderType = carGroupStruct.getOrderType();
        Set<Long> groups = new HashSet<>();
        //默认查询所有分组
        carGroups.forEach(carGroup -> groups.add(carGroup.getCarGroupId()));
        Map<Long, Long> filterCarGroup = new HashMap<>();
        TreeCar queryCar = new TreeCar();
        if (carGroupStruct.getCarId() != null) {
            queryCar = carService.getTreeByCarId(carGroupStruct.getCarId());
            if (queryCar != null) {
                Long carGroupId = queryCar.getCarGroupId() == null ? 0L : queryCar.getCarGroupId();
                groups.add(carGroupId);
                filterCarGroup.put(carGroupId, carGroupStruct.getCarId());
            }
        }
        for (CarGroupDto cg : carGroups) {
            Long groupId = cg.getCarGroupId();
//				CarGroupStat cgs = carGroupStat.get(groupId);
//				if (cgs != null) {
//					cg.setOnlineCount(cgs.getOnlineCount());
//					cg.setOfflineCount(cgs.getOfflineCount());
//					cg.setNotActiveCount(cgs.getNotActiveCount());
//					Integer allCount = cgs.getOnlineCount() + cgs.getOfflineCount() + cgs.getNotActiveCount();
//					cg.setAllCount(allCount);
//					if (!allCount.equals(cgs.getAllCount())) {
//						log.warn("在线离线未用单项汇总:" + allCount + ";总设备数" + cgs.getAllCount() + ";用户ID:" + targetUserId + ";分组ID:" + cgs.getCarGroupId());
//					}
//				}
            if (statusFlag != null && !statusFlag) {
                continue;
            }
            if (!groups.contains(groupId)) {
                continue;
            }
            /**查询车辆信息和最后状态*/
            List<TreeCar> treeCars;
            List<TreeCar> treeCars2 = new ArrayList<>();
            int n = 0;
            if (PlatformConstant.dbCarStatus) {
                //数据库直接查询在线200条，离线200条，未用100条
                treeCars = getTopTreeCarStatus(targetUserId, groupId, mapType);
            } else {
                //从redis获取最后位置信息，数据库数据更新比redis慢
                List<TreeCar> cars = getCarAndStatusByGroupId(objectType, objectId, groupId, mapType);
                //统计数量
                extracted(cg, cars);
                //数量限制
                Long queryCarId = filterCarGroup.getOrDefault(groupId, null);
                treeCars = groupCarsFilter(cars, queryCarId);
                //todo 由于数量限制，查询单台设备时会把该数据添加到列表返回，后续优化不再需要这样做
                if (Objects.nonNull(queryCarId)) {
                    treeCars = treeCars.stream().filter(val -> !Objects.equals(val.getCarId(), queryCarId)).collect(Collectors.toList());
                    List<Long> list = new ArrayList<>();
                    list.add(queryCarId);
                    List<CarStatusDto> statusByCarIds = carStatusService.getStatusByCarIds(list, mapType);
                    if (CollectionUtils.isNotEmpty(statusByCarIds)) {
                        queryCar.setCarStatus(statusByCarIds.get(0));
                    }
                    List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
                    for (MachineType m : machineTypes) {
                        if (Objects.equals(queryCar.getMachineType(), m.getMachineTypeId())) {
                            queryCar.setWireless(m.getWireless());
                        }
                    }
                    //激活/未激活
                    if (queryCar.getActiveTime() == null) {
                        queryCar.setStatus(0);
                    } else {
                        queryCar.setStatus(1);
                    }
                    treeCars.add(queryCar);
                }
                //默认速度排序
                if (orderType == null || orderType == 0) {
                    Collections.sort(treeCars);
                    Collections.reverse(treeCars);
                }
                if (orderType != null && orderType.intValue() == 1) {
                    /*cg.getCars().sort(Comparator.comparing(TreeCar-> TreeCar.getMachineName()));*/
                    // 20230410 去掉为status为空的
                    Map<Object, List<TreeCar>> carMapmap = treeCars.stream().filter(e -> e.getStatus() != null).collect(Collectors.groupingBy(TreeCar::getStatus));
                    for (Map.Entry<Object, List<TreeCar>> entry : carMapmap.entrySet()) {
                        Collections.sort(entry.getValue(), new Comparator<TreeCar>() {
                            @Override
                            public int compare(TreeCar o1, TreeCar o2) {
                                Collator c = Collator.getInstance(Locale.CHINA);
                                return c.compare(o1.getMachineName(), o2.getMachineName());
                            }
                        });
                        treeCars2.addAll(entry.getValue());
                    }
                    n = 1;
                }
            }
            if (n == 1) {
                Collections.sort(treeCars2, (o1, o2) -> o2.getStatus().compareTo(o1.getStatus()));
                cg.setCars(treeCars2);
            } else {
                cg.setCars(treeCars);
            }
            // 20231120 修改 监控-设备/地图比例展示规则优化
            doWithCarStatus(cg.getCars());
        }
        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(carGroups);
        return carGroups;
    }

    @Override
    public List<CarGroupDto> queryCarsStatusByObjectId(CarGroupStructBo reqBo, TokenUser user) {
        reqBo.setUserId(user.getUserId());
        reqBo.setUserType(user.getUserType());
        //是否为获取下级- 单车用户除外
        if (reqBo.getSubFlag() != null && reqBo.getSubFlag() && !user.getUserType().equals(UserConstant.USER_TYPE_CAR)) {
            Long userId = user.getUserId();
            if (reqBo.getTargetUserId() != null) {
                userId = reqBo.getTargetUserId();
            } else {
                reqBo.setTargetUserId(userId);
            }
            Group group = treeService.getGroupInfo(userId);
            if (group == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            //旗下总设备数量 大于3000则不展示
            Integer allCount = group.totalNode;
            if (allCount == 0) {
                return Collections.emptyList();
            }
            if (allCount > MAX_QUERY_SUB_COUNT) {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            }
            reqBo.setAllCount(allCount);
        }
        Integer userType = reqBo.getUserType();
        Long userId = reqBo.getUserId();
        Long targetUserId = reqBo.getTargetUserId();
        Integer mapType = reqBo.getMapType();
        //单车用户
        if (userType.equals(UserConstant.ACCOUNT_CAR)) {
            return getCarGroupsByAccountCar(userId, mapType);
        }
        //获取所有车辆 （含下级）
        if (reqBo.getSubFlag() != null && reqBo.getSubFlag()) {
            return getCarGroupsBySub(reqBo);
        }
        /**权限判断*/
        if (targetUserId != null && !userId.equals(targetUserId)) {
            treeService.groupAuthCheck(userId, targetUserId);
        } else {
            targetUserId = userId;
        }
//        List<CarGroupDto> carGroups = carGroupService.getByUserId(targetUserId);
        List<CarGroupDto> carGroups = carGroupService.getByObjectId(reqBo.getObjectId(), reqBo.getObjectType(), user.getLang());
        if (CollectionUtils.isEmpty(carGroups)){
            return Collections.emptyList();
        }
        /**统计分组内车辆总数、在线数、离线数、未激活数*/
//			Map<Integer, CarGroupStat> carGroupStat;
//			if (PlatformConstant.dbCarStatus) {
//				//modify by xuejun on 2019-06-06 修改为直接从数据库进行数据统计
//				carGroupStat = carService.statisticCountByUserId(targetUserId);
//			} else {
//				//从树组件获取统计数据
//				carGroupStat = treeService.statGroup(targetUserId);
//			}
        Boolean statusFlag = reqBo.getStatusFlag();
        Integer orderType = reqBo.getOrderType();
        Set<Long> groups = new HashSet<>();
        //默认查询所有分组
        carGroups.forEach(carGroup -> groups.add(carGroup.getCarGroupId()));
        Map<Long, Long> filterCarGroup = new HashMap<>();
        TreeCar queryCar = new TreeCar();
        if (reqBo.getCarId() != null) {
            queryCar = carService.getTreeByCarId(reqBo.getCarId());
            if (queryCar != null) {
                Long carGroupId = queryCar.getCarGroupId() == null ? 0L : queryCar.getCarGroupId();
                groups.add(carGroupId);
                filterCarGroup.put(carGroupId, reqBo.getCarId());
            }
        }
        for (CarGroupDto carGroupDto : carGroups) {
            Long groupId = carGroupDto.getCarGroupId();
//				CarGroupStat cgs = carGroupStat.get(groupId);
//				if (cgs != null) {
//					cg.setOnlineCount(cgs.getOnlineCount());
//					cg.setOfflineCount(cgs.getOfflineCount());
//					cg.setNotActiveCount(cgs.getNotActiveCount());
//					Integer allCount = cgs.getOnlineCount() + cgs.getOfflineCount() + cgs.getNotActiveCount();
//					cg.setAllCount(allCount);
//					if (!allCount.equals(cgs.getAllCount())) {
//						log.warn("在线离线未用单项汇总:" + allCount + ";总设备数" + cgs.getAllCount() + ";用户ID:" + targetUserId + ";分组ID:" + cgs.getCarGroupId());
//					}
//				}
            if (statusFlag != null && !statusFlag) {
                continue;
            }
            if (!groups.contains(groupId)) {
                continue;
            }
            /**查询车辆信息和最后状态*/
            List<TreeCar> treeCars;
            List<TreeCar> treeCars2 = new ArrayList<>();
            int n = 0;
            if (PlatformConstant.dbCarStatus) {
                //数据库直接查询在线200条，离线200条，未用100条
                treeCars = getTopTreeCarStatus(targetUserId, groupId, mapType);
            } else {
                //从redis获取最后位置信息，数据库数据更新比redis慢
                List<TreeCar> cars = getCarAndStatusByGroupId(userType, targetUserId, groupId, mapType);
                //统计数量
                extracted(carGroupDto, cars);
                //数量限制
                Long queryCarId = filterCarGroup.getOrDefault(groupId, null);
                treeCars = groupCarsFilter(cars, queryCarId);
                //todo 由于数量限制，查询单台设备时会把该数据添加到列表返回，后续优化不再需要这样做
                if (Objects.nonNull(queryCarId)) {
                    treeCars = treeCars.stream().filter(val -> !Objects.equals(val.getCarId(), queryCarId)).collect(Collectors.toList());
                    List<Long> list = new ArrayList<>();
                    list.add(queryCarId);
                    List<CarStatusDto> statusByCarIds = carStatusService.getStatusByCarIds(list, mapType);
                    if (CollectionUtils.isNotEmpty(statusByCarIds)) {
                        queryCar.setCarStatus(statusByCarIds.get(0));
                    }
                    List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
                    for (MachineType m : machineTypes) {
                        if (Objects.equals(queryCar.getMachineType(), m.getMachineTypeId())) {
                            queryCar.setWireless(m.getWireless());
                        }
                    }
                    //激活/未激活
                    if (queryCar.getActiveTime() == null) {
                        queryCar.setStatus(0);
                    } else {
                        queryCar.setStatus(1);
                    }
                    treeCars.add(queryCar);
                }
                //默认速度排序
                if (orderType == null || orderType == 0) {
                    Collections.sort(treeCars);
                    Collections.reverse(treeCars);
                }
                if (orderType != null && orderType.intValue() == 1) {
                    /*cg.getCars().sort(Comparator.comparing(TreeCar-> TreeCar.getMachineName()));*/
                    // 20230410 去掉为status为空的
                    Map<Object, List<TreeCar>> carMapmap = treeCars.stream().filter(e -> e.getStatus() != null).collect(Collectors.groupingBy(TreeCar::getStatus));
                    for (Map.Entry<Object, List<TreeCar>> entry : carMapmap.entrySet()) {
                        Collections.sort(entry.getValue(), new Comparator<TreeCar>() {
                            @Override
                            public int compare(TreeCar o1, TreeCar o2) {
                                Collator c = Collator.getInstance(Locale.CHINA);
                                return c.compare(o1.getMachineName(), o2.getMachineName());
                            }
                        });
                        treeCars2.addAll(entry.getValue());
                    }
                    n = 1;
                }
            }
            if (n == 1) {
                Collections.sort(treeCars2, (o1, o2) -> o2.getStatus().compareTo(o1.getStatus()));
                carGroupDto.setCars(treeCars2);
            } else {
                carGroupDto.setCars(treeCars);
            }
            // 20231120 修改 监控-设备/地图比例展示规则优化
            doWithCarStatus(carGroupDto.getCars());
        }
        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(carGroups);
        return carGroups;
    }

    private  static void doWithCarStatus(List<TreeCar> treeCars) {
        if(CollectionUtils.isNotEmpty(treeCars) && treeCars.size() == 1){
            treeCars.stream().forEach(treeCar -> {
                CarStatusDto carStatus = treeCar.getCarStatus();
                if(carStatus !=null){
                    carStatus.setShow("1");
                }
            });
            return;
        }
        List<CarStatusDto> carstatus = treeCars.stream()
                .filter(f-> f.getCarStatus()!=null)
                .map(e -> e.getCarStatus())
                .collect(Collectors.toList());
        // 车辆监控状态处理
        PositionUtil.dealWithCarStatus(carstatus);
        // 使用 Map 存储 CarStatus，以提高查找效率
        Map<Long, CarStatusDto> carStatusMap = carstatus.stream()
                .collect(Collectors.toMap(CarStatusDto::getCarId, Function.identity()));

        treeCars.replaceAll(treeCar -> {
            if (MachineTypeConstant.PET_TYPES.contains(treeCar.getMachineType())) {
                treeCar.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
            } else {
                treeCar.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
            }
            CarStatusDto carStatus = carStatusMap.get(treeCar.getCarId());
            if (carStatus != null) {
                treeCar.getCarStatus().setShow(carStatus.getShow());
            }
            return treeCar;
        });
    }


    /**
     * 设置相关统计数量
     * @param carGroupDto
     * @param treeCars
     */
    private void extracted(CarGroupDto carGroupDto, List<TreeCar> treeCars) {
        int onlineCount = 0;//在线数量
        int offlineCount = 0;//离线数量
        int notActiveCount = 0;//未激活数量
        //设置未激活、在线、离线数量
        for (TreeCar treeCar : treeCars){
            CarStatusDto carStatus = treeCar.getCarStatus();
            //设备没有状态信息则加入未激活数量
            if (Objects.isNull(carStatus) || Objects.isNull(treeCar.getActiveTime())) {
                notActiveCount++;
                continue;
            }
            // 未激活
            if (TreeCarStatusEnum.UN_STATUS.getCode().equals(treeCar.getStatus())){
                notActiveCount++;
            }else if (TreeCarStatusEnum.ONLINE.getCode().equals(carStatus.getOnline())){
                onlineCount++;
            }else {
                offlineCount++;
            }
            treeCar.setServiceState(CarUtils.getCarServiceState(treeCar.getServiceState(), treeCar.getCustomExpireTime()));
        }
        carGroupDto.setOnlineCount(onlineCount);//设备在线数量
        carGroupDto.setOfflineCount(offlineCount);//设备离线数量
        carGroupDto.setNotActiveCount(notActiveCount);//设备未激活数量
        carGroupDto.setAllCount(treeCars.size());//设置总数量,应等于用户下所持有的设备总数
    }

    /**
     * 获取 自身及下级的设备信息及状态, （含下级总数默认为： 00）
     *
     * @author saiuna
     * @Date: 2021/3/9  10:31
     */
    private List<CarGroupDto> getCarGroupsBySub(CarGroupStructBo carGroupStruct) {
        Long userId = carGroupStruct.getUserId();
        Long targetUserId = carGroupStruct.getTargetUserId();
        /**权限判断*/
        if (!userId.equals(targetUserId)) {
            treeService.groupAuthCheck(userId, targetUserId);
            userId = targetUserId;
        }
        /**查询车辆信息和最后状态*/
        //获取已激活的设备
        List<TreeCar> treeCars;
        //限制在3000内
        Integer limitSize = carGroupStruct.getAllCount() == null ? MAX_QUERY_SUB_COUNT : (carGroupStruct.getAllCount() > MAX_QUERY_SUB_COUNT ? MAX_QUERY_SUB_COUNT : carGroupStruct.getAllCount());
        if (userId == 1) {
//			Boolean isActive = limitSize == 3000;
            Boolean isActive = null;
            treeCars = carService.getTopCarByMap(limitSize, isActive ? isActive : null);
        } else {
            treeCars = carService.getCarsWithSub(userId);
        }
        CarGroupDto carGroup = new CarGroupDto(0, 0, 0, 0);
        carGroup.setCarGroupId(-1L);
        carGroup.setName("sub group");
        if (treeCars.size() == 0) {
            return Lists.newArrayList(carGroup);
        }
        Integer onlineCount = 0;
        Integer offlineCount = 0;
        Integer notActiveCount = 0;
        /**默认分组车辆状态*/
        List<Long> carIds = new ArrayList<>();
        treeCars.forEach(treeCar -> carIds.add(treeCar.getCarId()));
        /**解析是否是无线*/
        List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
        Map<Integer, MachineType> machineTypeMap = new HashMap<>((int) (machineTypes.size() / 0.75) + 1);
        machineTypes.forEach(m -> machineTypeMap.put(m.getMachineTypeId(), m));
        Map<Long, String> carIdImeiMap = new HashMap<>((int) (0.75 / treeCars.size()) + 1);
        //查询激活设备的在线状态
        List<Long> activeCarIds = new ArrayList<>();
        for (TreeCar tc : treeCars) {
            if (tc.getActiveTime() == null) {
                notActiveCount++;
                continue;
            }
//			activeCarIds.add(tc.getCarId());
            carIdImeiMap.put(tc.getCarId(), tc.getImei());
        }
        //最后状态
//		List<CarStatus> carStatuses = carStatusService.getStatusByCarIds(activeCarIds, carGroupStruct.getMapType());
        List<CarStatusDto> carStatuses = carStatusService.getStatusByMap(carIdImeiMap, carGroupStruct.getMapType());
        Map<Long, CarStatusDto> carStatusMap = new HashMap<>((int) (activeCarIds.size() / 0.75) + 1);
        for (CarStatusDto cs : carStatuses) {
            //redis 上 1为在线 0为离线
            if (cs.getOnline() == 1) {
                onlineCount++;
            } else {
                offlineCount++;
            }
            carStatusMap.put(cs.getCarId(), cs);
        }
        for (TreeCar treeCar : treeCars) {
            MachineType m = machineTypeMap.get(treeCar.getMachineType());
            if (m != null) {
                treeCar.setWireless(m.getWireless());
            }
            /**设置最后状态*/
            treeCar.setCarStatus(carStatusMap.get(treeCar.getCarId()));
        }
        //添加量
//		treeCars = groupCarsFilter(treeCars, null);
        //默认速度排序
        Integer orderType = carGroupStruct.getOrderType();
        if (orderType == null) {
            Collections.sort(treeCars);
            Collections.reverse(treeCars);
        } else if (orderType.intValue() == 1) {
            Collections.sort(treeCars, Comparator.comparing(TreeCar::getMachineName));
        }
        carGroup.setOfflineCount(offlineCount);
        carGroup.setOnlineCount(onlineCount);
        carGroup.setNotActiveCount(notActiveCount);
        carGroup.setAllCount(offlineCount + onlineCount + notActiveCount);
        // 20231120 修改 监控-设备/地图比例展示规则优化
        doWithCarStatus(treeCars);
        carGroup.setCars(treeCars);
        ArrayList<CarGroupDto> carGroups = Lists.newArrayList(carGroup);
        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(carGroups);
        return carGroups;
    }


    /**
     * 获取单车用户的车辆状态信息
     *
     * @author saiuna
     * @Date: 2021/3/8  11:44
     */
    @Override
    public List<CarGroupDto> getCarGroupsByAccountCar(Long carId, Integer mapType) {
        List<CarGroupDto> carGroups = new ArrayList<>();
        List<TreeCar> treeCars = new ArrayList<>();
        TreeCar treeCar = carService.getTreeByCarId(carId);
        if (treeCar != null) {
            /**有限无线*/
            MachineType machineType = machineTypeService.getByMachineTypeId(treeCar.getMachineType());
            if (machineType != null) {
                treeCar.setWireless(machineType.getWireless());
            }
            /**查询最后状态*/
            List<Long> targetCarIds = new ArrayList<>();
            targetCarIds.add(carId);
            List<CarStatusDto> carStatuses = carStatusService.getStatusByCarIds(targetCarIds, mapType);
            if (carStatuses.size() > 0) {
                treeCar.setCarStatus(carStatuses.get(0));
            }
            treeCars.add(treeCar);
            fillTreeCarMachineChannelInfo(treeCars);
            CarGroupDto carGroup = new CarGroupDto(0L, 0L, null, treeCars, treeCars.size());
            /**判断车辆在线、离线或者未激活状态*/
            if (treeCars.get(0).getActiveTime() == null) {
                carGroup.setNotActiveCount(1);
            } else {
                if (carStatuses.size() > 0) {
                    CarStatusDto carStatus = carStatuses.get(0);
                    if (carStatus.getOnline() == 1) {
                        carGroup.setOnlineCount(1);
                    } else {
                        carGroup.setOfflineCount(1);
                    }
                } else {
                    carGroup.setOfflineCount(1);
                }
            }
            if (MachineTypeConstant.PET_TYPES.contains(treeCar.getMachineType())) {
                treeCar.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
            } else {
                treeCar.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
            }
            carGroups.add(carGroup);
        }
        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(carGroups);
        return carGroups;
    }


    /**
     * 查询视频设备列表
     *
     * @param req
     * @param user
     * @return 视频设备列表
     */
    @Override
    public List<CarGroupDto> queryVideoCarGroupAndStatus(VideoCarGroupStructBo req, TokenUser user) {
        req.setUserId(user.getUserId());
        req.setUserType(user.getUserType());
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        Integer objectType = objectDto.getObjectType();
        Long objectId = Objects.isNull(req.getTargetEntId())?objectDto.getObjectId():req.getTargetEntId();
        String lang = user.getLang();
        //是否为获取下级- 单车用户除外
        if (req.getSubFlag() != null && req.getSubFlag() && !user.getUserType().equals(UserConstant.USER_TYPE_CAR)) {
            JsonResult<RemoteEnterpriseTreeResDto> deviceCount = enterpriseService.getDeviceCount(objectId);
            //旗下总设备数量 大于3000则不展示
            Integer allCount = deviceCount.getData().getAllDeviceCount();
            if (allCount == 0) {
                return Collections.emptyList();
            }
            if (allCount > MAX_QUERY_SUB_COUNT) {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            }
            req.setAllCount(allCount);
        }
        Integer userType = req.getUserType();
        Long userId = req.getUserId();
        Integer mapType = Objects.isNull(req.getMapType())?MapConstant.MAP_BAIDU:req.getMapType();
        //单车用户
        if (userType.equals(UserConstant.USER_TYPE_CAR)) {
            return getCarGroupsByAccountCar(userId, mapType);
        }
        //获取所有车辆 （含下级）
        if (req.getSubFlag() != null && req.getSubFlag()) {
            return getVideoCarGroupsBySub(req);
        }
        /**权限判断*/
//        if (targetUserId != null && !userId.equals(targetUserId)) {
//            treeService.groupAuthCheck(userId, targetUserId);
//        } else {
//            targetUserId = userId;
//        }
        List<CarGroupDto> carGroups = carGroupService.getByObjectId(objectId,objectType,lang);
        /**统计分组内车辆总数、在线数、离线数、未激活数*/
        Boolean statusFlag = req.getStatusFlag();
        Integer orderType = req.getOrderType();
        Set<Long> groups = new HashSet<>();
        //不传分组则默认所有分组
        if (CollectionUtils.isEmpty(req.getGroupIds())) {
            carGroups.forEach(carGroup -> groups.add(carGroup.getCarGroupId()));
        } else {
            req.getGroupIds().forEach(id -> groups.add(id));
        }
        Map<Long, Long> filterCarGroup = new HashMap<>();
        if (req.getCarId() != null) {
            CarDto carDto = carService.getByCarId(req.getCarId());
            if (carDto != null) {
                Long carGroupId = carDto.getCarGroupId() == null ? 0L : carDto.getCarGroupId();
                groups.add(carGroupId);
                filterCarGroup.put(carGroupId, req.getCarId());
            }
        }
        for (CarGroupDto cg : carGroups) {
            Long groupId = cg.getCarGroupId();
            if (statusFlag != null && !statusFlag) {
                continue;
            }
            if (!groups.contains(groupId)) {
                continue;
            }
            /**查询车辆信息和最后状态*/
            List<TreeCar> treeCars;
            List<TreeCar> treeCars2 = new ArrayList<>();
            int n = 0;
            //从redis获取最后位置信息
            List<TreeCar> cars = getVideoCarAndStatusByGroupId(groupId,mapType,req.getName(),objectId,objectType);
            treeCars = groupCarsFilter(cars, filterCarGroup.getOrDefault(groupId, null));
            //统计数量
            extracted(cg, treeCars);
            //默认速度排序
            if (orderType == null || orderType == 0) {
                Collections.sort(treeCars);
                Collections.reverse(treeCars);
            }
            if (orderType != null && orderType.intValue() == 1) {
                Map<Object, List<TreeCar>> carMapmap = treeCars.stream().collect(Collectors.groupingBy(TreeCar::getStatus));
                for (Map.Entry<Object, List<TreeCar>> entry : carMapmap.entrySet()) {
                    Collections.sort(entry.getValue(), new Comparator<TreeCar>() {
                        @Override
                        public int compare(TreeCar o1, TreeCar o2) {
                            Collator c = Collator.getInstance(Locale.CHINA);
                            return c.compare(o1.getMachineName(), o2.getMachineName());
                        }
                    });
                    treeCars2.addAll(entry.getValue());
                }
                n = 1;
            }
            fillTreeCarMachineChannelInfoV2(treeCars);
            if (n == 1) {
                Collections.sort(treeCars2, (o1, o2) -> o2.getStatus().compareTo(o1.getStatus()));
                cg.setCars(treeCars2);
            } else {
                cg.setCars(treeCars);
            }
        }
        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(carGroups);
        return carGroups;
    }

    /**
     * 获取 自身及下级的设备信息及状态, （含下级总数默认为： 00）
     * 用于查询视频设备接口
     *
     * @author LJY
     * @Date: 2022/10/25
     */
    private List<CarGroupDto> getVideoCarGroupsBySub(VideoCarGroupStructBo carGroupStruct) {
        Long userId = carGroupStruct.getUserId();
//        Long targetUserId = carGroupStruct.getTargetUserId();
        /**权限判断*/
//        if (!userId.equals(targetUserId)) {
//            treeService.groupAuthCheck(userId, targetUserId);
//            userId = targetUserId;
//        }
        /**查询车辆信息和最后状态*/
        //获取已激活的设备
        List<TreeCar> treeCars;
        //限制在3000内
        Integer limitSize = carGroupStruct.getAllCount() == null ? MAX_QUERY_SUB_COUNT : (carGroupStruct.getAllCount() > MAX_QUERY_SUB_COUNT ? MAX_QUERY_SUB_COUNT : carGroupStruct.getAllCount());
        if (userId == 1) {
            treeCars = carService.getTopVideoCarByMap(limitSize, carGroupStruct.getName());
        } else {
            treeCars = carService.getVideoCarsWithSub(userId,carGroupStruct.getName());
        }
        CarGroupDto carGroup = new CarGroupDto(0, 0, 0, 0);
        carGroup.setCarGroupId(-1L);
        carGroup.setName("sub group");
        if (treeCars.size() == 0) {
            return Lists.newArrayList(carGroup);
        }
        Integer onlineCount = 0;
        Integer offlineCount = 0;
        Integer notActiveCount = 0;
        /**默认分组车辆状态*/
        List<Long> carIds = new ArrayList<>();
        treeCars.forEach(treeCar -> carIds.add(treeCar.getCarId()));
        /**解析是否是无线*/
        List<MachineType> machineTypes = machineTypeService.getAllByUserBuzType();
        Map<Integer, MachineType> machineTypeMap = new HashMap<>((int) (machineTypes.size() / 0.75) + 1);
        machineTypes.forEach(m -> machineTypeMap.put(m.getMachineTypeId(), m));
        Map<Long, String> carIdImeiMap = new HashMap<>((int) (0.75 / treeCars.size()) + 1);
        //查询激活设备的在线状态
        List<Long> activeCarIds = new ArrayList<>();
        for (TreeCar tc : treeCars) {
            if (tc.getActiveTime() == null) {
                notActiveCount++;
                continue;
            }
            carIdImeiMap.put(tc.getCarId(), tc.getImei());
        }
        //最后状态
        List<CarStatusDto> carStatuses = carStatusService.getStatusByMap(carIdImeiMap, carGroupStruct.getMapType());
        Map<Long, CarStatusDto> carStatusMap = new HashMap<>((int) (activeCarIds.size() / 0.75) + 1);
        for (CarStatusDto cs : carStatuses) {
            //redis 上 1为在线 0为离线
            if (cs.getOnline() == 1) {
                onlineCount++;
            } else {
                offlineCount++;
            }
            carStatusMap.put(cs.getCarId(), cs);
        }
        for (TreeCar treeCar : treeCars) {
            MachineType m = machineTypeMap.get(treeCar.getMachineType());
            if (m != null) {
                treeCar.setWireless(m.getWireless());
            }
            /**设置最后状态*/
            treeCar.setCarStatus(carStatusMap.get(treeCar.getCarId()));
        }
        //添加量
        //默认速度排序
        Integer orderType = carGroupStruct.getOrderType();
        if (orderType == null) {
            Collections.sort(treeCars);
            Collections.reverse(treeCars);
        } else if (orderType.intValue() == 1) {
            Collections.sort(treeCars, Comparator.comparing(TreeCar::getMachineName));
        }
        fillTreeCarMachineChannelInfo(treeCars);
        carGroup.setOfflineCount(offlineCount);
        carGroup.setOnlineCount(onlineCount);
        carGroup.setNotActiveCount(notActiveCount);
        carGroup.setAllCount(offlineCount + onlineCount + notActiveCount);
        carGroup.setCars(treeCars);
        ArrayList<CarGroupDto> carGroups = Lists.newArrayList(carGroup);
        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(carGroups);
//		System.out.println("获取所有的总耗时：  " + (System.currentTimeMillis() - initTime));
        return carGroups;
    }

    /**
     * 根据用户id和分组id查询车辆信息和状态
     * 查询视频设备接口用
     *
     * @param carGroupId
     * @param mapType
     * @return
     */
    private List<TreeCar> getVideoCarAndStatusByGroupId(Long carGroupId, Integer mapType, String name, Long objectId, Integer objectType) {
        List<TreeCar> treeCars = carService.getTreeVideoCarByObjectTypeAndGroupId(carGroupId,name, objectId, objectType);
        if (CollectionUtils.isNotEmpty(treeCars)) {
            /**默认分组车辆状态*/
            List<Long> carIds = treeCars.stream().map(TreeCar::getCarId).collect(Collectors.toList());
            /**解析是否是无线*/
            Map<Integer, MachineType> machineTypeMap = machineTypeService.getAllMap();
            //查询激活设备的在线状态
            List<Long> activeCarIds = treeCars.stream().filter(car->Objects.nonNull(car.getActiveTime())).map(TreeCar::getCarId).collect(Collectors.toList());
            List<CarStatusDto> carStatuses = carStatusService.getStatusByCarIds(activeCarIds, mapType);
            Map<Long, CarStatusDto> carStatusMap = new HashMap<>();
            for (CarStatusDto cs : carStatuses) {
                carStatusMap.put(cs.getCarId(), cs);
            }
            //拼装数据
            for (TreeCar treeCar : treeCars) {
                MachineType m = machineTypeMap.get(treeCar.getMachineType());
                if (m != null) {
                    treeCar.setWireless(m.getWireless());
                }
                /**设置最后状态*/
                CarStatusDto cs = carStatusMap.get(treeCar.getCarId());
                if (cs != null) {
                    treeCar.setCarStatus(cs);
                }
            }
            /**排序*/
            Collections.sort(treeCars);
            /**逆序*/
            Collections.reverse(treeCars);
        }
        return treeCars;
    }

    @Override
    public UserVo getCarStatusCount(RemoteUser user, Boolean includeSubFlag, Long targetUserId) {
        UserVo userVo = new UserVo();
        BeanUtils.copyProperties(user, userVo);
        Long userId = user.getUserId();
        //增加默认包含下级
        includeSubFlag = Optional.ofNullable(includeSubFlag).orElse(true);
        String subFlagStrVal = includeSubFlag ? RedisConstant.CAR_STAT_SUB_FLAG_YES : RedisConstant.CAR_STAT_SUB_FLAG_NO;
        //有缓存则直接用缓存X
        String carStatCache = redisService.get(RedisUtil.getCarStatKey(userId), subFlagStrVal);
        if (StringUtil.isNotBlank(carStatCache)) {
            BeanUtils.copyProperties(JSONObject.parseObject(carStatCache, CarStat.class), userVo);
            return userVo;
        }
        int allCount = 0;
        int underCount = 0;
        int notActiveCount = 0;
        int onlineCount = 0;
        int offlineCount = 0;
        int expireCount = 0;
        boolean carAccountFlag = Objects.equals(user.getUserType(), UserConstant.USER_TYPE_CAR);
        //单车用户
        if (carAccountFlag) {
            CarDto car = carService.getByCarId(user.getUserId());
            allCount = 1;
            if (car.getActiveTime() == null) {
                notActiveCount = 1;
            } else {
                offlineCount = 1;
                String onlineString = redisService.get(RedisUtil.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_ONLINE);
                if (StringUtil.isNotBlank(onlineString) && Objects.equals(Integer.parseInt(onlineString), 1)) {
                    onlineCount = 1;
                    offlineCount = 0;
                }
            }
        }
        //非单车用户，包含子用户  //先优化这里吧,代码我也是服了   //+1  //别骂啦我优化了
        if (!carAccountFlag && includeSubFlag) {
            EnterpriseDto baseEntById = enterpriseService.getBaseEntById(user.getEntId());
            List<CarDto> carDtoList = carService.getBySubFlag(user.getEntId(), 1, baseEntById.getParentLink());
            allCount = carDtoList.size();
            underCount = carDtoList.stream().filter(carDto -> carDto.getEntId().equals(user.getEntId())).collect(Collectors.toList()).size();
            notActiveCount = carDtoList.stream().filter(carDto -> Objects.isNull(carDto.getActiveTime())).collect(Collectors.toList()).size();
            onlineCount = carDao.getEnterpriseOnlineCount(baseEntById.getParentLink());
//            notActiveCount = carDao.notActiveCount(user.getEntId());
            //过期数量
//            expireCount = carDao.getExpireCarCountByEntId(user.getEntId(), true);
            expireCount = carDtoList.stream().filter(carDto -> carDto.getServiceState() == 1 || carDto.getServiceState() == 2).collect(Collectors.toList()).size();
            offlineCount = allCount - notActiveCount - onlineCount;
        }
        //非单车用户，不含子用户
        if (!carAccountFlag && !includeSubFlag) {
            List<CarDto> carDtoList = carService.getBySubFlag(user.getEntId(), 0, null);
            allCount = carDtoList.size();
            underCount = carDtoList.size();
            notActiveCount = carDtoList.stream().filter(carDto -> Objects.isNull(carDto.getActiveTime())).collect(Collectors.toList()).size();
            onlineCount = carDao.getOnlineCountByEntId(user.getEntId());
            offlineCount = allCount - notActiveCount - onlineCount;
            expireCount = carDtoList.stream().filter(carDto -> carDto.getServiceState() == 1 || carDto.getServiceState() == 2).collect(Collectors.toList()).size();
        }
        CarStat carStat = new CarStat();
        carStat.setAllCount(allCount);
        carStat.setUnderCount(underCount);
        carStat.setOnlineCount(onlineCount);
        carStat.setOfflineCount(offlineCount);
        carStat.setNotActiveCount(notActiveCount);
        carStat.setExpireCount(expireCount);
        //数量较大的用缓存存储并定时刷新
        if (allCount > MAX_STA_COUNT) {
            redisService.set(RedisUtil.getCarStatKey(userId), subFlagStrVal, JSONObject.toJSONString(carStat));
        }
        BeanUtils.copyProperties(carStat, userVo);
        return userVo;
    }

    @Override
    public JsonResult<List<StaticStatisticsVo>> getStaticCarTimeList(StaticStatisticsDto reqDto,String lang) throws ParseException {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        long entId = reqDto.getEntId();
        Integer time = Objects.nonNull(reqDto.getTimeInterval())?reqDto.getTimeInterval():reqDto.getTime();
        Integer flag = reqDto.getFlag();
        Boolean subFlag = reqDto.getSubFlag();
        Integer mapType = reqDto.getMapType() == null?MapConstant.MAP_BAIDU:reqDto.getMapType();
        boolean sub = Objects.nonNull(subFlag)?subFlag:false;
        //查询激活设备的在线状态
        List<CarDto> activeCarIds = null;
        if (UserUtils.singleDevice(tokenUser)) {
            CarDto carDto = carService.getByCarId(tokenUser.getUserId());
            if (Objects.nonNull(carDto.getActiveTime())) {
                activeCarIds = Collections.singletonList(carDto);
            }
        } else {
            activeCarIds = getActiveDeviceByEntId(entId,sub, SaasFunctionIdConstant.SAAS_FUNCTION_STAY_STATISTICS);
        }
        List<StaticStatisticsVo> list = getCarStaticStatus(activeCarIds,time,flag,mapType,lang);
        if (CollectionUtils.isEmpty(list)){
            return JsonResponseUtil.succ(Collections.emptyList(), 0, reqDto.getPageIndex(), reqDto.getPageSize());
        }
        //先对list进行 排序  再 根据页码和页大小  截取数据
        Collections.sort(list);
        if (reqDto.getExportFlag() != null && reqDto.getExportFlag().equals(1)){
            //导出不分页
            parseStaticList(list);
            return JsonResponseUtil.succ(list,list.size());
        }
        Integer page = reqDto.getPageIndex();
        Integer pageSize = reqDto.getPageSize();
        int offset = pageSize * (page - 1);
        int size = list.size();
        if (offset >= size){
            return JsonResponseUtil.succ();
        }
        //截取
        List<StaticStatisticsVo> statisticsVoList = list.subList(offset, Math.min(pageSize * page, size));
        parseStaticList(statisticsVoList);
        String entName = UserUtils.singleDevice(tokenUser)?
                tokenUser.getUserName():
                userService.getEnterpriseById(entId).getEntName();
        final String finalEntName = entName;
        statisticsVoList.forEach(vo->vo.setName(finalEntName));
        return JsonResponseUtil.succ(statisticsVoList,list.size());
    }


    private List<CarDto> getActiveDeviceByEntId(Long entId, boolean sub, long functionId) {
        List<com.swd.ljdw.api.pojo.location.third.CarDto> carDtoList = carFuntionService.listCarByVersionByMachineTypes(functionId, entId, sub ? 1 : 0, null, true, null, null, null, null);
//        List<Long>entIds = new ArrayList<>();
//        if(sub){
//            entIds = enterpriseService.queryChildrenIdsByEntId(entId, true);
//        }else{
//            entIds.add(entId);
//        }
//        List<CarDto> carDtos = carService.queryActiveCarsByEntIds(entIds);
//        // 校验版本
//        Set<Long> validCarIds = new HashSet<>(carFunctionService.filterCarVersion(new RemoteValidCarVersionReqDto(carDtos.stream().map(CarDto::getCarId).collect(Collectors.toList()), functionId)));
//        if (CollectionUtils.isEmpty(validCarIds)){
//            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT);
//        }
//        return carDtos.stream().filter(car->validCarIds.contains(car.getCarId())).collect(Collectors.toList());
        return cn.hutool.core.bean.BeanUtil.copyToList(carDtoList, CarDto.class);
    }

    private List<StaticStatisticsVo> getCarStaticStatus(List<CarDto> cars,Integer time,Integer flag, Integer mapType,String lang) throws ParseException {
        List<StaticStatisticsVo> statisticsVoList = new ArrayList<>();
        /**哈希id*/
        List<String> hashIds = cars.stream().map(car->RedisUtil.getTerHashId(car.getImei())).collect(Collectors.toList());
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_STOP);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.REDIS_TER_GATE_QUEUE);
        fieldList.add(RedisConstant.TIME_ACC_CHANGE);
        fieldList.add(RedisConstant.REDIS_TER_RUN);
        fieldList.add(RedisConstant.REDIS_TER_VIN);
        fieldList.add(RedisConstant.STEP_NUMBER);
        fieldList.add(RedisConstant.SCENE_TYPE);
        Map<String, Map<String, String>> result = new HashMap<>();
        int batchSize = 100;
        int totalSize = hashIds.size();
        int batch = (int) Math.ceil(totalSize * 1D / batchSize);
        for (int i = 0; i < batch; i++) {
            int startIndex = i * batchSize;
            int endIndex = (i + 1) * batchSize;
            if (endIndex > (totalSize - 1)) {
                endIndex = totalSize - 1;
            }
            result.putAll(redisService.getByHashIdsSlave(hashIds.subList(startIndex, endIndex + 1), fieldList));
        }
        if (result == null || result.size() == 0) {
            return statisticsVoList;
        }
        for (CarDto c : cars) {
            StaticStatisticsVo statisticsVo = new StaticStatisticsVo();
            statisticsVo.setCarId(c.getCarId());
            statisticsVo.setEntId(c.getEntId());
            String imei = c.getImei();
            Long carId = c.getCarId();
            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
            if (dataMap == null) {
                log.warn("redis无车辆信息数据carId=" + carId);
                continue;
            }
            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
            String stopTimeString = dataMap.get(RedisConstant.REDIS_TER_STOP);
            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            String typeString = dataMap.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = dataMap.get(RedisConstant.REDIS_TER_ONLINE);
            String gateString = dataMap.get(RedisConstant.REDIS_TER_GATE_QUEUE);
            String accChange = dataMap.get(RedisConstant.TIME_ACC_CHANGE);
            String isRun = dataMap.get(RedisConstant.REDIS_TER_RUN);
            String vinString = dataMap.get(RedisConstant.REDIS_TER_VIN);
            String stepNumber = dataMap.get(RedisConstant.STEP_NUMBER);
            String sceneType = dataMap.get(RedisConstant.SCENE_TYPE);
            Position position = null;
            boolean positiontStringBlank = StringUtil.isBlank(positionString) || positionString.equalsIgnoreCase("null");
            boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || heartTimeString.equalsIgnoreCase("null");
            //未激活设备
            if (positiontStringBlank && heartTimeStringBlank) {
                continue;
            }
            //无定位数据，有心跳，构造定位数据
            if (positiontStringBlank && !heartTimeStringBlank) {
                //没有定位数据，但有激活时间，构造默认定位数据
                position = new Position();
                position.setPointType(0);
                position.setLon(0.0D);
                position.setLat(0.0D);
                position.setSpeed(0);
                position.setDir(0);
                position.setPointDt(heartTimeString);
                position.setStatus(":");
                position.setAlarm(":");
                position.setExData("");
                position.setRemark("");
            }
            //有定位，无心跳，异常数据
            if (!positiontStringBlank && heartTimeStringBlank) {
                log.warn("redis有定位，无心跳，异常数据，carId=" + carId);
                continue;
            }
            //有定位,有心跳
            if (!positiontStringBlank && !heartTimeStringBlank) {
                position = JSONObject.parseObject(positionString, Position.class);
            }
            if (position == null) {
                log.warn("redis查询定位数据异常，carId=" + carId);
                continue;
            }
            //开始校验
            String stopTime = "";
            //看看有没有大于
            if (!StringUtil.isEmpty(stopTimeString)) {
                stopTime = stopTimeString;
            }else {
                //静止没有的话拿定位时间
                stopTime = formatPointDt(position.getPointDt());
            }
            if (StringUtil.isEmpty(stopTime)){
                continue;
            }
            //静止时间
            long l = Long.parseLong(stopTime);
            String staticTime = DateTimeUtil.getNowTime(l);

            //获得当前时间  减去  用户想要查询的区间
            String nowTime = DateTimeUtil.getNowTime();
            String reduceTime = DateTimeUtil.add(nowTime, time, flag);
            //静止时间  比  当前时间-减去 time
            if (staticTime.compareTo(reduceTime) > 0) {
                //时间晚于给定的日期  不做处理
                continue;
            }
            //拿到静止时间
            statisticsVo.setStaticStartTime(staticTime);
            String datePoor = DateTimeUtil.getDatePoor(DateTimeUtil.parseString(staticTime), DateTimeUtil.parseString(nowTime),lang);
            statisticsVo.setStaticDuration(datePoor);
            statisticsVo.setStaticTime(l);
            /**校准*/
            calibrateService.calPosition(position, mapType);
            statisticsVo.setLat(position.getLat());
            statisticsVo.setLon(position.getLon());
            statisticsVo.setSpeed(position.getSpeed());
            statisticsVo.setImei(imei);
            statisticsVo.setMachineName(c.getMachineName());
            statisticsVo.setMachineType(c.getMachineType());
            String exData = position.getExData();
            //新网关的exData字段中不存在st， 给拼接上
            if (StringUtil.isNotBlank(accChange) && accChange.contains(",")) {
                String[] accArry = accChange.split(",");
                statisticsVo.setAccStatus(Integer.parseInt(accArry[1]));
                if ("1".equals(onlineString)) {
                        /*User user = (User) SecurityUtils.getSubject().getPrincipal();
						int seconds = DateTimeUtil.getSeconds(accArry[0], DateTimeUtil.getUTCNowTime());
						String accDuration=TimeUtil.getDateTimeString(seconds, user.getLang());*/
                    long number = DateTimeUtil.StringToNumber(accArry[0]);
                    statisticsVo.setAccTime(number);
                }
                //0表示acc 关，1表示acc开速度为0, 2表示acc开速度不为0
                exData = exData + ";st=" + DateTimeUtil.StringToNumber(accArry[0]) / 1000;
                // 获取怠速开关
                boolean idleOpen = false;
                String alarmSwitchStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);
                if (StringUtil.isNotEmpty(alarmSwitchStr)) {
                    List<CarAlarmSwitch> carAlarmSwitches = JSONArray.parseArray(alarmSwitchStr, CarAlarmSwitch.class);
                    for (CarAlarmSwitch carAlarmSwitch : carAlarmSwitches) {
                        if (carAlarmSwitch.getType().equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN)) {
                            idleOpen = carAlarmSwitch.getIsOpen();
                        }
                    }
                }
                // 怠速状态显示
                // 1.怠速开关开启； 2. 静止且ACC状态为开；3.定位状态不是未定位 4.超过3分钟
                if (idleOpen
                        && "1".equals(accArry[1])
                        && statisticsVo.getSpeed() == 0
                        && !PointTypeEnum.UKNOW.getCode().equals(position.getPointType())) {
                    Long idleTime = DateTimeUtil.StringToNumber(accArry[0]) < statisticsVo.getStaticTime()
                            ? statisticsVo.getStaticTime()
                            : DateTimeUtil.StringToNumber(accArry[0]);
                    //怠速超过3分钟才算
                    if (System.currentTimeMillis() - idleTime > 3 * 60 * 1000) {
                        exData += ";idleTime=" + idleTime;
                    }
                }
            }
            statisticsVo.setExData(exData);
            statisticsVo.setActiveTime(c.getActiveTime());
            statisticsVo.setOnline(0);
            statisticsVo.setHeartTime(Long.parseLong(heartTimeString));
            statisticsVo.setUserId(c.getUserId());
            /**默认是有线*/
            boolean wireless = false;
            if (typeString != null) {
                wireless = CarUtils.checkWireless(typeString);
            }
            /**无线设备就是30分钟，有线设备就是10分钟*/
            Integer online = wireless?CarUtils.getWirelessOnlineStatus(statisticsVo.getHeartTime()):
                    CarUtils.getWireOnlineStatus(statisticsVo.getHeartTime());
            statisticsVo.setOnline(online);
            if (StringUtil.isNotBlank(onlineString)) {
                statisticsVo.setOnline(Integer.valueOf(onlineString));
            }
            //差一个归属客户  截取十五条数据后再去查库
            //判断条件  设备的速度为0  判断为静止
            if (statisticsVo != null && statisticsVo.getSpeed() != null  && statisticsVo.getOnline() == 1 && statisticsVo.getSpeed().equals(0)){
                statisticsVoList.add(statisticsVo);
            }
        }
        return statisticsVoList;

    }

    private String formatPointDt(String pointDt) throws ParseException {
        // 可能为yyyy-MM-dd HH:mm:ss格式，转成时间戳
        if (DateTimeUtil.isValidDate(pointDt)) {
            return String.valueOf(DateTimeUtil.parseString(pointDt).getTime());
        }
        return pointDt;
    }

    private void parseStaticList(List<StaticStatisticsVo> statisticsVoList){
        List<String> imeiList = statisticsVoList.stream()
                .filter(vo->Objects.nonNull(vo.getImei()))
                .map(StaticStatisticsVo::getImei)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(imeiList)){
            return;
        }
        List<CarDto> carDtoList = carService.getByImeis(imeiList);
        if (CollectionUtils.isEmpty(carDtoList)){
            return;
        }
        Set<Long> entIdSet = carDtoList.stream()
                .filter(dto -> Objects.nonNull(dto.getEntId()))
                .map(CarDto::getEntId)
                .collect(Collectors.toSet());

        if (CollectionUtils.isEmpty(entIdSet)){
            return;
        }
        List<RemoteEnterpriseDto> enterpriseDtos = enterpriseService.getEnterpriseByEntIdList(new ArrayList<>(entIdSet));
        if (CollectionUtils.isEmpty(enterpriseDtos)){
            return;
        }
        Map<Long, RemoteEnterpriseDto> entMap = enterpriseDtos.stream()
                .collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, Function.identity()));
//        List<UserDto> byUserIdBatch = userService.getByUserIdBatch(userIdList);
        for (StaticStatisticsVo statisticsVo : statisticsVoList){
            RemoteEnterpriseDto enterpriseDto = entMap.get(statisticsVo.getEntId());
            statisticsVo.setParentName(Objects.nonNull(enterpriseDto)?enterpriseDto.getEntName():"");
            statisticsVo.setName(Objects.nonNull(enterpriseDto)?enterpriseDto.getEntName():"");
        }

    }

    @Override
    public List<MonitorCarGroupVo> getMonitorCarGroupsV2(MonitorCarGroupDto reqDto, TokenUser user) {
        Long objectId = -1L;
        Integer objectType = -1;
        Integer deviceType = reqDto.getDeviceType();
        if (Objects.isNull(reqDto.getEntId())){
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            objectId = objectDto.getObjectId();
            objectType = objectDto.getObjectType();
        } else {
            objectId = reqDto.getEntId();
            objectType = ObjectTypeEnum.ORGANIZATION.getType();
        }
        Integer subFlag = Optional.ofNullable(reqDto.getSubFlag()).orElse(YesOrNoConstant.NO);
        // 包含下级的所有车辆
        if (Objects.equals(subFlag, YesOrNoConstant.YES)) {
            return getMonitorCarsGroupsByAccountUserIncludeSub(user, Objects.isNull(reqDto.getEntId()) ? user.getEntId() : reqDto.getEntId(), deviceType);
        }
        // 其他类型用户
        return getMonitorCarGroupsByObjectId(objectId, objectType, user.getLang(),deviceType);
    }


    private List<MonitorCarGroupVo> getMonitorCarsGroupsByAccountUserIncludeSub(TokenUser user, Long entId, Integer deviceType) {
        List<MonitorCarGroupVo> carGroupVoList = new ArrayList<>();
//        List<Long> allChildEntIds = userService.getEntIdListByEmployee(user, entId);
        EnterpriseDto baseEntById = enterpriseService.getBaseEntById(entId);
        String parentLink = baseEntById.getParentLink();
//        List<String> childIdString = allChildId.stream().map(val -> RedisConstant.MONITOR_GROUP_USER + val).collect(Collectors.toList());
//        Map<String, String> redisVal = redisService.getPipeline(childIdString);
        // 统计 allCount
        CompletableFuture<Integer> allCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.countAllV2ByParentLink(parentLink, deviceType), monitorThreadPool);

        CompletableFuture<Integer> onlineCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.countAllOnlineByParentLink(parentLink, deviceType), monitorThreadPool);

        CompletableFuture<Integer> notActiveCountFuture = CompletableFuture.supplyAsync(
                () -> carDao.countAllNotActiveByParentLink(parentLink, deviceType), monitorThreadPool);

        // 2. 等待所有任务完成（带超时）
        CompletableFuture<Void> allSteps = CompletableFuture.allOf(
                allCountFuture,
                onlineCountFuture,
                notActiveCountFuture
        );
        try {
            allSteps.get(3, TimeUnit.SECONDS); // 总等待时间不超过 3 秒
        } catch (Exception e) {
            log.warn("getMonitorCarsGroupsByAccountUserIncludeSub 执行超时或出错", e);
        }
        int allCount = allCountFuture.exceptionally(ex -> 0).join();
        int onlineCount = onlineCountFuture.exceptionally(ex -> 0).join();
        int notActiveCount = notActiveCountFuture.exceptionally(ex -> 0).join();
        // 统计 offlineCount = allCount - onlineCount -  notActiveCount 包含离线和过期的
        int offlineCount = allCount  - onlineCount - notActiveCount;;
//        for (Long childEntId : allChildEntIds) {
//            List<MonitorCarGroupVo> carGroupVos = this.getMonitorCarGroupsByAccountUser(user, childEntId, deviceType);
//            for (MonitorCarGroupVo carGroupVo : carGroupVos) {
//                allCount += carGroupVo.getAllCount();
//                onlineCount += carGroupVo.getOnlineCount();
//                offlineCount += carGroupVo.getOfflineCount();
//                notActiveCount += carGroupVo.getNotActiveCount();
//            }
//        }
//        String translate = languageTransService.translateWithDefaultValue(ParameterTranslate.TRANS_TYPE,ParameterTranslate.DEFAULT_GROUP.getTransCode(), user.getLang(), "默认分组");
        String translate = languageTransService.translateWithDefaultValue(ParameterTranslate.TRANS_TYPE,ParameterTranslate.DEFAULT_GROUP.getTransCode(),user.getLang(),"默认分组");
        MonitorCarGroupVo carGroupVo = new MonitorCarGroupVo(0L, entId, translate);
        //
        carGroupVo.setAllCount(allCount);
        carGroupVo.setOnlineCount(onlineCount);
        carGroupVo.setOfflineCount(offlineCount);
        carGroupVo.setNotActiveCount(notActiveCount);
        carGroupVoList.add(carGroupVo);
        return carGroupVoList;
    }

    private List<MonitorCarGroupVo> getMonitorCarGroupsByAccountUser(TokenUser user, Long entId, Integer deviceType) {
        List<MonitorCarGroupVo> carGroupVoList = new ArrayList<>();
        String key = RedisConstant.MONITOR_GROUP_USER + entId +":"+deviceType;
        String redisVal = redisService.get(key);
        if (StringUtil.isNotBlank(redisVal)) {
            return JSON.parseArray(redisVal, MonitorCarGroupVo.class);
        }
        List<CarGroupDto> carGroups = carGroupService.getCarGroupByEntId(entId, user.getLang());
        if (CollectionUtil.isEmpty(carGroups)){
            return carGroupVoList;
        }
        List<MonitorCarGroupVo> carGroupVos = BeanUtil.copyToList(carGroups, MonitorCarGroupVo.class);
        for (MonitorCarGroupVo carGroupVo : carGroupVos) {
            List<String> imeiList = carService.getImeiByEntIdAndGroupId(carGroupVo.getEntId(), carGroupVo.getCarGroupId());
            // 统计数量
            statisticsCarGroupCount(carGroupVo, imeiList);
            carGroupVoList.add(carGroupVo);
        }
        redisService.setNx(key, JSON.toJSONString(carGroupVoList), 5, TimeUnit.MINUTES);
        return carGroupVoList;
    }

    private List<MonitorCarGroupVo> getMonitorCarGroupsByObjectId(Long objectId, Integer objectType, String lang, Integer deviceType) {
        List<MonitorCarGroupVo> carGroupVoList = new ArrayList<>();
        Integer type = Objects.isNull(deviceType)?2:deviceType;
        String key = RedisConstant.MONITOR_GROUP_USER + objectId+":"+type;
        String redisVal = redisService.get(key);
        if (StringUtil.isNotBlank(redisVal)) {
            return JSON.parseArray(redisVal, MonitorCarGroupVo.class);
        }
        List<CarGroupDto> carGroups = carGroupService.getByObjectId(objectId,objectType, lang);
        if (CollectionUtil.isEmpty(carGroups)){
            return carGroupVoList;
        }
        List<MonitorCarGroupVo> carGroupVos = BeanUtil.copyToList(carGroups, MonitorCarGroupVo.class);
        List<Long> carGroupIds = carGroupVos.stream().map(MonitorCarGroupVo::getCarGroupId).collect(Collectors.toList());
        // 优化可以批量的方式
        Map<Long, List<String>> imeiListMap = carService.getImeiByObjectIdAndGroupIds(objectId,objectType,carGroupIds,deviceType);
        for (MonitorCarGroupVo carGroupVo : carGroupVos) {
//            List<String> imeiList = carService.getImeiByDeptIdAndGroupId(carGroupVo.getDeptId(), carGroupVo.getCarGroupId());
            List<String> imeiList = CollectionUtils.isEmpty(imeiListMap.get(carGroupVo.getCarGroupId()))?Collections.emptyList():imeiListMap.get(carGroupVo.getCarGroupId());
            // 统计数量
            statisticsCarGroupCount(carGroupVo, imeiList);
            carGroupVoList.add(carGroupVo);
        }
        redisService.setNx(key, JSON.toJSONString(carGroupVoList), 5, TimeUnit.MINUTES);
        return carGroupVoList;
    }

    /**
     * 设置相关统计数量
     * @param carGroupVo 车辆分组vo
     * @param imeiList imei列表
     */
    private void statisticsCarGroupCount(MonitorCarGroupVo carGroupVo, List<String> imeiList) {
        int onlineCount = 0;//在线数量
        int offlineCount = 0;//离线数量
        int notActiveCount = 0;//未激活数量

        List<String> hashIds = imeiList.stream().map(RedisUtil::getTerHashId).collect(Collectors.toList());
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.REDIS_TER_ALARM);
        Map<String, Map<String, String>> result = redisService.getByHashIdsSlave(hashIds, fieldList);
        for (String imei : imeiList) {
            Map<String, String> redisFieldValue = result.get(RedisUtil.getTerHashId(imei));
            if (Objects.isNull(redisFieldValue)) {
                notActiveCount++;
                continue;
            }
            String heartTimeString = redisFieldValue.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            if (StringUtils.isBlank(heartTimeString)) {
                notActiveCount++;
                continue;
            }
            String typeString = redisFieldValue.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = redisFieldValue.get(RedisConstant.REDIS_TER_ONLINE);
            String carAlarmSwitchesString = redisFieldValue.get(RedisConstant.REDIS_TER_ALARM);
            // 默认是有线
            boolean wireless = false;
            if (typeString != null) {
                wireless = CarUtils.checkWireless(typeString);
            }
            // 心跳时间
            long heartTime = Long.parseLong(heartTimeString);
            // 根据心跳包判断在线/离线：无线设备30分钟，有线设备10分钟
            int online = wireless?CarUtils.getWirelessOnlineStatus(heartTime):CarUtils.getWireOnlineStatus(heartTime);
            if (StringUtil.isNotBlank(onlineString)) {
                online = Integer.parseInt(onlineString);
            }
            // 部分设备自定义离线时长处理，通过预警开关控制
            int offLineSwitchValue = carStatusService.getOfflineAlarmSwitchValue(carAlarmSwitchesString);
            if (offLineSwitchValue > 0) {
                online = CarUtils.getCustomOnlineStatus(heartTime, offLineSwitchValue);
            }
            if (online == 1) {
                onlineCount++;
            } else {
                offlineCount++;
            }
        }
        carGroupVo.setOnlineCount(onlineCount);//设备在线数量
        carGroupVo.setOfflineCount(offlineCount);//设备离线数量
        carGroupVo.setNotActiveCount(notActiveCount);//设备未激活数量
        carGroupVo.setAllCount(imeiList.size());//设置总数量,应等于用户下所持有的设备总数
    }

    @Override
    public List<MonitorGroupVo> getMonitorCars(MonitorCarsDto monitorCarsDto, TokenUser user) {
        Integer deviceType = monitorCarsDto.getDeviceType();
        Long entId = UserUtils.singleDevice(user)?user.getUserId():Optional.ofNullable(monitorCarsDto.getTargetEntId()).orElse(user.getEntId());
        List<Long> carGroupIds = Objects.nonNull(monitorCarsDto.getCarGroupIds())?StringUtil.getLongList(monitorCarsDto.getCarGroupIds()):Lists.newArrayList();
        Integer mapType = Optional.ofNullable(monitorCarsDto.getMapType()).orElse(MapConstant.MAP_BAIDU);
        Integer orderType = monitorCarsDto.getOrderType();
        Long queryCarId = monitorCarsDto.getCarId();
        if (UserUtils.singleDevice(user)){
            queryCarId = user.getUserId();
        }
        Integer subFlag = Optional.ofNullable(monitorCarsDto.getSubFlag()).orElse(YesOrNoConstant.NO);
        Integer centerPointFlag = Optional.ofNullable(monitorCarsDto.getCenterPointFlag()).orElse(YesOrNoConstant.NO);
        Integer isQueryDeviceImage = Optional.ofNullable(monitorCarsDto.getIsQueryDeviceImage()).orElse(YesOrNoConstant.NO);
        // 包含下级的所有车辆
        if (Objects.equals(subFlag, YesOrNoConstant.YES)) {
            return getMonitorCarsByAccountUserIncludeSub(user, entId, mapType, orderType, centerPointFlag, deviceType, monitorCarsDto.getName());
        }
        List<CarGroupDto> carGroupDtoList = Lists.newArrayList();
        // 查询其他用户的设备时，需要去查目标用户的车辆分组id
        // 单设备用户的设备会根据queryCarId查出来，这里避免不在默认分组而展示多台单设备
        if (CollectionUtils.isEmpty(carGroupIds) && !UserUtils.singleDevice(user)) {
            carGroupDtoList = carGroupService.getAllCarGroupByEntId(entId, user.getLang());
            carGroupIds = carGroupDtoList.stream().map(CarGroupDto::getCarGroupId).collect(Collectors.toList());
        }
        // 处理搜索的车辆
        Map<Long, MonitorCarsVo> filterCarGroupMap = this.getMonitorCarGroupByCarId(queryCarId);
        if (CollUtil.isNotEmpty(filterCarGroupMap)) {
            for (Map.Entry<Long, MonitorCarsVo> map : filterCarGroupMap.entrySet()) {
                if (!carGroupIds.contains(map.getKey())) {
                    carGroupIds.add(map.getKey());
                }
            }
        }
        if (CollectionUtil.isNotEmpty(carGroupIds)){
            carGroupDtoList = carGroupService.getByCarGroupIdBatch(carGroupIds);
        }
        // 默认限制3000，国内在这儿链路下的限制1000
        int limitSize = MAX_QUERY_SUB_COUNT;
        if (Objects.equals(active, SysConstant.PROFILE_INTERNAL)) {
            Boolean isChildFlag = redisService.isMember(TreeCacheConstant.ALL_SUB + specialUserId, String.valueOf(entId));
            limitSize = isChildFlag?1000:limitSize;
        }
        // 当用户拥有设备数量超过3000台时，默认分组优先找已激活的
        Integer activeFlag = YesOrNoConstant.NO;
        String carStatString = redisService.get(RedisUtil.getCarStatKey(entId), RedisConstant.CAR_STAT_SUB_FLAG_NO);
        if (StringUtil.isNotBlank(carStatString)) {
            CarStat carStat = JSON.parseObject(carStatString, CarStat.class);
            if (Objects.nonNull(carStat.getAllCount()) && carStat.getAllCount() > MAX_QUERY_SUB_COUNT) {
                activeFlag = YesOrNoConstant.YES;
            }
        }
        List<MonitorGroupVo> groupVoList = new ArrayList<>();
        for (Long carGroupId : carGroupIds) {
            String name = "";
            if (Objects.equals(carGroupId, 0L)){
                name = languageTransService.translateWithDefaultValue(
                        ParameterTranslate.TRANS_TYPE,
                        ParameterTranslate.DEFAULT_GROUP.getTransCode(),
                        user.getLang(),
                        "default"
                );
            } else {
                name = carGroupDtoList.stream()
                        .filter(item -> carGroupId.equals(item.getCarGroupId()))
                        .map(CarGroupDto::getName)
                        .findFirst()
                        .orElse("");
            }
            MonitorGroupVo groupVo = new MonitorGroupVo(carGroupId);
            groupVo.setCarGroupName(name);
            List<MonitorCarsVo> monitorCarsVoList = new ArrayList<>();
            List<String> imeiList = new ArrayList<>();
            List<MonitorCar> monitorCarList;
            if (Objects.equals(carGroupId, 0L)) {
                monitorCarList = UserUtils.singleDevice(user)?
                        carService.getMonitorCarsByCarIds(Lists.newArrayList(user.getUserId()), 0L):
                        carService.getMonitorCarsByEntId(entId, carGroupId, activeFlag, limitSize, deviceType, monitorCarsDto.getName());
            } else {
                monitorCarList = UserUtils.singleDevice(user)?
                        carService.getMonitorCarsByCarIds(Lists.newArrayList(user.getUserId()), carGroupId):
                        carService.getMonitorCarsByEntId(entId, carGroupId, YesOrNoConstant.NO, limitSize, deviceType, monitorCarsDto.getName());
            }
            if (CollUtil.isEmpty(monitorCarList)) {
                groupVo.setMonitorCarsVoList(monitorCarsVoList);
                groupVoList.add(groupVo);
                continue;
            }
            for (MonitorCar car : monitorCarList) {
                MonitorCarsVo carsVo = BeanUtil.copyToEntity(car, MonitorCarsVo.class);
                imeiList.add(carsVo.getImei());
                setCatMachineTypeAscription(carsVo);
                // 更新车辆服务、激活状态
                setCarStatusExpireAndActive(carsVo, car);
                monitorCarsVoList.add(carsVo);
            }
            // 处理该分组内搜索的车辆
            MonitorCarsVo queryCarsVo = filterCarGroupMap.get(carGroupId);
            if (Objects.nonNull(queryCarsVo) && !imeiList.contains(queryCarsVo.getImei())) {
                imeiList.add(queryCarsVo.getImei());
                monitorCarsVoList.add(queryCarsVo);
            }
            // 查询车辆状态
            Map<String, MonitorStatusVo> monitorStatusVoMap = carStatusService.getMonitorStatus(imeiList, mapType);
            // 数量限制，并设置车辆状态
            monitorCarsVoList = groupCarsFilterCount(monitorCarsVoList, monitorStatusVoMap, queryCarsVo);
            // 默认速度排序
            if (orderType == null || orderType == 0) {
                Collections.sort(monitorCarsVoList);
                Collections.reverse(monitorCarsVoList);
            } else if (orderType == 1) {
                //名称排序
                monitorCarsVoList.sort(Comparator.comparing(MonitorCarsVo::getMachineName));
            }
            // 第一次请求，进行中心点筛选
            if (Objects.equals(centerPointFlag, YesOrNoConstant.YES)) {
                processCenterPoint(monitorCarsVoList);
            }
            fillMachineChannelInfoV2(monitorCarsVoList);

            groupVo.setMonitorCarsVoList(monitorCarsVoList);
            groupVoList.add(groupVo);
        }
        return groupVoList;
    }


    @Override
    public List<MonitorGroupVo> getMonitorCarsByObjectType(RemotGetCarsByObjectTypeReq req, TokenUser user) {
        Integer deviceType = req.getDeviceType();
        Long objectId = req.getObjectId();
        Integer objectType = req.getObjectType();
        List<Long> carGroupIds = Objects.nonNull(req.getCarGroupIds()) ?
                StringUtil.getLongList(req.getCarGroupIds()) : Collections.emptyList();
        Integer mapType = Optional.ofNullable(req.getMapType()).orElse(MapConstant.MAP_BAIDU);
        Integer orderType = req.getOrderType();
        Long queryCarId = req.getCarId();
        Integer subFlag = Optional.ofNullable(req.getSubFlag()).orElse(YesOrNoConstant.NO);
        Integer centerPointFlag = Optional.ofNullable(req.getCenterPointFlag()).orElse(YesOrNoConstant.NO);
        // 包含下级的所有车辆
        if (Objects.equals(subFlag, YesOrNoConstant.YES)) {
            Long entId = UserUtils.singleDevice(user)?
                    user.getUserId():
                    Optional.ofNullable(objectId).orElse(user.getEntId());
            return getMonitorCarsByAccountUserIncludeSub(user, entId, mapType, orderType, centerPointFlag, deviceType, null);
        }
        List<CarGroupDto> carGroupDtoList = Lists.newArrayList();
        // 查询其他用户的设备时，需要去查目标用户的车辆分组id
        if (CollectionUtils.isEmpty(carGroupIds)) {
            carGroupDtoList = carGroupService.getAllCarGroup(user);
            carGroupIds = carGroupDtoList.stream().map(CarGroupDto::getCarGroupId).collect(Collectors.toList());
        }
        // todo 这个参数queryCarId，好像没有地方用到，感觉可以去掉
        // 处理搜索的车辆
        Map<Long, MonitorCarsVo> filterCarGroupMap = this.getMonitorCarGroupByCarId(queryCarId);
        if (CollUtil.isNotEmpty(filterCarGroupMap)) {
            for (Map.Entry<Long, MonitorCarsVo> map : filterCarGroupMap.entrySet()) {
                if (!carGroupIds.contains(map.getKey())) {
                    carGroupIds.add(map.getKey());
                }
            }
        }
        if (CollectionUtil.isNotEmpty(carGroupIds)){
            carGroupDtoList = carGroupService.getByCarGroupIdBatch(carGroupIds);
        }
        // 默认限制3000，国内在这儿链路下的限制1000
        int limitSize = MAX_QUERY_SUB_COUNT;
        // 当用户拥有设备数量超过3000台时，默认分组优先找已激活的
        Integer activeFlag = YesOrNoConstant.NO;
        List<MonitorGroupVo> groupVoList = new ArrayList<>();
        for (Long carGroupId : carGroupIds) {
            String name = "";
            if (Objects.equals(carGroupId, 0L)){
                name = "default";
            } else {
                name = carGroupDtoList.stream().filter(item -> carGroupId.equals(item.getCarGroupId())).map(CarGroupDto::getName).findFirst().orElse("");
            }
            MonitorGroupVo groupVo = new MonitorGroupVo(carGroupId);
            groupVo.setCarGroupName(name);
            List<MonitorCarsVo> monitorCarsVoList = new ArrayList<>();
            List<String> imeiList = new ArrayList<>();
            String redisCarsVoList = redisService.get(RedisConstant.getCarIDAndTypeKey(objectId, objectType), String.valueOf(carGroupId));
            if (StringUtil.isNotBlank(redisCarsVoList)) {
                monitorCarsVoList = JSON.parseArray(redisCarsVoList, MonitorCarsVo.class);
                imeiList = monitorCarsVoList.stream().map(MonitorCarsVo::getImei).collect(Collectors.toList());
            } else {
                List<MonitorCar> monitorCarList;
                if (Objects.equals(carGroupId, 0L)) {
                    monitorCarList = carService.getMonitorCarsByObjectType(objectId, objectType, carGroupId, activeFlag, limitSize, deviceType);
                } else {
                    monitorCarList = carService.getMonitorCarsByObjectType(objectId, objectType, carGroupId, YesOrNoConstant.NO, limitSize, deviceType);
                }
                if (CollUtil.isEmpty(monitorCarList)) {
                    continue;
                }
                for (MonitorCar car : monitorCarList) {
                    MonitorCarsVo carsVo = BeanUtil.copyToEntity(car, MonitorCarsVo.class);
                    imeiList.add(carsVo.getImei());
                    // 更新车辆服务、激活状态
                    setCarStatusExpireAndActive(carsVo, car);
                    monitorCarsVoList.add(carsVo);
                }
                redisService.hSetNxTTL(RedisConstant.getCarIDAndTypeKey(objectId, objectType), String.valueOf(carGroupId), JSON.toJSONString(monitorCarsVoList), 5, TimeUnit.MINUTES);
            }
            // 处理该分组内搜索的车辆
            MonitorCarsVo queryCarsVo = filterCarGroupMap.get(carGroupId);
            if (Objects.nonNull(queryCarsVo) && !imeiList.contains(queryCarsVo.getImei())) {
                imeiList.add(queryCarsVo.getImei());
                monitorCarsVoList.add(queryCarsVo);
            }
            // 查询车辆状态
            Map<String, MonitorStatusVo> monitorStatusVoMap = carStatusService.getMonitorStatus(imeiList, mapType);
            // 数量限制，并设置车辆状态
            monitorCarsVoList = groupCarsFilterCount(monitorCarsVoList, monitorStatusVoMap, queryCarsVo);
            // 默认速度排序
            if (orderType == null || orderType == 0) {
                Collections.sort(monitorCarsVoList);
                Collections.reverse(monitorCarsVoList);
            } else if (orderType == 1) {
                monitorCarsVoList.sort(Comparator.comparing(MonitorCarsVo::getMachineName));
            }
            // 第一次请求，进行中心点筛选
            if (Objects.equals(centerPointFlag, YesOrNoConstant.YES)) {
                processCenterPoint(monitorCarsVoList);
            }
            groupVo.setMonitorCarsVoList(monitorCarsVoList);
            groupVoList.add(groupVo);
        }
        return groupVoList;
    }

    @Override
    public void fixCarGroupVoListData(List<TreeCar> cars) {
        if (CollUtil.isEmpty(cars)) {
            return;
        }
        // 将分组信息按5:1:1拆分
        int size = cars.size();
        int i = size / 7;
        for (int j = 0; j < cars.size(); j++) {
            TreeCar treeCar = cars.get(j);
            CarStatusDto carStatus = treeCar.getCarStatus();
            if (ObjectUtil.isEmpty(carStatus)) {
                continue;
            }
            if (j < size - i * 2) {
                // 运动中的设备
                if (carStatus.getSpeed() == 0 || carStatus.getOnline() == 0) {
                    int speed = RandomUtil.randomInt(20, 140);
                    carStatus.setSpeed(speed);
                    carStatus.setStaticTime(carStatus.getPointTime());
                    carStatus.setOnline(1);
                }
                // 运动状态accStatus必为1
                carStatus.setAccStatus(1);
                continue;
            }
            if (j < size - i) {
                // 静止中的设备
                carStatus.setSpeed(0);
                carStatus.setAccStatus(0);
                carStatus.setStaticTime(System.currentTimeMillis() - 161 * 60 * 1000); // 默认静止2小时41分钟
                carStatus.setOnline(1);
                continue;
            }
            // 离线设备
            carStatus.setSpeed(0);
            carStatus.setAccStatus(-1);
            carStatus.setStaticTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            carStatus.setHeartTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            carStatus.setPointTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            carStatus.setOnline(0);
        }
    }

    /**
     * 体验账号数量修复
     * @param monitorGroupVo
     */
    @Override
    public void fixCarGroupVoListCount(MonitorCarGroupVo monitorGroupVo) {
        int allCount = monitorGroupVo.getAllCount() - monitorGroupVo.getNotActiveCount();
        if (allCount > 6) {
            monitorGroupVo.setOnlineCount(allCount);
            monitorGroupVo.setOfflineCount(0);
        } else {
            int i = allCount / 6;
            monitorGroupVo.setOnlineCount(allCount - i);
            monitorGroupVo.setOfflineCount(i);
        }
    }

    @Override
    public void fixGroupVoListData(List<MonitorCarsVo> monitorCarsVoList) {
        if (CollUtil.isEmpty(monitorCarsVoList)) {
            return;
        }

        // 直属设备，全运动
        if (monitorCarsVoList.size() > 6) {
            monitorCarsVoList.forEach(v -> {
                MonitorStatusVo carStatus = v.getCarStatus();
                if (Objects.isNull(carStatus)) {
                    carStatus = new MonitorStatusVo();
                }
                if (Objects.isNull(carStatus.getSpeed()) || carStatus.getSpeed() == 0
                        || Objects.isNull(carStatus.getOnline()) || carStatus.getOnline() == 0) {
                    int speed = RandomUtil.randomInt(20, 140);
                    carStatus.setSpeed(speed);
                    carStatus.setAccStatus(1);
                    carStatus.setStaticTime(carStatus.getPointTime());
                    carStatus.setRunStatus(speed > 120 ? 3 : 2);
                    carStatus.setOnline(1);
                }
            });
            return;
        }

        // 将分组信息按4:1:1拆分
        int size = monitorCarsVoList.size();
        int i = size / 6;

        for (int j = 0; j < monitorCarsVoList.size(); j++) {
            MonitorCarsVo MonitorCarsVo = monitorCarsVoList.get(j);
            MonitorStatusVo monitorStatusVo = MonitorCarsVo.getCarStatus();
            if (ObjectUtil.isEmpty(monitorStatusVo)) {
                continue;
            }
            if (j < size - i * 2) {
                // 运动中的设备
                if (monitorStatusVo.getSpeed() == 0 || monitorStatusVo.getOnline() == 0) {
                    int speed = RandomUtil.randomInt(20, 140);
                    monitorStatusVo.setSpeed(speed);
                    monitorStatusVo.setAccStatus(1);
                    monitorStatusVo.setStaticTime(monitorStatusVo.getPointTime());
                    monitorStatusVo.setRunStatus(speed > 120 ? 3 : 2);
                    monitorStatusVo.setOnline(1);
                }
                continue;
            }
            if (j < size - i) {
                // 静止中的设备
                monitorStatusVo.setSpeed(0);
                monitorStatusVo.setAccStatus(0);
                monitorStatusVo.setStaticTime(System.currentTimeMillis() - 161 * 60 * 1000); // 默认静止2小时41分钟
                monitorStatusVo.setRunStatus(1);
                monitorStatusVo.setOnline(1);
                continue;
            }
            // 离线设备
            monitorStatusVo.setSpeed(0);
            monitorStatusVo.setAccStatus(-1);
            monitorStatusVo.setStaticTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            monitorStatusVo.setHeartTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            monitorStatusVo.setPointTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            monitorStatusVo.setRunStatus(1);
            monitorStatusVo.setOnline(0);
        }
    }

    @Override
    public RemoteMonitorCarsVo getMonitorCar(Long carId, TokenUser tokenUser, Integer isQueryDeviceImage) {
        List<String> imeiList = new ArrayList<>();
        List<MonitorCarsVo> monitorCarsVoList = new ArrayList<>();
        MonitorCar car = carService.getMonitorCarByCarId(carId);
        if (Objects.isNull(car)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        MonitorCarsVo carsVo = BeanUtil.copyToEntity(car, MonitorCarsVo.class);
        imeiList.add(carsVo.getImei());
        // 更新车辆服务、激活状态
        setCarStatusExpireAndActive(carsVo, car);
        monitorCarsVoList.add(carsVo);
        // 查询车辆状态
        Map<String, MonitorStatusVo> imeiMonitorStatusVoMap = carStatusService.getMonitorStatus(imeiList, MapConstant.MAP_BAIDU);
        // 数量限制，并设置车辆状态
        monitorCarsVoList = groupCarsFilterCount(monitorCarsVoList, imeiMonitorStatusVoMap, carsVo);
        if (CollectionUtils.isEmpty(monitorCarsVoList)){
            return null;
        }
        MonitorCarsVo monitorCarsVo = monitorCarsVoList.get(0);
        RemoteMonitorCarsVo remoteMonitorCarsVo = BeanUtil.copyToEntity(monitorCarsVo, RemoteMonitorCarsVo.class);
        if (Objects.nonNull(monitorCarsVo.getCarStatus())){
            remoteMonitorCarsVo.setCarStatus(BeanUtil.copyToEntity(monitorCarsVo.getCarStatus(), RemoteMonitorStatusVo.class));
        }
        //  设置今日总里程
        CarDto carDto = cn.hutool.core.bean.BeanUtil.copyProperties(remoteMonitorCarsVo, CarDto.class);
        if (Objects.nonNull(remoteMonitorCarsVo.getCarStatus())){
            Long dayMileage = carService.getDayMileage(carDto, tokenUser.getTimeZone());
            remoteMonitorCarsVo.getCarStatus().setTotalMileage(Objects.isNull(dayMileage)?0d:dayMileage.doubleValue());
        }
        if (MachineTypeConstant.PET_TYPES.contains(remoteMonitorCarsVo.getMachineType())) {
            remoteMonitorCarsVo.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
        } else {
            remoteMonitorCarsVo.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
        }

        return remoteMonitorCarsVo;
    }

    private void fillTreeCarMachineChannelInfo(List<TreeCar> treeCars) {
        if (CollectionUtils.isEmpty(treeCars)) {
            return;
        }

        List<Integer> machineTypes = treeCars.stream().map(TreeCar::getMachineType).distinct().collect(Collectors.toList());

        Map<Integer, List<RemoteMachineChannelResDto>> channelMap = getChannelMap(machineTypes);
        treeCars.forEach(v -> {
            List<RemoteMachineChannelResDto> dtos = channelMap.getOrDefault(v.getMachineType(), Collections.emptyList());
            v.setChannels(dtos.stream().map(this::convert).collect(Collectors.toList()));
        });
    }

    private void fillTreeCarMachineChannelInfoV2(List<TreeCar> treeCars) {
        fillMachineChannelInfoV2Generic(
                treeCars,
                TreeCar::getMachineType,
                TreeCar::setChannels
        );
    }

    private void fillMachineChannelInfo(List<MonitorCarsVo> monitorCarsVoList) {
        if (CollectionUtils.isEmpty(monitorCarsVoList)) {
            return;
        }
        List<Integer> machineTypes = monitorCarsVoList.stream().map(MonitorCarsVo::getMachineType).distinct().collect(Collectors.toList());
        Map<Integer, List<RemoteMachineChannelResDto>> channelMap = getChannelMap(machineTypes);
        monitorCarsVoList.forEach(v -> {
            List<RemoteMachineChannelResDto> dtos = channelMap.getOrDefault(v.getMachineType(), Collections.emptyList());
            v.setChannels(dtos.stream().map(this::convert).collect(Collectors.toList()));
        });
    }

    /**
     * 填充监控车辆的直播通道信息（V2）：
     * 1）优先从 Redis 读取缓存的通道信息；
     * 2）缓存缺失时，通过 机型 -> 功能ID -> 通道信息 的链路调用远程服务补全。
     */
    private void fillMachineChannelInfoV2(List<MonitorCarsVo> monitorCarsVoList) {
        fillMachineChannelInfoV2Generic(
                monitorCarsVoList,
                MonitorCarsVo::getMachineType,
                MonitorCarsVo::setChannels
        );
    }

    /**
     * 通用的填充机器通道信息方法（V2版本）
     * 支持不同类型的车辆对象，通过函数式接口提取machineType和设置channels
     *
     * @param items 车辆对象列表
     * @param machineTypeExtractor 从车辆对象中提取machineType的函数
     * @param channelsSetter 设置channels到车辆对象的函数
     * @param <T> 车辆对象类型
     */
    private <T> void fillMachineChannelInfoV2Generic(List<T> items, Function<T, Integer> machineTypeExtractor,
            BiConsumer<T, List<MachineChannelVo>> channelsSetter) {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }

        List<Integer> machineTypes = items.stream()
                .map(machineTypeExtractor)
                .distinct()
                .collect(Collectors.toList());

        // 1. 构造 Redis 中 machineChannelInfo 的 key 映射：redisKey -> machineTypeId
        Map<String, Integer> redisKeyToMachineTypeMap = machineTypes.stream()
                .collect(Collectors.toMap(
                        machineTypeId -> RedisConstant.getMachineChannelInfoKey(
                                String.valueOf(machineTypeId),
                                MachineChannelType.LIVE_VIDEO),
                        machineTypeId -> machineTypeId
                ));

        // 2. 批量从 Redis 中读取缓存好的通道信息（JSON）
        Map<String, String> cachedChannelInfoMap =
                redisService.hgetMultiFields(RedisConstant.machineChannelInfoV2, new ArrayList<>(redisKeyToMachineTypeMap.keySet()));

        // key 为 redisKey，value 为该 key 对应的通道 DTO 列表（Redis 命中数据）
        Map<String, List<MachineChannelDto>> cacheChannelMap = new HashMap<>();
        cachedChannelInfoMap.forEach((key, json) -> {
            if (StringUtils.isBlank(json)) {
                redisKeyToMachineTypeMap.remove(key);
                return;
            }
            List<MachineChannelDto> list = JSON.parseArray(json, MachineChannelDto.class);
            if (!CollectionUtils.isEmpty(list)) {
                cacheChannelMap.put(key, list);
            }
            // 命中的机型不再参与后续查询
            redisKeyToMachineTypeMap.remove(key);
        });

        // Redis 未命中的机型
        List<Integer> needQueryMachineTypes = new ArrayList<>(redisKeyToMachineTypeMap.values());

        // 3. 根据机型批量查询 对应的功能ID（functionId）
        List<VideoChannelFunctionIdRes> res = CollectionUtils.isEmpty(needQueryMachineTypes)
                ? Collections.emptyList()
                : machineFunctionService.getLiveVideoChannelByMachineTypeIdsAndFunctionIds(needQueryMachineTypes);

        // 如果 DB/远程服务没有返回任何结果，且 Redis 中也没有缓存，则无需继续处理
        if (CollectionUtils.isEmpty(res) && cacheChannelMap.isEmpty()) {
            return;
        }

        // 将查询结果转换为 机型 -> 功能ID 的映射
        Map<Integer, Integer> machineTypeToFunctionIdMap = res.stream()
                .collect(Collectors.toMap(
                        VideoChannelFunctionIdRes::getMachineTypeId,
                        VideoChannelFunctionIdRes::getFunctionId,
                        // 如果同一机型出现多条记录，保留最后一条（以最新配置为准）
                        (existing, replacement) -> replacement
                ));

        // 4. 根据功能ID批量查询通道信息（V2）
        List<Integer> functionIdList = machineTypeToFunctionIdMap.values()
                .stream().distinct().collect(Collectors.toList());
        Map<Integer, List<RemoteMachineChannelResV2Dto>> functionIdToChannelMap = CollectionUtils.isEmpty(functionIdList)
                ? Collections.emptyMap()
                : getChannelMapV2(functionIdList);

        // 5. 回填每辆车的通道信息：优先使用 Redis 缓存，其次使用远程查询结果
        items.forEach(item -> {
            Integer machineType = machineTypeExtractor.apply(item);
            String redisKey = RedisConstant.getMachineChannelInfoKey(String.valueOf(machineType), MachineChannelType.LIVE_VIDEO);

            // 5.1 先尝试使用 Redis 中缓存的通道信息
            List<MachineChannelDto> cacheList = cacheChannelMap.get(redisKey);
            if (!CollectionUtils.isEmpty(cacheList)) {
                List<MachineChannelVo> channels = cacheList.stream().map(dto ->
                        MachineChannelVo.builder()
                                .channelNumber(dto.getChannelNumber())
                                .channelName(CAMERA + dto.getChannelNumber())
                                .build()
                ).collect(Collectors.toList());
                channelsSetter.accept(item, channels);
                return;
            }

            // 5.2 Redis 未命中时，根据机型 -> 功能ID -> 通道列表 填充
            Integer functionId = machineTypeToFunctionIdMap.get(machineType);
            List<RemoteMachineChannelResV2Dto> dtos = functionId == null
                    ? Collections.emptyList()
                    : functionIdToChannelMap.getOrDefault(functionId, Collections.emptyList());
            List<MachineChannelVo> channels = dtos.stream().map(this::convertV2).collect(Collectors.toList());
            channelsSetter.accept(item, channels);
        });
    }

    private MachineChannelVo convert(RemoteMachineChannelResDto dto) {
        return MachineChannelVo.builder()
                .channelNumber(dto.getChannelNumber())
                .channelName(CAMERA + dto.getChannelNumber())
                .build();
    }
    private MachineChannelVo convertV2(RemoteMachineChannelResV2Dto dto) {
        return MachineChannelVo.builder()
                .channelNumber(dto.getChannelNumber())
                .channelName(CAMERA + dto.getChannelNumber())
                .build();
    }

    private Map<Integer, List<RemoteMachineChannelResDto>> getChannelMap(List<Integer> machineTypes) {
        RemoteMachineChannelReqDto reqDto = new RemoteMachineChannelReqDto();
        reqDto.setMachineTypes(machineTypes);
        return remoteMachineChannelService.getMachineChannelInfo(reqDto).getData()
                .stream()
                .collect(Collectors.groupingBy(
                        RemoteMachineChannelResDto::getMachineType,
                        Collectors.mapping(Function.identity(),
                                Collectors.collectingAndThen(Collectors.toList(), list -> {
                                    list.sort(RemoteMachineChannelResDto::compareTo);
                                    return list;
                                }))));
    }

    private Map<Integer, List<RemoteMachineChannelResV2Dto>> getChannelMapV2(List<Integer> functionIds) {
        RemoteMachineChannelReqV2Dto reqDto = new RemoteMachineChannelReqV2Dto();
        reqDto.setFunctionIds(functionIds);
        return remoteMachineChannelService.getMachineChannelInfoV2(reqDto).getData()
                .stream()
                .collect(Collectors.groupingBy(
                        RemoteMachineChannelResV2Dto::getFunctionId,
                        Collectors.mapping(Function.identity(),
                                Collectors.collectingAndThen(Collectors.toList(), list -> {
                                    list.sort(RemoteMachineChannelResV2Dto::compareTo);
                                    return list;
                                }))));
    }


    private List<MonitorGroupVo> getMonitorCarsByAccountUserIncludeSub(TokenUser user, Long entId, Integer mapType, Integer orderType, Integer centerPointFlag, Integer deviceType, String name) {
        List<MonitorGroupVo> monitorGroupVoList = new ArrayList<>();
        MonitorGroupVo monitorGroupVo = new MonitorGroupVo(0L);
        //包含下级的设备，限制3000
        List<MonitorCar> monitorCarList = carService.getMonitorCarsByEntIdWithSub(user, entId, MAX_QUERY_SUB_COUNT, deviceType, name);
        if (CollUtil.isEmpty(monitorCarList)) {
            monitorGroupVoList.add(monitorGroupVo);
            return monitorGroupVoList;
        }
        List<MonitorCarsVo> monitorCarsVoList = new ArrayList<>();
        List<String> imeiList = new ArrayList<>();
        for (MonitorCar car : monitorCarList) {
            imeiList.add(car.getImei());
            MonitorCarsVo carsVo = BeanUtil.copyToEntity(car, MonitorCarsVo.class);
            setCatMachineTypeAscription(carsVo);
            // 更新车辆服务、激活状态
            setCarStatusExpireAndActive(carsVo, car);
            monitorCarsVoList.add(carsVo);
        }
        // 查询车辆状态
        Map<String, MonitorStatusVo> monitorStatusVoMap = carStatusService.getMonitorStatus(imeiList, mapType);
        for (MonitorCarsVo carsVo : monitorCarsVoList) {
            MonitorStatusVo statusVo = monitorStatusVoMap.get(carsVo.getImei());
            if (Objects.nonNull(statusVo)) {
                carsVo.setCarStatus(statusVo);
            }
        }
        //默认速度排序
        if (orderType == null || orderType == 0) {
            Collections.sort(monitorCarsVoList);
            Collections.reverse(monitorCarsVoList);
        } else if (orderType == 1) {
            //名称排序
            monitorCarsVoList.sort(Comparator.comparing(MonitorCarsVo::getMachineName));
        }
        // 第一次请求，进行中心点筛选
        if (Objects.equals(centerPointFlag, YesOrNoConstant.YES)) {
            processCenterPoint(monitorCarsVoList);
        }
        fillMachineChannelInfoV2(monitorCarsVoList);
        monitorGroupVo.setMonitorCarsVoList(monitorCarsVoList);
        String translate = languageTransService.translate(TranslationTypeEnum.EXPORT.getType(), 545, user.getLang());
        monitorGroupVo.setCarGroupName(translate);
        monitorGroupVoList.add(monitorGroupVo);
        return monitorGroupVoList;
    }
    private void setCatMachineTypeAscription(MonitorCarsVo monitorCarsVo) {
        if (MachineTypeConstant.PET_TYPES.contains(monitorCarsVo.getMachineType())) {
            monitorCarsVo.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
        } else {
            monitorCarsVo.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
        }
    }
    private void setCarStatusExpireAndActive(MonitorCarsVo monitorCarsVo, MonitorCar monitorCar) {
        // 更新车辆激活状态
        monitorCarsVo.setActive(CarUtils.getCarActiveStatus(monitorCar.getActiveTime()));
        monitorCarsVo.setExpireDay(CarUtils.getCarExpireDay(monitorCar.getServiceState(), monitorCar.getCustomExpireTime()));
        monitorCarsVo.setServiceState(CarUtils.getCarServiceState(monitorCar.getServiceState(), monitorCar.getCustomExpireTime()));
    }

    private Map<Long, MonitorCarsVo> getMonitorCarGroupByCarId(Long queryCarId) {
        Map<Long, MonitorCarsVo> filterCarGroup = new HashMap<>();
        if (Objects.isNull(queryCarId)) {
            return filterCarGroup;
        }
        MonitorCar car = carService.getMonitorCarByCarId(queryCarId);
        if (Objects.isNull(car)) {
            return filterCarGroup;
        }
        //添加到对应的分组id
        Long carGroupId = Optional.ofNullable(car.getCarGroupId()).orElse(0L);
        MonitorCarsVo carsVo = BeanUtil.copyToEntity(car, MonitorCarsVo.class);
        // 更新车辆服务、激活状态
        setCarStatusExpireAndActive(carsVo, car);
        filterCarGroup.put(carGroupId, carsVo);
        return filterCarGroup;
    }

    /**
     * 对分组的全量数据进行过滤，在线离线各200，未用100
     */
    private List<MonitorCarsVo> groupCarsFilterCount(List<MonitorCarsVo> monitorCarsVoList, Map<String, MonitorStatusVo> imeiMonitorStatusVoMap, MonitorCarsVo retainCarsVo) {
        List<MonitorCarsVo> resultCars = new ArrayList<>();
        //在线最多450条、离线最多450条，未用最多100条
        List<MonitorCarsVo> notActiveCars = new ArrayList<>(100);
        List<MonitorCarsVo> onlineCars = new ArrayList<>(450);
        List<MonitorCarsVo> offlineCars = new ArrayList<>(450);
        boolean isMax = monitorCarsVoList.size() > CarConstant.CAR_MONITOR_MAX;
        List<Long> exitCarIds = new ArrayList<>();
        for (MonitorCarsVo carsVo : monitorCarsVoList) {
            //未激活
            if (YesOrNoConstant.NO.equals(carsVo.getActive())) {
                if (isMax && notActiveCars.size() >= BatchLimitConstant.MAX_COUNT_100) {
                    continue;
                }
                notActiveCars.add(carsVo);
                exitCarIds.add(carsVo.getCarId());
            } else {
                MonitorStatusVo statusVo = imeiMonitorStatusVoMap.get(carsVo.getImei());
                if (Objects.nonNull(statusVo)) { // 如果为空，那么数量就会少，这部分设备不会归入任意一种类型
                    carsVo.setCarStatus(statusVo);
                    if (YesOrNoConstant.YES.equals(statusVo.getOnline())) {
                        if (isMax && onlineCars.size() >= 450) {
                            continue;
                        }
                        onlineCars.add(carsVo);
                        exitCarIds.add(carsVo.getCarId());
                    } else {
                        if (isMax && offlineCars.size() >= 450) {
                            continue;
                        }
                        offlineCars.add(carsVo);
                        exitCarIds.add(carsVo.getCarId());
                    }
                }
            }
            int totalSize = notActiveCars.size() + onlineCars.size() + offlineCars.size();
            if (totalSize >= BatchLimitConstant.MAX_COUNT_1000) {
                break;
            }
        }
        resultCars.addAll(notActiveCars);
        resultCars.addAll(onlineCars);
        resultCars.addAll(offlineCars);
        if(retainCarsVo != null && !exitCarIds.contains(retainCarsVo.getCarId())){
            MonitorStatusVo monitorStatusVo = imeiMonitorStatusVoMap.get(retainCarsVo.getImei());
            retainCarsVo.setCarStatus(monitorStatusVo);
            resultCars.add(retainCarsVo);
        }
        return resultCars;
    }

    /**
     * 中心点判断
     */
    public void processCenterPoint(List<MonitorCarsVo> monitorCarsVoList) {
        if (CollUtil.isEmpty(monitorCarsVoList)) {
            return;
        }
        if (monitorCarsVoList.size() <= 20) {
            monitorCarsVoList.forEach(v -> {
                if (Objects.nonNull(v.getCarStatus())) {
                    v.getCarStatus().setShow(YesOrNoConstant.YES);
                }
            });
            return;
        }
        List<MonitorStatusVo> statusVoList = new ArrayList<>();
        for (MonitorCarsVo carsVo : monitorCarsVoList) {
            MonitorStatusVo statusVo = carsVo.getCarStatus();
            if (Objects.isNull(statusVo)) {
                continue;
            }
            if (!Objects.equals(statusVo.getLon(), 0.0D) || !Objects.equals(statusVo.getLat(), 0.0D)) {
                statusVoList.add(statusVo);
            }
        }
        // 筛选出离中心点最近的80%点
        int total = statusVoList.size();
        double centerX = 0.0;
        double centerY = 0.0;
        // 计算中心坐标
        for (MonitorStatusVo statusVo : statusVoList) {
            centerX += statusVo.getLon();
            centerY += statusVo.getLat();
        }
        centerX /= total;
        centerY /= total;

        // 计算每个位置到中心点的距离
        for (MonitorStatusVo statusVo : statusVoList) {
            double distance = MapUtils.GetDistance(statusVo.getLon(), statusVo.getLat(), centerX, centerY);
            statusVo.setDistance(distance);
        }
        // 根据距离排序
        Collections.sort(statusVoList, (o1, o2) -> {
                    if (Objects.equals(o2.getDistance(), o1.getDistance())) {
                        return 0;
                    }
                    return o2.getDistance() - o1.getDistance() > 0 ? -1 : 1;
                }
        );
        // 找到距离最近的80%位置
        int closest80PercentIndex = (int) (total * 0.8);
        closest80PercentIndex = (closest80PercentIndex == 0 && total == 1) ? total : closest80PercentIndex;
        // 检查最近的80%位置的状态
        for (int i = 0; i < closest80PercentIndex; i++) {
            MonitorStatusVo statusVo = statusVoList.get(i);
            statusVo.setShow(YesOrNoConstant.YES);
        }
    }

    @Override
    public JsonResult<List<StaticStatisticsNewVo>> getStaticCarTimeListV2(StaticStatisticsDto reqDto,String lang,Boolean isExport){
        //企业Id
        long entId = reqDto.getEntId();
        //静止时长》=12天， 那么就当前时间减去12天，并获取到UTC0
        Boolean subFlag = reqDto.getSubFlag();
        boolean sub = Objects.nonNull(subFlag)?subFlag:false;
        String stopStartTime = calculateStartTime(reqDto);
        //构造查询查询
        String parentLink = null;
        if (subFlag) {
            EnterpriseDto enterprise = enterpriseService.getBaseEntById(reqDto.getEntId());
            Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
            parentLink = enterprise.getParentLink();
        }
        //如果是导出
        if (isExport){
            reqDto.setPageIndex(1);
            reqDto.setPageSize(BatchLimitConstant.MAX_COUNT_10000);
        }
        //在线且禁止
        HashMap<String, Object> params = new HashMap<>();
        params.put("entId", entId);
        params.put("stopStartTime", stopStartTime);
        params.put("subFlag", sub);
        params.put("runStatus", PositionRunStatusConstant.STATIC);
        params.put("parentLink", parentLink);
        Page<StaticStatisticsNewVo> page = new Page<>(reqDto.getPageIndex(), reqDto.getPageSize());
        IPage<StaticStatisticsNewVo> voIPage = carDao.queryStaticCarPage(page, params);
        // 查询页无需客户时间转换，需要静止时长计算
        List<StaticStatisticsNewVo> records = voIPage.getRecords();
        records.forEach(vo->{;
            //静止时长计算
            String staticStartTime = vo.getStaticStartTime();
            //UTC0时间戳
            long longTime = DateTimeUtil.getLongTime(staticStartTime, null);
            //获取当前UTC0时间戳
            Long utcTimestamp = DateTimeUtil.getUTCTimestamp();
            long diff = utcTimestamp - longTime;
            //转换成天数小时分钟 eg： "462天23时37分"
            String s = DateTimeUtil.formatTimeDuration(diff, lang);
            vo.setStaticDuration(s);
        });
        addUserNames(records);
        return JsonResponseUtil.succ(voIPage.getRecords(), Convert.toInt(voIPage.getTotal()),Convert.toInt(voIPage.getCurrent()),Convert.toInt(voIPage.getSize()));
    }

    /**
     * 添加用户名称信息
     */
    private void addUserNames(List<StaticStatisticsNewVo> carStaList) {
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(carStaList)){
            Set<Long> entIdList = carStaList.stream()
                    .map(StaticStatisticsNewVo::getEntId)
                    .collect(Collectors.toSet());
            Map<Long/* entId */, String/* entName */> entNameMap = userService.getEntNameMap(entIdList);
            carStaList.forEach(vo->vo.setParentName(entNameMap.get(vo.getEntId())));
        }
    }

    /**
     * 计算起始时间点
     * eg：对于静止统计，查询 》=12天，那么起始时间点为当前时间减去12天，如果数据库的静止时间小于12天，那么就符合条件
     * @param reqDto 包含时间参数的对象
     * @return UTC0时间格式的字符串
     */
    public static String calculateStartTime(StaticStatisticsDto reqDto) {
        // 获取时间值
        Integer timeValue = Objects.nonNull(reqDto.getTimeInterval()) ?
                reqDto.getTimeInterval() : reqDto.getTime();

        // 获取时间单位标志
        Integer flag = reqDto.getFlag();

        // 计算起始时间
        Calendar calendar = Calendar.getInstance();
        if (flag == 5) { // 天
            calendar.add(Calendar.DAY_OF_YEAR, timeValue);
        } else if (flag == 11) { // 小时
            calendar.add(Calendar.HOUR_OF_DAY, timeValue);
        }
        Date startDate = calendar.getTime();

        // 转换为UTC0时间字符串
        return formatToUTC0(startDate);
    }
    /**
     * 将Date格式化为UTC0时间字符串
     * @param date 要格式化的日期
     * @return yyyy-MM-dd HH:mm:ss格式的UTC0时间字符串
     */
    private static String formatToUTC0(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(date);
    }

    @Override
    public void getStaticStatisticsExportV2(HttpServletResponse response, StaticStatisticsDto statisticsDto,TokenUser user){
        if(statisticsDto.getEntId()==0){
            statisticsDto.setEntId(user.getEntId());
        }
        JsonResult<List<StaticStatisticsNewVo>> staticCarTimeListV2 = getStaticCarTimeListV2(statisticsDto, user.getLang(), true);
		String mileageStaTableHeaders = excelHeaderBuilderService.getStaticStatisticsHeaders(user);
		List<StaticStatisticsNewVo> statisticsVoList = staticCarTimeListV2.getData();
		/*导出标题,国际化*/
		List<List<String>> result = new ArrayList<>();
		int no = 1;
		for (StaticStatisticsNewVo statisticsVo : statisticsVoList){
			List<String> items = new ArrayList<>();
			items.add(String.valueOf(no++));
			items.add(statisticsVo.getMachineName());
			items.add(statisticsVo.getImei());
			items.add(statisticsVo.getParentName());
			items.add(DateTimeUtil.convertUtc0ToLocalTime(statisticsVo.getStaticStartTime(), user.getTimeZone(), user.getTimeScale()));
			items.add(statisticsVo.getStaticDuration());
			if(user.getLang().contains("CN") || user.getLang().contains("cn")){//国内
				items.add(PlatformConstant.interiorURL+PlatformConstant.latStr+statisticsVo.getLat()+"&"+PlatformConstant.lngStr+statisticsVo.getLon());
			}else{
				items.add(PlatformConstant.foreignURL+statisticsVo.getLat()+","+statisticsVo.getLon());
			}
			result.add(items);
		}
		if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
			throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
		}
		ExportExcelUtils.exportExcelByList(response,mileageStaTableHeaders,DateTimeUtil.getNowTimeyyyyMMdd(), result);

    }

    @Override
    public List<MonitorGroupVo> getCustomizeUserMonitorCars(MonitorCarsDto monitorCarsDto, List<Long> carIds, TokenUser user) {
        Integer mapType = Optional.ofNullable(monitorCarsDto.getMapType()).orElse(MapConstant.MAP_BAIDU);
        Integer orderType = monitorCarsDto.getOrderType();
        Integer centerPointFlag = Optional.ofNullable(monitorCarsDto.getCenterPointFlag()).orElse(YesOrNoConstant.NO);

        String name = languageTransService.translateWithDefaultValue(
                ParameterTranslate.TRANS_TYPE,
                ParameterTranslate.DEFAULT_GROUP.getTransCode(),
                user.getLang(),
                "default"
        );

        List<MonitorGroupVo> groupVoList = new ArrayList<>();
        MonitorGroupVo groupVo = new MonitorGroupVo(0L);
        groupVo.setCarGroupName(name);
        List<MonitorCarsVo> monitorCarsVoList = new ArrayList<>();
        List<String> imeiList = new ArrayList<>();
        List<MonitorCar> monitorCarList = carService.getMonitorCarsByCarIds(carIds, null);

        if (CollUtil.isEmpty(monitorCarList)) {
            groupVo.setMonitorCarsVoList(monitorCarsVoList);
            groupVoList.add(groupVo);
        }
        for (MonitorCar car : monitorCarList) {
            MonitorCarsVo carsVo = BeanUtil.copyToEntity(car, MonitorCarsVo.class);
            imeiList.add(carsVo.getImei());
            setCatMachineTypeAscription(carsVo);
            // 更新车辆服务、激活状态
            setCarStatusExpireAndActive(carsVo, car);
            monitorCarsVoList.add(carsVo);
        }
        // 查询车辆状态
        Map<String, MonitorStatusVo> monitorStatusVoMap = carStatusService.getMonitorStatus(imeiList, mapType);
        // 数量限制，并设置车辆状态
        monitorCarsVoList = groupCarsFilterCount(monitorCarsVoList, monitorStatusVoMap, null);
        // 默认速度排序
        if (orderType == null || orderType == 0) {
            Collections.sort(monitorCarsVoList);
            Collections.reverse(monitorCarsVoList);
        } else if (orderType == 1) {
            //名称排序
            monitorCarsVoList.sort(Comparator.comparing(MonitorCarsVo::getMachineName));
        }
        // 第一次请求，进行中心点筛选
        if (Objects.equals(centerPointFlag, YesOrNoConstant.YES)) {
            processCenterPoint(monitorCarsVoList);
        }
        fillMachineChannelInfoV2(monitorCarsVoList);
        groupVo.setMonitorCarsVoList(monitorCarsVoList);
        groupVoList.add(groupVo);
        return groupVoList;
    }

    @Override
    public List<MonitorCarGroupVo> getCustomizeMonitorCarGroups(MonitorCarGroupDto reqDto, List<Long> carIds, TokenUser user) {
        String name = languageTransService.translateWithDefaultValue(
                ParameterTranslate.TRANS_TYPE,
                ParameterTranslate.DEFAULT_GROUP.getTransCode(),
                user.getLang(),
                "default"
        );

        MonitorCarGroupVo carGroupVo = new MonitorCarGroupVo();
        carGroupVo.setCarGroupId(0L);
        carGroupVo.setName(name);
        List<String> imeiList = carService.getImeisByCarIds(carIds);
        // 统计数量
        statisticsCarGroupCount(carGroupVo, imeiList);
        return Collections.singletonList(carGroupVo);
    }

    @Override
    public List<CarGroupDto> getCustomizeCarGroupAndStatus(RemoteGetCarGroupReqDto reqDto, List<Long> carIds, TokenUser user) {
        Long carId = reqDto.getCarId();
        Boolean statusFlag = Objects.isNull(reqDto.getStatusFlag()) ? Boolean.TRUE : reqDto.getStatusFlag();
        Integer mapType = Objects.isNull(reqDto.getMapType()) ? MapConstant.MAP_BAIDU : reqDto.getMapType();
        Integer orderType = reqDto.getOrderType();
        List<CarGroupDto> resultCarGroups = Lists.newArrayList();

        CarGroupDto carGroupDto = new CarGroupDto();
        carGroupDto.setCarGroupId(0L);
        //查询车辆信息和最后状态
        List<TreeCar> treeCars2 = new ArrayList<>();
        int n = 0;
        //从redis获取最后位置信息，数据库数据更新比redis慢
        List<TreeCar> treeCars = getCarAndStatusByGroupIdV2(null, carGroupDto.getCarGroupId(), mapType, carIds, ObjectTypeEnum.PERSONAL.getType());
        //统计数量
        extracted(carGroupDto, treeCars);
        //数量限制
        treeCars = groupCarsFilter(treeCars, carId);

        //默认速度排序
        if (orderType == null) {
            Collections.sort(treeCars);
            Collections.reverse(treeCars);
        }
        if (orderType != null && orderType == 1) {
            Map<Object, List<TreeCar>> carMapmap = treeCars.stream().filter(treeCar -> treeCar.getStatus() != null).collect(Collectors.groupingBy(TreeCar::getStatus));
            for (Map.Entry<Object, List<TreeCar>> entry : carMapmap.entrySet()) {
                entry.getValue().sort((o1, o2) -> {
                    Collator c = Collator.getInstance(Locale.CHINA);
                    return c.compare(o1.getMachineName(), o2.getMachineName());
                });
                treeCars2.addAll(entry.getValue());
            }
            n = 1;
        }

        if (!statusFlag) {
            resultCarGroups.add(carGroupDto);
        }
        if (n == 1) {
            treeCars2.sort((o1, o2) -> o2.getStatus().compareTo(o1.getStatus()));
            carGroupDto.setCars(treeCars2);
        } else {
            carGroupDto.setCars(treeCars);
        }
        doWithCarStatus(carGroupDto.getCars());
        resultCarGroups.add(carGroupDto);

        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(resultCarGroups);
        return resultCarGroups;
    }
}

