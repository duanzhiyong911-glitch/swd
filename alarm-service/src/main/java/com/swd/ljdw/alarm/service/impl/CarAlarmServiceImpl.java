package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Maps;
import com.swd.ljdw.alarm.constant.AttachmentConstant;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.alarm.constant.StorageUnitEnum;
import com.swd.ljdw.alarm.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.alarm.convertor.AlarmDetailConvertor;
import com.swd.ljdw.alarm.entity.dto.PathPlanSwitchDto;
import com.swd.ljdw.alarm.entity.dto.mid.EnterpriseDto;
import com.swd.ljdw.alarm.entity.dto.mid.Point;
import com.swd.ljdw.alarm.entity.dto.req.AlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.AlarmReqDto;
import com.swd.ljdw.alarm.entity.dto.req.CarAlarmReqDto;
import com.swd.ljdw.alarm.entity.dto.res.CarAlarmCategoryVO;
import com.swd.ljdw.alarm.entity.dto.res.CarAlarmVo;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.entity.po.UserMsgDigest;
import com.swd.ljdw.alarm.feign.DepartmentService;
import com.swd.ljdw.alarm.feign.EnterpriseService;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.mapper.sharding.CarAlarmMapper;
import com.swd.ljdw.alarm.util.AlarmUtil;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.NumberUtils;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.device.RemoteLabelService;
import com.swd.ljdw.api.pojo.alarm.ActivityUserMsgDigestVo;
import com.swd.ljdw.api.pojo.alarm.AlarmCountVo;
import com.swd.ljdw.api.pojo.alarm.AttachmentVo;
import com.swd.ljdw.api.pojo.alarm.api.GetNotReadByUserPageDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarAlarmVo;
import com.swd.ljdw.api.pojo.alarm.api.RemoteS711LAlarmDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteS711LAlarmVo;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteLabelResDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.commons.util.UserUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Slf4j
@Service
public class CarAlarmServiceImpl implements CarAlarmService {
    @Autowired
    private CarAlarmMapper carAlarmMapper;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private UserService userService;
    @Autowired
    private PathPlanService pathPlanService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private MultimediaService multimediaService;
    @Autowired
    @Lazy
    private UserMsgDigestService userMsgDigestService;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private RemoteLabelService remoteLabelService;
    @Autowired
    private ThreadPoolTaskExecutor alarmAsyncExecutor;
    @Autowired
    private RedisService redisService;

    @Override
    public Integer pageCount(Long fkId, Integer fkIdType, Boolean isNew) {
        Map<String, Object> map = new HashMap<>();
        map.put("fkId", fkId);
        map.put("fkIdType", fkIdType);
        map.put("isNew", isNew);
        return carAlarmMapper.pageCount(map);
    }

    @Override
    public Integer pageCountOne(Long fkId, Integer fkIdType, Boolean isNew) {
        Map<String, Object> map = new HashMap<>();
        map.put("fkId", fkId);
        map.put("fkIdType", fkIdType);
        map.put("isNew", isNew);
        return carAlarmMapper.pageCountOne(map);
    }

    @Override
    public List<AlarmCountVo> staByAlarmType(Integer fkIdType, Long fkId) {
        Map<String, Object> params = new HashMap<>();
        params.put("fkIdType", fkIdType);
        params.put("fkId", fkId);

        return carAlarmMapper.staByAlarmType(params);
    }

    @Override
    public List<ActivityUserMsgDigestVo> getUnReadAlarm(Long fkId, Integer fkIdType) {
        Map<String, Object> params = new HashMap<>();
        params.put("fkId", fkId);
        params.put("fkIdType", fkIdType);
        params.put("readFlag", Boolean.TRUE);
        return carAlarmMapper.getUnReadAlarm(params);
    }

    @Override
    public Integer updateReadByIdsBatch(List<String> ids, Long fkId, Integer fkIdType) {
        Map<String, Object> params = new HashMap<>();
        params.put("ids", ids);
        params.put("fkId", fkId);
        params.put("fkIdType", fkIdType);
        String redisKey = RedisConstant.getAlarmUnReadKey(fkId, fkIdType);
        redisService.del(redisKey);
        return carAlarmMapper.updateReadByIdsBatch(params);
    }

    @Override
    public Integer updateAllReadByUser(Long fkId, Integer fkIdType, Integer alarmType) {
        Map<String, Object> params = new HashMap<>(3);
        params.put("objectId", fkId);
        params.put("objectType", fkIdType);
        params.put("alarmType", alarmType);
        String redisKey = RedisConstant.getAlarmUnReadKey(fkId, fkIdType);
        redisService.del(redisKey);
        return carAlarmMapper.updateAllReadByUser(params);
    }

    @Override
    public Integer deleteByIdsBatch(List<String> kindAndIds, Long fkId, Integer fkIdType) {
        Map<String, Object> params = new HashMap<>();
        params.put("ids", kindAndIds);
        params.put("fkId", fkId);
        params.put("fkIdType", fkIdType);
        return carAlarmMapper.deleteByIdsBatch(params);
    }

    @Override
    public Integer deleteAllByUser(Long objectId, Integer objectType, Boolean readFlag, Integer alarmType) {
        Map<String, Object> params = new HashMap<>();
        Boolean isNew = !readFlag;
        params.put("isNew", isNew);
        params.put("fkId", objectId);
        params.put("fkIdType", objectType);
        params.put("alarmType", alarmType);
        return carAlarmMapper.deleteAllByUser(params);
    }

//    @Override
//    public void deleteAll(Long fkId, Integer fkIdType, Boolean readFlag, Integer alarmType) {
//        List<Integer> primaryKinds = new ArrayList<>();
//        primaryKinds.add(UserMsgDigestKindConstant.ALARM);
//        userMsgDigestService.deleteAll(primaryKinds, fkId, fkIdType, readFlag, alarmType);
//    }


    @Override
    public List<CarAlarm> getNotReadByUser(Integer topSize, Integer fkIdType, Long fkId, Integer mapType, List<Integer> alarmTypes, Boolean nameFlag, Integer clientType) {
        if (fkId == null || fkIdType == null) {
            return Collections.emptyList();
        }
        Map<String, Object> params = new HashMap<>();
        topSize = topSize == null ? 100 : topSize;
        params.put("fkIdType", fkIdType);
        params.put("topSize", topSize);
        params.put("fkId", fkId);
        params.put("clientType", clientType);
        if (CollectionUtils.isNotEmpty(alarmTypes)) {
            params.put("alarmTypes", StringUtil.getListString(alarmTypes));
        }
        // carAlarm 表迁移到his库改造
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        List<CarAlarm> carAlarms = carAlarmMapper.getNotReadByUser(params);
        if (carAlarms.size() > 0) {
            List<Long> collect = carAlarms.stream().map(item -> {
                if (AlarmTypeConstant.alarmThePath.contains(item.getAlarmType()) && StringUtils.isNotBlank(item.getRemark())) {
                    return Long.valueOf(item.getRemark());
                }
                return 0L;
            }).filter(item->item>0L).collect(Collectors.toList());
            List<PathPlanSwitchDto> pathPlanSwitchDtoList = null;
            if (CollectionUtils.isNotEmpty(collect)){
                pathPlanSwitchDtoList = pathPlanService.listPathPlanByIds(collect);
            }
            for (CarAlarm carAlarm : carAlarms) {
                // 获取路线名称
                if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtils.isNotBlank(carAlarm.getRemark())) {
                    PathPlanSwitchDto pathPlanSwitchDto = pathPlanSwitchDtoList.stream().filter(item -> item.getId().equals(Long.valueOf(carAlarm.getRemark()))).findFirst().orElse(null);
//                    String pathName = pathPlanService.getPathName();
                    carAlarm.setRemark(Objects.nonNull(pathPlanSwitchDto)?pathPlanSwitchDto.getName():"");
                }
                // 校准经纬度
                Point point = new Point(carAlarm.getLon(), carAlarm.getLat());
                point = calibrateService.calibrate(point, MapConstant.MAP_ORI, mapType);
                carAlarm.setLonC(point.getX());
                carAlarm.setLatC(point.getY());
            }
        }
        nameFlag = nameFlag == null ? Boolean.FALSE : Boolean.TRUE;
        if (nameFlag && carAlarms.size() > 0) {
            List<Long> carIdTempList = carAlarms.stream().map(CarAlarm::getCarId).collect(Collectors.toList());
            List<CarVo> carVoList = deviceService.getByCarIds(carIdTempList);
            Map<Long, String> customNameMap= getCustomName(carVoList, tokenUser);
            carAlarms.forEach(carAlarm -> carAlarm.setCustomName(customNameMap.get(carAlarm.getCarId())));
        }
        return carAlarms;
    }

    private Map<Long, String> getCustomName(List<CarVo> carVoList, TokenUser tokenUser) {
        Map<Long, String> result = Maps.newHashMap();
        if (UserUtils.singleDevice(tokenUser)){
            result.put(tokenUser.getUserId(), tokenUser.getNickName());
            return result;
        }
        List<Long> entIds = carVoList.stream().map(CarVo::getEntId).collect(Collectors.toList());
        List<EnterpriseDto> entLists = enterpriseService.getEnterpriseByIds(entIds);
        carVoList.forEach(car->{
            EnterpriseDto en= entLists.stream().filter(ent -> ent.getEntId().equals(car.getEntId())).findFirst().orElse(null);
            if (Objects.nonNull(en)){
                result.put(car.getCarId(), en.getEntName());
            }
        });
        return result;
    }


    @Override
    public Integer getNotReadByUserCount(Integer fkIdType, Long fkId, Integer mapType, List<Integer> alarmTypes, Long targetfkId) {
        if (fkId == null || fkIdType == null) {
            return 0;
        }
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("fkIdType", fkIdType);
        params.put("fkId", fkId);
        if (alarmTypes != null && alarmTypes.size() > 0) {
            params.put("alarmTypes", StringUtil.getListString(alarmTypes));
        }
        // carAlarm 表迁移到his库改造
        List<Long> carIds = new ArrayList<>();
        if(targetfkId!=null){
            List<Long> carIdsByUser = deviceService.getCarIdsByUser(fkId, true);
            if(CollUtil.isNotEmpty(carIdsByUser)){
                carIds.addAll(carIdsByUser);
            }
        }

        if(CollUtil.isNotEmpty(carIds)){
            params.put("carIds", carIds);
        }

        return carAlarmMapper.getNotReadByUserCount(params);
    }


    @Override
    public List<CarAlarm> getNotReadList(CarAlarmReqDto params) {
        List<Long> carIdList = deviceService.getCarAlarmCarIdsByUser(params.getObjectId(), params.getObjectType(), params.getSearch(), false);
//        List<List<Long>> partition = ListUtil.partition(carIdList, 1000);
//        List<String> inLists = partition.stream()
//                .map(List::stream)
//                .map(longStream -> longStream.map(Objects::toString))
//                .map(stringStream -> stringStream.collect(Collectors.joining(",")))
//                .collect(Collectors.toList());
        if (Objects.equals(params.getObjectType(), ObjectTypeEnum.PERSONAL.getType())) {
            params.setObjectType(UserConstant.USER_TYPE_CAR);
        }
        params.setObjectType(FkIdType.fromUserType(params.getObjectType()));
        Map<String, Object> queryParamsMap = BeanUtil.beanToMap(params);
        if (CollectionUtil.isNotEmpty(carIdList)){
            String inLists = StringUtils.join(carIdList, ",");
            queryParamsMap.put("inLists",inLists);
        }

        List<CarAlarm> carAlarms = carAlarmMapper.getNotReadList(queryParamsMap);
        Integer mapType = params.getMapType();
        if (CollectionUtil.isEmpty(carAlarms)) {
            return carAlarms;
        }
        for (CarAlarm carAlarm : carAlarms) {
            // 获取路线名称
            if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtil.isNotBlank(carAlarm.getRemark())) {
                String pathName = pathPlanService.getPathName(Long.valueOf(carAlarm.getRemark()));
                carAlarm.setRemark(pathName);
            }
            // 校准经纬度
            Point point = new Point(carAlarm.getLon(), carAlarm.getLat());
            point = calibrateService.calibrate(point, MapConstant.MAP_ORI, mapType);
            carAlarm.setLonC(point.getX());
            carAlarm.setLatC(point.getY());
        }
        return carAlarms;
    }


    @Override
    public Collection<CarAlarmCategoryVO> getAllUnReadCategoryCountByUser(Long objectId, Integer objectType, Long carId) {
        Map<String, Object> map = new HashMap<>(3);
        map.put("objectId", objectId);
        map.put("objectType", objectType);
        map.put("carId", carId);
        List<CarAlarm> alarmList = carAlarmMapper.getAllUnReadCategoryCountByUser(map);
        Map<Integer, CarAlarmCategoryVO> result = new HashMap<>();
        //compute number of each alarm type
        if (!alarmList.isEmpty()) {
            for (CarAlarm alarm : alarmList) {
                Integer key = alarm.getAlarmType();
                boolean isNew = alarm.getIsNew();
                if (result.containsKey(key)) {
                    CarAlarmCategoryVO carVo = result.get(key);
                    carVo.setAllCount(carVo.getAllCount() + 1);
                    if (isNew) {
                        carVo.setUnReadCount(carVo.getUnReadCount() + 1);
                    }
                    result.put(key, carVo);
                } else {
                    CarAlarmCategoryVO temp = new CarAlarmCategoryVO();
                    temp.setAlarmType(key);
                    temp.setAllCount(1);
                    temp.setUnReadCount(isNew ? 1 : 0);
                    //record unRead alram time
                    temp.setAlarmTime(alarm.getAlarmTime());
                    result.put(key, temp);
                }

                // 获取路线名称
                if (AlarmTypeConstant.alarmThePath.contains(alarm.getAlarmType()) && StringUtil.isNotBlank(alarm.getRemark())) {
                    String pathName = pathPlanService.getPathName(Long.valueOf(alarm.getRemark()));
                    alarm.setRemark(pathName);
                }
            }
        }
        return result.values();
    }


    @Override
    public List<CarAlarm> getNotReadByUserCarId(Integer fkIdType, Long fkId, Long carId, Integer mapType) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("fkIdType", fkIdType);
        params.put("fkId", fkId);
        params.put("carId", carId);

        List<CarAlarm> carAlarms = carAlarmMapper.getNotReadByUserCarId(params);
        if (carAlarms.size() > 0) {
            for (CarAlarm carAlarm : carAlarms) {
                // 获取路线名称
                if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtil.isNotBlank(carAlarm.getRemark())) {
                    String pathName = pathPlanService.getPathName(Long.valueOf(carAlarm.getRemark()));
                    carAlarm.setRemark(pathName);
                }
                // 校准经纬度
                Point point = new Point(carAlarm.getLon(), carAlarm.getLat());
                point = calibrateService.calibrate(point, MapConstant.MAP_ORI, MapConstant.MAP_BAIDU);
                carAlarm.setLonC(point.getX());
                carAlarm.setLatC(point.getY());
            }
        }

        return carAlarms;
    }


    @Override
    public List<CarAlarm> getNotReadByUserCarIdAndTime(Integer fkIdType, Long fkId, Long carId, Integer mapType, String startTime, String endTime) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("fkIdType", fkIdType);
        params.put("fkId", fkId);
        params.put("carId", carId);
        params.put("startTime", startTime);
        params.put("endTime", endTime);

        List<CarAlarm> carAlarms = carAlarmMapper.getNotReadByUserCarId(params);
        if (carAlarms.size() > 0) {
            for (CarAlarm carAlarm : carAlarms) {
                // 获取路线名称
                if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtil.isNotBlank(carAlarm.getRemark())) {
                    String pathName = pathPlanService.getPathName(Long.valueOf(carAlarm.getRemark()));
                    carAlarm.setRemark(pathName);
                }
                // 校准经纬度
                Point point = new Point(carAlarm.getLon(), carAlarm.getLat());
                point = calibrateService.calibrate(point, MapConstant.MAP_ORI, MapConstant.MAP_BAIDU);
                carAlarm.setLonC(point.getX());
                carAlarm.setLatC(point.getY());
            }
        }

        return carAlarms;
    }

    @Override
    @Transactional
    public Integer updateReadAll(Long fkId, Integer fkIdType, Integer alarmType) {
        userService.updateAllReadByUserAndKind(UserMsgDigestKindConstant.ALARM, fkId, fkIdType, alarmType);
        return this.updateAllReadByUser(fkId, fkIdType, alarmType);
    }


    @Override
    public IPage<CarAlarm> getAllByPage(AlarmReqDto params, TokenUser user) {
        if (StringUtil.isBlank(params.getStartTime())) {
            params.setStartTime(DateTimeUtil.getMonthsAgo(6));
        } else if (StringUtil.isBlank(params.getEndTime())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        params.setFkId(user.getUserId());
        params.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        IPage<CarAlarm> carAlarmPage = this.listByPage(params,user);
        List<CarAlarm> carAlarms = carAlarmPage.getRecords();
        Integer count = carAlarms.size();
        if (count > 0) {
            Integer mapType = params.getMapType() == null ? MapConstant.MAP_BAIDU : params.getMapType();
            //经纬度校准
            calibrateService.calCarAlarm(carAlarms, mapType);
            //告警校准
            AlarmUtil.calibrationAlarmType(carAlarms);
            carAlarms.forEach(v -> {
                if (StringUtils.isNotBlank(v.getExtData())) {
                    HashMap<String, Object> exDataMap = JSONObject.parseObject(v.getExtData(), HashMap.class);
                    v.setDoorName((String) exDataMap.get(DoorContactConstant.DOOR_NAME));
                    v.setDoorContactNumber((Integer) exDataMap.get(DoorContactConstant.DOOR_CONTACT_NUMBER));
                }
            });
        }
        return carAlarmPage;
    }

    @Override
    public IPage<CarAlarm> listByPage(AlarmReqDto reqDto, TokenUser user) {
        if (reqDto.getRangeType()==null){
            reqDto.setRangeType(1);
        }
        //创建时间查询utc0转utc8
        if (StrUtil.isNotBlank(reqDto.getCreateTimeStart())) {
            reqDto.setCreateTimeStart(DateTimeUtil.converUtC0ToLoaclTime(reqDto.getCreateTimeStart(),8*3600));
        }
        if (StrUtil.isNotBlank(reqDto.getCreateTimeEnd())) {
            reqDto.setCreateTimeEnd(DateTimeUtil.converUtC0ToLoaclTime(reqDto.getCreateTimeEnd(),8*3600));
        }
        Map map = JSONObject.parseObject(JSONObject.toJSONString(reqDto), HashMap.class);
        //支持模糊查询 ,UserName 查询忽略
        Long fkId = reqDto.getFkId();
        Integer fkIdType = reqDto.getFkIdType();
        Page<CarAlarm> page = Page.of(PageUtils.toCurrentPage(reqDto.getOffset(), reqDto.getPageSize()), reqDto.getPageSize());
        IPage<CarAlarm> carAlarmPage = carAlarmMapper.listByPage(page,map);
        List<CarAlarm> carAlarms = carAlarmPage.getRecords();
        if (CollectionUtils.isNotEmpty(carAlarms)) {
            for (CarAlarm carAlarm : carAlarms) {
                //创建时间utc8转utc0
                if (StrUtil.isNotBlank(carAlarm.getCreateTime())){
                    carAlarm.setCreateTime(DateTimeUtil.convertLocalTimeToUTC0(carAlarm.getCreateTime(),8*3600));
                }
                carAlarm.setUserName(user.getUserName());
                // 获取路线名称  TODO 批量方式
                if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtil.isNotBlank(carAlarm.getRemark())) {
                    String pathName = pathPlanService.getPathName(Long.valueOf(carAlarm.getRemark()));
                    carAlarm.setRemark(pathName);
                }
            }
        }
        //更新isNew字段
        this.updateAllReadByUser(fkId, fkIdType, null);
        return carAlarmPage;
    }

    @Override
    public CarAlarmVo getById(String alarmId, Integer mapType, TokenUser tokenUser) {
        CarAlarm carAlarm = carAlarmMapper.getById(alarmId);
        StringBuilder channelNames = new StringBuilder();
        if (carAlarm == null) {
            userService.deleteUserMsgDigestByDetailId(alarmId, tokenUser.getUserId());
        } else {
            // 获取路线名称
            if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtil.isNotBlank(carAlarm.getRemark())) {
                String pathName = pathPlanService.getPathName(Long.valueOf(carAlarm.getRemark()));
                carAlarm.setRemark(pathName);
            }
            mapType = mapType == null ? MapConstant.MAP_BAIDU : mapType;
            Point point = new Point(carAlarm.getLon(), carAlarm.getLat());
            point = calibrateService.calibrate(point, MapConstant.MAP_ORI, mapType);
            carAlarm.setLonC(point.getX());
            carAlarm.setLatC(point.getY());

            if(StringUtil.isNotEmpty(carAlarm.getAttachmentBatchId())){
                List<AttachmentVo> attachmentVoList = multimediaService.getByAttachBatchId(carAlarm.getAttachmentBatchId());
                if(CollectionUtils.isNotEmpty(attachmentVoList)){
                    for (int i = 0; i < attachmentVoList.size(); i++) {
                        AttachmentVo attachment = attachmentVoList.get(i);
                        //文件名称为.bin结尾
                        boolean binFlag = StringUtil.isNotEmpty(attachment.getPictureName()) && attachment.getPictureName().toLowerCase().endsWith(AttachmentConstant.FORMAT_BIN);
                        boolean binUrlFlag = StringUtil.isNotEmpty(attachment.getUrl()) && attachment.getUrl().toLowerCase().endsWith(AttachmentConstant.FORMAT_BIN);
                        boolean urlFlag = StringUtil.isEmpty(attachment.getUrl());
                        //过滤bin文件和url为空的文件
                        if(binFlag || binUrlFlag || urlFlag){
                            attachmentVoList.remove(i);
                            i--;
                        }
                    }
                }
                attachmentVoList.sort((a1, a2) -> {
                    String url1 = a1.getUrl();
                    String url2 = a2.getUrl();
                    if (StringUtil.isEmpty(url1) || StringUtil.isEmpty(url2)) {
                        return 1;
                    }
                    String suffix1 = url1.substring(url1.lastIndexOf(".") + 1);
                    String suffix2 = url2.substring(url2.lastIndexOf(".") + 1);

                    if (suffix1.equals(suffix2)) {
                        return 0;
                    } else if (suffix1.equals("mp4")) {
                        return -1;
                    } else {
                        return 1;
                    }
                });
                carAlarm.setAttachments(attachmentVoList);
            }
            //获取报警通道名称
            String channelId = carAlarm.getChannelId();
            if (StringUtil.isNotEmpty(channelId)) {
                String[] channels = channelId.split(",");
                for (String channel : channels) {
                    if (AlarmTypeConstant.ALARM_TYPE_STORAGE_UNIT_FAILURE.equals(carAlarm.getAlarmType())) {
                        channelNames.append(StorageUnitEnum.getLocationName(Integer.valueOf(channel))).append(",");
                    } else if (AlarmTypeConstant.ALARM_TYPE_VIDEO_SIGNAL_LOSS.equals(carAlarm.getAlarmType())
                            || AlarmTypeConstant.ALARM_TYPE_OCCLUDED_VIDEO_PICTURE.equals(carAlarm.getAlarmType())) {
                        channelNames.append(CarConstant.CAMERA_PREFIX).append(channel).append(",");
                    }
                }
            }
        }
        if(channelNames.length() > 1){
            channelNames.deleteCharAt(channelNames.length()-1);
        }
        if (carAlarm != null) {
            this.checkLabel(carAlarm);
        }
        CarAlarmVo carAlarmVo = new CarAlarmVo();
        BeanUtil.copyProperties(carAlarm,carAlarmVo);
        carAlarmVo.setChannelName(String.valueOf(channelNames));
        if (StringUtil.isNotBlank(carAlarm.getExtData())){
            HashMap<String,String> hashMap = JSONObject.parseObject(carAlarm.getExtData(), HashMap.class);
            carAlarmVo.setExtDataMap(hashMap);
        }
        if (AlarmTypeConstant.DOOR_CONTACT_ALARM_LIST.contains(carAlarm.getAlarmType())) {
            HashMap<String, Object> exDataMap = JSONObject.parseObject(carAlarm.getExtData(), HashMap.class);
            carAlarmVo.setDoorName((String) exDataMap.get(DoorContactConstant.DOOR_NAME));
            carAlarmVo.setDoorContactNumber((Integer) exDataMap.get(DoorContactConstant.DOOR_CONTACT_NUMBER));
        }
        return carAlarmVo;
    }

    /**
     * 更新子标签字段
     * @param carAlarm
     */
    private void checkLabel(CarAlarm carAlarm) {
        if (carAlarm.getAlarmType().equals(AlarmTypeConstant.LABEL_TEMPERATURE_HIGH) || carAlarm.getAlarmType().equals(AlarmTypeConstant.LABEL_TEMPERATURE_LOW)) {
            long labelId = Long.parseLong(carAlarm.getRemark());
            RemoteLabelResDto label = remoteLabelService.getLabelById(labelId).getData();
            String tagName = Objects.isNull(label)?"":label.getTagName();
            carAlarm.setMachineName(carAlarm.getMachineName() + LabelConstant.REDIS_VALUE_SPLIT_CHAR + tagName);
        }
    }


    @Override
    public IPage<CarAlarm> getByCarIdPage(TokenUser user, AlarmDetailDto req) {
        Map<String, Object> params = new HashMap<>();
        Long userId = user.getUserId();
        Integer fkIdType = FkIdType.fromUserType(user.getUserType());
        params.put("fkId", userId);
        params.put("fkIdType", fkIdType);
        params.put("carId", req.getCarId());
        if (StringUtil.isNotBlank(req.getAlarmTypes())) {
            params.put("alarmTypes", StringUtil.getIntegerList(req.getAlarmTypes()));
        }
        params.put("startTime", req.getStartTime());
        params.put("endTime", req.getEndTime());

        Page<CarAlarm> page = Page.of(req.getPageIndex(), req.getPageSize());
        IPage<CarAlarm> carAlarmPage = carAlarmMapper.getByCarIdPage(page, params);
        List<CarAlarm> carAlarms = carAlarmPage.getRecords();
        Integer mapType = req.getMapType();
        if (!carAlarms.isEmpty()) {
            for (CarAlarm carAlarm : carAlarms) {
                // 获取路线名称
                if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtil.isNotBlank(carAlarm.getRemark())) {
                    String pathName = pathPlanService.getPathName(Long.valueOf(carAlarm.getRemark()));
                    carAlarm.setRemark(pathName);
                }
                // 校准经纬度
                Point point = new Point(carAlarm.getLon(), carAlarm.getLat());
                point = calibrateService.calibrate(point, MapConstant.MAP_ORI, mapType);
                carAlarm.setLonC(point.getX());
                carAlarm.setLatC(point.getY());
            }
        }
        return carAlarmPage;
    }


    @Override
    public Map<String, Object> getByCarIdCount(TokenUser tokenUser, AlarmDetailDto req) {
        Map<String, Object> params = new HashMap<>();
        params.put("fkId",tokenUser.getUserId());
        params.put("fkIdType", FkIdType.fromUserType(tokenUser.getUserType()));
        params.put("carId", req.getCarId());
        params.put("startTime", req.getStartTime());
        params.put("endTime", req.getEndTime());
        return carAlarmMapper.getByCarIdCount(params);
    }


    @Override
    public IPage<CarAlarm> getNotReadByUserPage(Integer fkIdType, Long fkId, Integer mapType, List<Integer> alarmTypes, Integer rowCount, Integer pageNO) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("fkIdType", fkIdType);
        params.put("fkId", fkId);
        List<Long> carIds = new ArrayList<>();

        if(CollUtil.isNotEmpty(carIds)){
            params.put("carIds", carIds);
        }
        if (alarmTypes != null && alarmTypes.size() > 0) {
            params.put("alarmTypes", StringUtil.getListString(alarmTypes));
        }

        IPage<CarAlarm> carAlarmPage = carAlarmMapper.getNotReadByUserPage(Page.of(pageNO, rowCount), params);
        List<CarAlarm> carAlarms = carAlarmPage.getRecords();
        if (carAlarms.size() > 0) {
            for (CarAlarm carAlarm : carAlarms) {
                // 获取路线名称
                if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtil.isNotBlank(carAlarm.getRemark())) {
                    String pathName = pathPlanService.getPathName(Long.valueOf(carAlarm.getRemark()));
                    carAlarm.setRemark(pathName);
                }
                // 校准经纬度
                Point point = new Point(carAlarm.getLon(), carAlarm.getLat());
                point = calibrateService.calibrate(point, MapConstant.MAP_ORI, mapType);
                carAlarm.setLonC(point.getX());
                carAlarm.setLatC(point.getY());
            }
        }

        return carAlarmPage;
    }


    @Override
    public CarAlarm getTop1UnRead(Map<String, Object> map) {
        CarAlarm carAlarm = carAlarmMapper.getTop1UnRead(map);
        if (carAlarm != null) {
            // 获取路线名称
            if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtil.isNotBlank(carAlarm.getRemark())) {
                String pathName = pathPlanService.getPathName(Long.valueOf(carAlarm.getRemark()));
                carAlarm.setRemark(pathName);
            }
        }
        return carAlarm;
    }

    @Override
    public void delInvalid(String startTime, String endTime) {
        // 获取当前最大的用户id
        Long maxUserId = userService.findMaxUserId();
        // 获取当前最大的carId
        Long maxCarId = deviceService.findMaxCarId();
        maxUserId = Math.max(maxCarId, maxUserId);
        // 将userId分段
        Map<BigDecimal, BigDecimal> batchUserIdMap = NumberUtils.parseNumberToRangeMap(maxUserId, 500);
        // 异步删除
        batchUserIdMap.forEach((leftBorder, rightBorder) -> CompletableFuture.runAsync(
                () -> asyncDelInvalid(leftBorder.longValue(), rightBorder.longValue(), startTime, endTime)
        ).join());
    }


    /**
     * 根据用户id的左、右边界删除指定时间区间的告警消息
     * @param leftBorder	用户id左边界
     * @param rightBorder	用户id右边界
     * @param startTime		指定时间区间的左边界
     * @param endTime		指定时间区间的右边界
     */
    private void asyncDelInvalid(Long leftBorder, Long rightBorder, String startTime, String endTime) {
        // 拼接查询参数
        Map<String,Object> params = new HashMap<>();
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        params.put("minfkId", leftBorder);
        params.put("maxfkId", rightBorder);
        log.info("Begin delete users [{}~{}] carAlarm msg between {} and {}......", leftBorder, rightBorder, startTime, endTime);
        int count = carAlarmMapper.delInvalid(params);
        log.info("Users [{}~{}] carAlarm msg delete finished, count={}", leftBorder, rightBorder, count);
    }

    @Override
    public void addBatch(List<CarAlarm> carAlarms) {
        if(CollUtil.isEmpty(carAlarms)){
            return;
        }
        Map<String, CarAlarm> redisCacheMap = Maps.newHashMap();
        carAlarms = carAlarms.stream()
                .sorted(Comparator.comparing(CarAlarm::getAlarmTime).reversed())
                .collect(Collectors.toList());
        for (CarAlarm carAlarm : carAlarms) {
            Long fkId = carAlarm.getFkId();
            String alarmTime = carAlarm.getAlarmTime();
            Integer alarmType = carAlarm.getAlarmType();
            String alarmId = fkId + "#"+alarmTime+ "#"+alarmType+"#"+carAlarm.getImei();
            if (AlarmTypeConstant.DOOR_CONTACT_ALARM_LIST.contains(alarmType)) {
                HashMap<String, Object> exDataMap = JSONObject.parseObject(carAlarm.getExtData(), HashMap.class);
                alarmId = alarmId + "#" + exDataMap.get(DoorContactConstant.DOOR_CONTACT_NUMBER);
            }
            carAlarm.setAlarmId(alarmId);
            String redisKey = RedisConstant.getAlarmUnReadKey(fkId, carAlarm.getFkIdType());
            redisCacheMap.put(redisKey, carAlarm);
        }
        try {
            carAlarmMapper.addBatch(carAlarms);
            // 异步入redis缓存
            if (MapUtils.isNotEmpty(redisCacheMap)){
                insertRedisCache(redisCacheMap);
            }
        } catch (Exception e){
            // 只记录关键信息，避免全量 JSON 输出
            log.warn("CarAlarmServiceImpl addBatch warn!!! 批次大小: {}, 错误详情: {}", carAlarms.size(), e.getMessage());
//            log.warn("CarAlarmServiceImpl addBatch warn!!!carAlarms:{}", JSON.toJSONString(carAlarms), e);
        }
    }

    private void insertRedisCache(Map<String, CarAlarm> redisCacheMap) {
        alarmAsyncExecutor.execute(() -> {
            redisCacheMap.keySet().forEach(redisKey -> {
                CarAlarm carAlarm = redisCacheMap.get(redisKey);
                try {
                    redisService.add(redisKey, JSON.toJSONString(carAlarm), 24 * 60 * 60);
                } catch (Exception e) {
                    log.error("alarm未读告警异步入缓存失败，carAlarm={}", JSON.toJSONString(carAlarm), e);
                }
            });
        });
    }

    @Override
    public Integer getAllByPageCountFeign(AlarmReqDto params) {
        if (StringUtil.isBlank(params.getStartTime())) {
            params.setStartTime(DateTimeUtil.getMonthsAgo(6));
        } else if (StringUtil.isBlank(params.getEndTime())) {
            new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        return this.pageCountRead(params);
    }

    @Override
    public List<CarAlarm> getAllByPageFeign(AlarmReqDto params) {
        if (StringUtil.isBlank(params.getStartTime())) {
            params.setStartTime(DateTimeUtil.getMonthsAgo(6));
        } else if (StringUtil.isBlank(params.getEndTime())) {
            new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        List<CarAlarm> carAlarms = new ArrayList<>();
        carAlarms = this.listByPageByClient(params);
        Integer mapType = params.getMapType() == null ? MapConstant.MAP_BAIDU : params.getMapType();
        //经纬度校准
        calibrateService.calCarAlarm(carAlarms, mapType);
        //告警校准
        AlarmUtil.calibrationAlarmType(carAlarms);
        return carAlarms;
    }

    private List<CarAlarm> listByPageByClient(AlarmReqDto params) {
        Map map = JSONObject.parseObject(JSONObject.toJSONString(params), HashMap.class);
        //支持模糊查询 ,UserName 查询忽略
        Long fkId = params.getFkId();
        Integer fkIdType = params.getFkIdType();
        IPage<CarAlarm> carAlarmIPage = listByPage(params,null);
        this.updateAllReadByUser(fkId, fkIdType, null);
        return carAlarmIPage.getRecords();
    }

    @Override
    public Integer pageCountRead(AlarmReqDto params) {
//        Map map = JSONObject.parseObject(JSONObject.toJSONString(params), HashMap.class);
//        return carAlarmDao.pageCount(map);
        return pageCount(params);
    }

    @Override
    public Integer pageCount(AlarmReqDto params) {
        Map map = JSONObject.parseObject(JSONObject.toJSONString(params), HashMap.class);
        //支持模糊查询 ,UserName 查询忽略
        Long fkId = params.getFkId();
        String searchValue = params.getSearchValue();
        Map<String, Object> carQueryParams = new HashMap<>();
        carQueryParams.put("fkId", fkId);
        carQueryParams.put("searchValue", searchValue);
        /*Integer userType = params.getUserType();
        List<Long> carIds;
        if(UserConstant.ACCOUNT_CAR.equals(userType)){
            carIds =new ArrayList<>();
            //车辆类型登录的userid为carid
            carIds.add(userId);
        }else if (UserConstant.ACCOUNT_CLIENT_USER.equals(userType)) {
            //C端手机用户类型，carId是C端用户绑定的设备
            String boundImeis = params.getBoundCarIds();
            if(CharSequenceUtil.isNotBlank(boundImeis)){
                carIds =new ArrayList<>();
                String[] split = boundImeis.split(StrPool.COMMA);
                for(String item:split){
                    if(CharSequenceUtil.isNotBlank(item)){
                        carIds.add(Long.valueOf(item));
                    }
                }
            }else {
                //C端手机用户类型，carId是C端用户绑定的设备
                carIds = carDao.getBoundCarIdsByCondition(carQueryParams);
            }
        } else if (UserConstant.ACCOUNT_CUSTOMIZED_USER.equals(userType)) {
            // 定制用户查 customize_user_car_bound表
            List<CustomizeUserCarBoundVO> customizeUserCarBoundVOS = iCustomizeUserCarBoundService.selectListByUserId(userId);
            carIds =new ArrayList<>();
            if (ObjectUtil.isNotEmpty(customizeUserCarBoundVOS)){
                for (CustomizeUserCarBoundVO customizeUserCarBoundVO : customizeUserCarBoundVOS) {
                    carIds.add(customizeUserCarBoundVO.getCarId());
                }
            }
        } else {
            //其他类型用户查询包含所有下级用户的报警消息
            String indexParentLinkStr = userDao.getIndexParentLinkStr(userId);
            carQueryParams.put(QueryConstant.PARENT_LINK,indexParentLinkStr);
            carIds = carDao.getCarIdsByUserIdAndKeywordIncludeParent(carQueryParams);
        }
        if(CollUtil.isEmpty(carIds)){
            return 0;
        }
        List<String> inLists = new ArrayList<>();
        //因为使用in条件查询，需要限制一下长度
        if(CollUtil.isNotEmpty(carIds)){
            int intervel = 1000;
            if(carIds.size()< intervel){
                inLists.add(CollUtil.join(carIds,","));
            }else {
                int size = carIds.size();
                //循环次数
                int circle =size/intervel;
                if(carIds.size()%intervel>0){
                    circle=circle+1;
                }
                //切分循环
                for(int i=0;i<circle;i++){
                    int start= i*intervel;
                    int end= (i+1)*intervel;
                    if(end>=size){
                        end=size;
                    }
                    List<Long> subList = carIds.subList(start, end);
                    inLists.add(CollUtil.join(subList,","));
                }
            }
        }
        map.put("inLists",inLists);*/
        return carAlarmMapper.pageCount(map);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateReadBatch(String ids, Long userId, Integer userType) {
        List<UserMsgDigest> msgDigestes = userMsgDigestService.listByDetailIds(ids, userId, userType);
        StringBuilder digestIds = new StringBuilder();
        for (int i = 0; i < msgDigestes.size(); i++) {
            if (i == (msgDigestes.size() - 1)) {
                digestIds.append(msgDigestes.get(i).getDigestId());
                break;
            }
            digestIds.append(msgDigestes.get(i).getDigestId() + ",");
        }
        if (StrUtil.isEmpty(digestIds.toString())) {
            return;
        }
        Map<Integer, String> kindAndIds = new HashMap<>();
        kindAndIds.put(UserMsgDigestKindConstant.ALARM, ids);
        userMsgDigestService.updateReadBatch(digestIds.toString(), kindAndIds, userId, userType);
    }

    @Override
    public void deleteBatch(String ids, Long userId, Integer userType) {
        List<UserMsgDigest> msgDigestes = userMsgDigestService.listByDetailIds(ids, userId, userType);
        StringBuilder digestIds = new StringBuilder();
        for (int i = 0; i < msgDigestes.size(); i++) {
            if (i == (msgDigestes.size() - 1)) {
                digestIds.append(msgDigestes.get(i).getDigestId());
                break;
            }
            digestIds.append(msgDigestes.get(i).getDigestId() + ",");
        }
        Map<Integer, String> kindAndIds = new HashMap<>();
        kindAndIds.put(UserMsgDigestKindConstant.ALARM, ids);
        userMsgDigestService.deleteBatch(digestIds.toString(), kindAndIds, userId, userType);
    }

    @Override
    public CarAlarm getTop1UnReadByParam(Integer fkIdType, Long fkId) {
        Map<String, Object> map = new HashMap<>();
        map.put("fkIdType", fkIdType);
        map.put("fkId", fkId);
        return getTop1UnRead(map);
    }

    @Override
    public void deleteAll(Long objectId, Integer objectType, Boolean readFlag, Integer alarmType) {
        List<Integer> primaryKinds = new ArrayList<>();
        primaryKinds.add(UserMsgDigestKindConstant.ALARM);
        userMsgDigestService.deleteAll(primaryKinds, objectId, objectType, readFlag, alarmType);
    }

    @Override
    public CarAlarm getOneNotRead(String startTime, String endTime, TokenUser user, Integer clientType) {
        Integer fkIdType = FkIdType.fromUserType(user.getUserType());
        return carAlarmMapper.getOneNotRead(user.getUserId(), fkIdType, startTime, endTime, clientType);
    }

    @Override
    public CarAlarm getOneNotReadApi(Long fkId, Integer fkType) {
        return carAlarmMapper.getOneNotRead(fkId, fkType, null, null, null);
    }

    @Override
    public Integer getPowerOffAndDismantleCount(Long entId, Long carId) {
        RemoteEmployeeBriefInfoDto remoteEmployeeBriefInfoDto = userService.getSupperAdminOfEnt(entId);
        if (Objects.isNull(remoteEmployeeBriefInfoDto)) {
            return null;
        }
        return carAlarmMapper.getPowerOffAndDismantleCount(remoteEmployeeBriefInfoDto.getEmployeeId(), FkIdType.EMPLOYEE, carId);
    }

    @Override
    public IPage<RemoteS711LAlarmVo> getCarAlarmRecord(RemoteS711LAlarmDto alarmDto) {
        Long carId = alarmDto.getCarId();
        String imei = alarmDto.getImei();
        Integer mapType = alarmDto.getMapType() == null ? SysConstant.BAIDU : alarmDto.getMapType();

        if (StringUtil.isNotBlank(imei)) {
            RemoteCarResDto carResDto = deviceService.getByImei(imei);
            if (Objects.isNull(carResDto)) {
                return Page.of(alarmDto.getPageIndex(), alarmDto.getPageSize(), 0);
            }
            carId = carResDto.getCarId();
        }
        alarmDto.setCarId(carId);
        AlarmDetailDto req = AlarmDetailConvertor.INSTANCE.S711LAlarmDtoToAlarmDetailDto(alarmDto);
        // 只获取断电/拆机报警
        req.setAlarmTypes("2,10,11,13");
        IPage<CarAlarm> carAlarmsPage = getByCarIdPage(alarmDto.getTokenUser(), req);
        //经纬度校准
        calibrateService.calCarAlarm(carAlarmsPage.getRecords(), mapType);
        return carAlarmsPage.convert(AlarmDetailConvertor.INSTANCE::carAlarmToS711LAlarmVo);
    }

    @Override
    public IPage<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> getNotReadByUserPageApi(TokenUser user, GetNotReadByUserPageDto dto, List<Integer> alarmTypesArray) {
        IPage<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> page = carAlarmMapper.getNotReadByUserPageApi(Page.of(dto.getPageIndex(), dto.getPageSize()), user.getUserId(), FkIdType.fromUserType(user.getUserType()), StringUtil.getListString(alarmTypesArray));
        List<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> carAlarms = page.getRecords();
        for (com.swd.ljdw.api.pojo.alarm.api.CarAlarm carAlarm : carAlarms) {
            // 获取路线名称
            if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtil.isNotBlank(carAlarm.getRemark())) {
                String pathName = pathPlanService.getPathName(Long.valueOf(carAlarm.getRemark()));
                carAlarm.setRemark(pathName);
            }
            // 校准经纬度
            Point point = new Point(carAlarm.getLon(), carAlarm.getLat());
            point = calibrateService.calibrate(point, MapConstant.MAP_ORI, dto.getMapType());
            carAlarm.setLonC(point.getX());
            carAlarm.setLatC(point.getY());

            carAlarm.setUserType(user.getUserType());
        }

        return page;
    }

    @Override
    public List<RemoteCarAlarmVo> getCarAlarmByAlarmIds (String alarmIds) {

        if (Objects.isNull(alarmIds)) {
            return Collections.emptyList();
        }

        List<String> alarmList = JSON.parseArray(alarmIds, String.class);
        List<CarAlarm> carAlarmByIds = carAlarmMapper.getCarAlarmByIds(alarmList);
        if (! carAlarmByIds.isEmpty()) {
            return JSON.parseArray(JSON.toJSONString(carAlarmByIds), RemoteCarAlarmVo.class);
        }
        return Collections.emptyList();
    }

    @Override
    public List<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> getNotReadByUserCarIdApi(TokenUser user, Long carId, Integer mapType) {
        List<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> carAlarms = carAlarmMapper.getNotReadByUserCarIdApi(user.getUserId(), FkIdType.fromUserType(user.getUserType()), carId);
        for (com.swd.ljdw.api.pojo.alarm.api.CarAlarm carAlarm : carAlarms) {
            // 获取路线名称
            if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtil.isNotBlank(carAlarm.getRemark())) {
                String pathName = pathPlanService.getPathName(Long.valueOf(carAlarm.getRemark()));
                carAlarm.setRemark(pathName);
            }
            // 校准经纬度
            Point point = new Point(carAlarm.getLon(), carAlarm.getLat());
            point = calibrateService.calibrate(point, MapConstant.MAP_ORI, mapType);
            carAlarm.setLonC(point.getX());
            carAlarm.setLatC(point.getY());

            carAlarm.setUserType(user.getUserType());
        }
        return carAlarms;
    }
    
    @Override
    public List<CarAlarm> getNotReadByUserFeign(Integer topSize, Integer fkIdType, Long fkId, Integer mapType, List<Integer> alarmTypes, Long targetUserId, Boolean nameFlag) {
        if (fkId == null || fkIdType == null) {
            return Collections.emptyList();
        }
        Map<String, Object> params = new HashMap<>();
        topSize = topSize == null ? 100 : topSize;
        params.put("fkIdType", fkIdType);
        params.put("topSize", topSize);
        params.put("fkId", fkId);
        if (CollectionUtils.isNotEmpty(alarmTypes)) {
            params.put("alarmTypes", StringUtil.getListString(alarmTypes));
        }
        
        List<Long> carIds = new ArrayList<>();
        if(targetUserId!=null){
            List<Long> carIdsByUser = deviceService.queryAllCarIdsByEntIdAndActive(targetUserId, true);
            if(CollUtil.isNotEmpty(carIdsByUser)){
                carIds.addAll(carIdsByUser);
            }
        }
        
        if(CollUtil.isNotEmpty(carIds)){
            params.put("carIds", carIds);
        }
        
        // carAlarm 表迁移到his库改造
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        List<CarAlarm> carAlarms = carAlarmMapper.getNotReadByUser(params);
        if (carAlarms.size() > 0) {
            List<Long> collect = carAlarms.stream().map(item -> {
                if (AlarmTypeConstant.alarmThePath.contains(item.getAlarmType()) && StringUtils.isNotBlank(item.getRemark())) {
                    return Long.valueOf(item.getRemark());
                }
                return 0L;
            }).filter(item->item>0L).collect(Collectors.toList());
            List<PathPlanSwitchDto> pathPlanSwitchDtoList = null;
            if (CollectionUtils.isNotEmpty(collect)){
                pathPlanSwitchDtoList = pathPlanService.listPathPlanByIds(collect);
            }
            for (CarAlarm carAlarm : carAlarms) {
                // 获取路线名称
                if (AlarmTypeConstant.alarmThePath.contains(carAlarm.getAlarmType()) && StringUtils.isNotBlank(carAlarm.getRemark())) {
                    PathPlanSwitchDto pathPlanSwitchDto = pathPlanSwitchDtoList.stream().filter(item -> item.getId().equals(Long.valueOf(carAlarm.getRemark()))).findFirst().orElse(null);
                    //                    String pathName = pathPlanService.getPathName();
                    carAlarm.setRemark(Objects.nonNull(pathPlanSwitchDto)?pathPlanSwitchDto.getName():"");
                }
                // 校准经纬度
                Point point = new Point(carAlarm.getLon(), carAlarm.getLat());
                point = calibrateService.calibrate(point, MapConstant.MAP_ORI, mapType);
                carAlarm.setLonC(point.getX());
                carAlarm.setLatC(point.getY());
            }
        }
        
        nameFlag = nameFlag == null ? Boolean.FALSE : Boolean.TRUE;
        if (nameFlag && !carAlarms.isEmpty()) {
            List<Long> carIdTempList = carAlarms.stream().map(CarAlarm::getCarId).collect(Collectors.toList());
            List<CarVo> carVoList = deviceService.getByCarIds(carIdTempList);
            Map<Long, String> customNameMap= getCustomName(carVoList, tokenUser);
            carAlarms.forEach(carAlarm -> carAlarm.setCustomName(customNameMap.get(carAlarm.getCarId())));
        }
        return carAlarms;
    }
}
