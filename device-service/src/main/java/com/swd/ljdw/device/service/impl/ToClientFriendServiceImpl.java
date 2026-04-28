package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.CarExpiredConstant;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.dto.CoordinateDto;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.*;
import com.swd.ljdw.device.entity.pojo.vo.DeviceAndStatusVO;
import com.swd.ljdw.device.entity.pojo.vo.ToClientCarStatusVo;
import com.swd.ljdw.device.enums.FriendListEnum;
import com.swd.ljdw.device.enums.PointTypeEnum;
import com.swd.ljdw.device.enums.SceneTypeEnum;
import com.swd.ljdw.device.feign.*;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Service
public class ToClientFriendServiceImpl implements ToClientFriendService {

    @Autowired
    private ClientUserRelateService clientUserRelateService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private CarStatusService carStatusService;
    @Autowired
    private ToClientUserService toClientUserService;
    @Autowired
    private ClientCarFunctionService clientCarFunctionService;
    @Autowired
    private ClientExpirePositionService clientExpirePositionService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private ToClientCarService toClientCarService;
    @Autowired
    private UserImageService userImageService;
    @Autowired
    private ImageService imageService;
    @Autowired
    private RedisService redisService;

    @Override
    public List<DeviceAndStatusVO> getToClientFriendAndStatusList(Long userId, Integer userType, Integer mapType) {
        //获取用户关联的好友
        List<ClientUserRelate> clientUserRelates = clientUserRelateService.getByUserId(userId);
        //查询关联好友的手机设备信息
        List<Long> deviceIds = clientUserRelates.stream()
                .map(ClientUserRelate::getDeviceId)
                .collect(Collectors.toList());
        if (deviceIds.isEmpty()) {
            return Collections.emptyList();
        }
        //昵称
        Map<Long, String> nickNameMap = clientUserRelates.stream()
                .filter(relate -> relate.getNickName() != null)
                .collect(Collectors.toMap(ClientUserRelate::getTargetUserId, ClientUserRelate::getNickName, (v1,v2)->v2));
        List<Device> devices = deviceService.selectByDeviceIds(deviceIds);
        List<DeviceAndStatusVO> deviceTree = BeanUtil.copyToList(devices, DeviceAndStatusVO.class);
        //查询设备状态
        List<CarStatus> statusByCarIds = new ArrayList<>();
        try{
            statusByCarIds = this.getStatusByDeviceIds(deviceIds, mapType);
        }catch (Exception e){
            log.warn("webApi查询设备状态异常，deviceIds={}", deviceIds);
        }
        Map<Long, ToClientCarStatusVo> statusMap = new HashMap<>(statusByCarIds.size() + 1);
        if (!statusByCarIds.isEmpty()) {
            List<ToClientCarStatusVo> toClientCarStatusVos = BeanUtil.copyToList(statusByCarIds, ToClientCarStatusVo.class);
            for (ToClientCarStatusVo toClientCarStatusVo : toClientCarStatusVos) {
                toClientCarService.handlePhoneMotionStatus(toClientCarStatusVo);
            }
            statusMap = toClientCarStatusVos.stream()
                    .collect(Collectors.toMap(ToClientCarStatusVo::getCarId, Function.identity()));
        }
        //查询好友信息
        List<Long> friendIds = clientUserRelates.stream()
                .map(ClientUserRelate::getTargetUserId)
                .collect(Collectors.toList());
        List<ToClientUser> toClientUsers = toClientUserService.selectByUserIds(friendIds);
        List<ToClientUserInfoVo> toClientUserInfoVos = BeanUtil.copyToList(toClientUsers, ToClientUserInfoVo.class);
        Map<Long, ToClientUserInfoVo> userMap = toClientUserInfoVos.stream().collect(Collectors.toMap(ToClientUserInfoVo::getUserId, Function.identity()));
        Map<Long, ClientUserRelate> deviceMap = clientUserRelates.stream()
                .collect(Collectors.toMap(ClientUserRelate::getDeviceId, Function.identity()));
        //拼装数据
        for (int i = 0; i < deviceTree.size(); i++) {
            DeviceAndStatusVO toClientTreeDeviceVo = deviceTree.get(i);
            Device device = devices.get(i);
            toClientTreeDeviceVo.setDeviceId(device.getId());
            toClientTreeDeviceVo.setActiveTime(DateUtil.formatDateTime(device.getActiveTime()));
            toClientTreeDeviceVo.setServiceTime(DateUtil.formatDateTime(device.getServiceTime()));
            toClientTreeDeviceVo.setPlatformTime(DateUtil.formatDateTime(device.getPlatformTime()));
            toClientTreeDeviceVo.setSimNO(device.getSimNo());
            toClientTreeDeviceVo.setToClientUserId(device.getUserId());
            toClientTreeDeviceVo.setCarStatusVo(statusMap.get(toClientTreeDeviceVo.getDeviceId()));
            toClientTreeDeviceVo.setNickName(nickNameMap.get(toClientTreeDeviceVo.getUserId()));

            //返回的是好友是否主动绑定当前登录用户，这里的的关系是当前用户的，需要取反
            toClientTreeDeviceVo.setInitiator(deviceMap.get(device.getId()).getInitiator() == 1 ? 0 : 1);
            ToClientUserInfoVo toClientUserInfoVo = userMap.get(toClientTreeDeviceVo.getToClientUserId());
            if (!Objects.isNull(toClientUserInfoVo)) {
                toClientTreeDeviceVo.setToClientUserName(toClientUserInfoVo.getUserName());
                toClientTreeDeviceVo.setLinkPhone(toClientUserInfoVo.getLinkPhone());
                String userImageId = userImageService.getUserImageId(UserConstant.ACCOUNT_CLIENT_USER, device.getUserId());
                String userImageUrl = imageService.getUrlByImageId(userImageId);
                toClientTreeDeviceVo.setImageURL(userImageUrl);
                toClientTreeDeviceVo.setRealName(toClientUserInfoVo.getName());
            }
            toClientTreeDeviceVo.setSceneType(SceneTypeEnum.PHONE.getSceneType());
            toClientTreeDeviceVo.setIsInvalidity(deviceMap.get(device.getId()).getStatus());
            if (!toClientTreeDeviceVo.getUserId().equals(userId)) {
                toClientTreeDeviceVo.setListType(FriendListEnum.FRIEND.getType());
            } else {
                toClientTreeDeviceVo.setListType(FriendListEnum.MYSELF.getType());
            }
        }
        //设置过期时间及判断返回的位置
        setExpService(mapType, deviceTree, deviceMap);
        return deviceTree;
    }

    @Override
    public List<ToClientCarStatusVo> getToClientFriendStatusList(Long userId, Integer mapType) {
        //获取用户关联的好友
        List<ClientUserRelate> clientUserRelates = clientUserRelateService.getByUserId(userId);
        //查询关联好友的手机设备信息
        List<Long> deviceIds = clientUserRelates.stream()
                .map(ClientUserRelate::getDeviceId)
                .collect(Collectors.toList());
        if (deviceIds.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, ClientUserRelate> deviceIdToEffectiveness = clientUserRelates.stream()
                .filter(clientUserRelate -> !clientUserRelate.getUserId().equals(clientUserRelate.getTargetUserId()))
                .collect(Collectors.toMap(ClientUserRelate::getDeviceId, Function.identity()));

        //查询设备状态
        List<CarStatus> statusByCarIds = new ArrayList<>();
        try{
            statusByCarIds = this.getStatusByDeviceIds(deviceIds, mapType);
        }catch (Exception e){
            log.warn("webApi查询设备状态异常，deviceIds={}", deviceIds);
        }
        if (!statusByCarIds.isEmpty()) {
            List<ToClientCarStatusVo> toClientCarStatusVos = BeanUtil.copyToList(statusByCarIds, ToClientCarStatusVo.class);
            for (ToClientCarStatusVo toClientCarStatusVo : toClientCarStatusVos) {
                toClientCarService.handlePhoneMotionStatus(toClientCarStatusVo);
                ClientUserRelate clientUserRelate = deviceIdToEffectiveness.get(toClientCarStatusVo.getCarId());
                if(Objects.nonNull(clientUserRelate) && CarExpiredConstant.CAR_EXPIRED_YES.equals(clientUserRelate.getEffectiveness())){
                    setExpPosition(mapType, toClientCarStatusVo, clientUserRelate);
                }
            }
            return toClientCarStatusVos;
        }
        return Collections.emptyList();
    }

    private List<CarStatus> getStatusByDeviceIds(List<Long> deviceIds, Integer mapType) {
        List<Device> devices = deviceService.selectByDeviceIds(deviceIds);
        if (CollectionUtil.isEmpty(devices)) {
            return Collections.emptyList();
        }
        Map<Long, String> deviceIdImeiMap = devices.stream().collect(Collectors.toMap(Device::getId, Device::getImei, (v1, v2) -> v2));

        List<String> hashIds = devices.stream()
                .map(Device::getImei)
                .map(RedisConstant::getTerHashId)
                .collect(Collectors.toList());

        List<CarStatus> carStatuses = new ArrayList<>();
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
        fieldList.add(RedisConstant.REDIS_TER_STOP);
        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
        fieldList.add(RedisConstant.REDIS_TER_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        fieldList.add(RedisConstant.TIME_ACC_CHANGE);
        fieldList.add(RedisConstant.REDIS_TER_RUN);
        fieldList.add(RedisConstant.STEP_NUMBER);
        fieldList.add(RedisConstant.SCENE_TYPE);
        fieldList.add(RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX);

//		Map<String, Map<String, String>> result= redisService.getByHashIdsSlave(hashIds, fieldList);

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

        if (result.size() == 0) {
            return carStatuses;
        }

        for (Long deviceId : deviceIds) {
            String imei = deviceIdImeiMap.get(deviceId);
            Map<String, String> dataMap = result.get(RedisConstant.getTerHashId(imei));
            if (dataMap == null) {
                log.warn("redis无车辆信息数据deviceId=" + deviceId);
                continue;
            }
            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
            String stopTimeString = dataMap.get(RedisConstant.REDIS_TER_STOP);
            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
            String typeString = dataMap.get(RedisConstant.REDIS_TER_TYPE);
            String onlineString = dataMap.get(RedisConstant.REDIS_TER_ONLINE);
            String accChange = dataMap.get(RedisConstant.TIME_ACC_CHANGE);
            String isRun = dataMap.get(RedisConstant.REDIS_TER_RUN);
            String stepNumber = dataMap.get(RedisConstant.STEP_NUMBER);
            String sceneType = dataMap.get(RedisConstant.SCENE_TYPE);
            String remoteOffline = dataMap.get(RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX);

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
                log.warn("redis有定位，无心跳，异常数据，deviceId=" + deviceId);
                continue;
            }
            //有定位,有心跳
            if (!positiontStringBlank && !heartTimeStringBlank) {
                position = JSONObject.parseObject(positionString, Position.class);
            }

            if (position == null) {
                log.warn("redis查询定位数据异常，deviceId=" + deviceId);
                continue;
            }

            CarStatus carStatus = new CarStatus();

            /**校准*/
            calibrateService.calPosition(position, mapType);

            /**状态数据*/
            carStatus.setCarId(deviceId);
            carStatus.setOnline(0);
            carStatus.setPointTime(Long.parseLong(position.getPointDt()));
            if (stopTimeString != null) {
                carStatus.setStaticTime(Long.parseLong(stopTimeString));
            } else {
                log.debug("redis查询车辆状态，stopTime异常，使用定位时间代替，deviceId=" + deviceId);
                carStatus.setStaticTime(Long.parseLong(position.getPointDt()));
            }
            carStatus.setHeartTime(Long.parseLong(heartTimeString));
            /**默认是有线*/
            boolean wireless = false;
            if (typeString != null) {
                String[] field = typeString.split(",");
                if (field.length == 2) {
                    wireless = Integer.parseInt(field[1]) == 1;
                    carStatus.setWireless(wireless);
                    carStatus.setMachineType(Integer.parseInt(field[0]));
                }
            }

            /**无线设备就是30分钟，有线设备就是10分钟*/
            if (wireless) {
                carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < 1800000 ? 1 : 0);
            } else {
                carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < 600000 ? 1 : 0);
            }


            if (StringUtil.isNotBlank(onlineString)) {
                carStatus.setOnline(Integer.valueOf(onlineString));
            } else if (!heartTimeStringBlank) {
                log.warn("redis车辆无在线状态，deviceId=" + deviceId + "心跳时间=" + DateTimeUtil.dateTimeToString(new Date(Long.valueOf(heartTimeString))));
            }
            // 部分设备自定义离线时长处理，通过预警开关控制
            int offLineSwitchValue = getOffLineSwitchValue(carStatus.getImei());
            if(offLineSwitchValue > 0){
                carStatus.setOnline((Math.abs(System.currentTimeMillis() - carStatus.getHeartTime())) < offLineSwitchValue * 60000 ? 1 : 0);
            }

            carStatus.setPointType(position.getPointType());

            String exData = position.getExData();

            carStatus.setLon(position.getLon());
            carStatus.setLat(position.getLat());
            carStatus.setLonc(position.getLonc());
            carStatus.setLatc(position.getLatc());
            carStatus.setSpeed(position.getSpeed());
            if(StringUtil.isNotEmpty(isRun)){
                carStatus.setRun(Integer.valueOf(isRun));
            }

            //根据最后一次定位包的上传时间与当前时间判定，超过3分钟无定位包上传（速度更新），则平台强制显示速度为0
            long interval = System.currentTimeMillis() - Long.parseLong(position.getPointDt());
            if(interval > 3 * 1000 * 60){
                isRun = "0";
            }

            // 2021-10-12 改为获取Redis中的运动状态
            if(StringUtil.isEmpty(isRun) || "0".equals(isRun)){
                carStatus.setOrginalSpeed(position.getSpeed());
                carStatus.setSpeed(0);
            }
//				if ((Math.abs(System.currentTimeMillis() - carStatus.getStaticTime())) > PlatformConstant.min * 60000) { //静止min以上 ，手动至速度为零
//					carStatus.setOrginalSpeed(position.getSpeed());
//					carStatus.setSpeed(0);
//				}

            // 无线设备和filterAccMachineIds没有ACC
            // 避免设备类型切换后历史ACC数据的影响
            if (wireless || MachineTypeID.filterAccMachineIds.contains(carStatus.getMachineType())) {
                accChange = null;
            }

            //新网关的exData字段中不存在st， 给拼接上
            if (StringUtil.isNotBlank(accChange) && accChange.contains(",")) {
                String[] accArry = accChange.split(",");
                carStatus.setAccStatus(Integer.parseInt(accArry[1]));
                if("1".equals(onlineString)){
                    /*User user = (User) SecurityUtils.getSubject().getPrincipal();
                    int seconds = DateTimeUtil.getSeconds(accArry[0], DateTimeUtil.getUTCNowTime());
                    String accDuration=TimeUtil.getDateTimeString(seconds, user.getLang());*/
                    long number=DateTimeUtil.StringToNumber(accArry[0]);
                    carStatus.setAccTime(number);
                }
                //0表示acc 关，1表示acc开速度为0, 2表示acc开速度不为0
                exData = exData + ";st=" + DateTimeUtil.StringToNumber(accArry[0]) / 1000;


                // 获取怠速开关
                boolean idleOpen = false;
                String alarmSwitchStr = redisService.get(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);
                if(StringUtil.isNotEmpty(alarmSwitchStr)){
                    List<CarAlarmSwitch> carAlarmSwitches = JSONArray.parseArray(alarmSwitchStr, CarAlarmSwitch.class);
                    for (CarAlarmSwitch carAlarmSwitch : carAlarmSwitches) {
                        if(carAlarmSwitch.getType().equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN)){
                            idleOpen = carAlarmSwitch.getIsOpen();
                        }
                    }
                }

                // 怠速状态显示
                // 1.怠速开关开启； 2. 静止且ACC状态为开；3.定位状态不是未定位 4.超过3分钟
                if(idleOpen
                        &&"1".equals(accArry[1])
                        && carStatus.getSpeed() == 0
                        && !PointTypeEnum.UKNOW.getCode().equals(position.getPointType())){
                    Long idleTime = DateTimeUtil.StringToNumber(accArry[0]) < carStatus.getStaticTime()
                            ? carStatus.getStaticTime()
                            : DateTimeUtil.StringToNumber(accArry[0]);
                    //怠速超过3分钟才算
                    if(System.currentTimeMillis() - idleTime > 3 * 60 * 1000){
                        exData += ";idleTime=" + idleTime;
                    }

                }
//					// 若需要改成怠速， 则在acc 为 off 的时候将 停止时间赋予st即可， 网关已经做了停止时间，直接用就行
//					if (accArry[1].equals("1")) {
//						exData = exData + ";st=" + carStatus.getStaticTime()/ 1000;
//					} else {
//						exData = exData + ";st=" + DateTimeUtil.StringToNumber(accArry[0])/1000;
//					}
            }else if(StringUtil.isBlank(accChange)){
                carStatus.setAccStatus(-1);
                if(exData!=null){
                    String[] split = exData.split(";");
                    for (String s : split) {
                        if ("s=0".equals(s) || "s=1".equals(s)) {
                            exData = exData.replace(s, "");
                        }
                    }
                }
            }
            carStatus.setDir(position.getDir());
            carStatus.setStatus(position.getStatus());
            carStatus.setAlarm(position.getAlarm());
            carStatus.setExData(exData);

            //手机定位
            if(StringUtil.isNotEmpty(sceneType)){
                carStatus.setSceneType(Integer.valueOf(sceneType));
                if(carStatus.getSceneType() == 1){
                    //手机定位才有步数
                    carStatus.setStepNumber(StringUtil.isNotEmpty(stepNumber) ? Integer.valueOf(stepNumber) : null);
                }
            }

            // 远程开关机状态
            if (Objects.isNull(remoteOffline) || remoteOffline.equals(RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO)) {
                // redis没有field，或者为0时则表示设备远程开机
                carStatus.setRemoteOfflineState(1);
            } else if (remoteOffline.equals(RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES)) {
                // field为1时则表示设备远程关机
                carStatus.setRemoteOfflineState(0);
            }

            // 设防/撤防状态
            carStatus.setDefenceStatus(PositionStatusConstant.DEFENCE_SETTING_NO);
            String status = position.getStatus();
            if (Objects.nonNull(position.getStatus()) && status.contains(PositionStatusConstant.DEFENCE_SETTING_YES)) {
                carStatus.setDefenceStatus(PositionStatusConstant.DEFENCE_SETTING_YES);
            }

            carStatuses.add(carStatus);
        }
        return carStatuses;
    }

    private int getOffLineSwitchValue(String imei){
        String carSwitchesString = redisService.get(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);

        List<CarAlarmSwitch> carAlarmSwitchList = new ArrayList<>(0);
        if(StringUtil.isNotBlank(carSwitchesString)) {//初始化状态redis中没有值
            carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
            //用户自定义值
            for(CarAlarmSwitch carAlarmSwitch:carAlarmSwitchList) {
                if(Objects.equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE_JUDGMENT, carAlarmSwitch.getType())
                        && CharSequenceUtil.isNotEmpty(carAlarmSwitch.getValue())){
                    return Integer.parseInt(carAlarmSwitch.getValue());
                }
            }
        }
        return 0;
    }

    private void setExpService(Integer mapType, List<DeviceAndStatusVO> deviceTree, Map<Long, ClientUserRelate> deviceMap) {
        ClientCarFunctionDto clientCarFunctionDto = new ClientCarFunctionDto();
        //排序，重要！
        Collections.sort(deviceTree);
        for (DeviceAndStatusVO deviceAndStatusVO : deviceTree) {
            ClientUserRelate clientUserRelate = deviceMap.get(deviceAndStatusVO.getDeviceId());
            if (clientUserRelate.getInitiator() == 1) {
                //绑定发起方，查询自己的设备的过期时间
                if (clientUserRelate.getUserId().equals(clientUserRelate.getTargetUserId())) {
                    clientCarFunctionDto = clientCarFunctionService.selectUnionServerTime(clientUserRelate.getDeviceId(), FunctionIdConstant.phone_service_relate);
                }
                if (!Objects.isNull(clientCarFunctionDto)) {
                    String expTime = DateUtil.formatDateTime(clientCarFunctionDto.getExpireTime());
                    deviceAndStatusVO.setExpTime(expTime);
                    deviceAndStatusVO.setExpired(clientUserRelate.getEffectiveness());
                    deviceAndStatusVO.setServiceStatus(1);
                } else {
                    //服务未激活
                    deviceAndStatusVO.setServiceStatus(2);
                }
            } else {
                //被绑定，查询好友的设备过期时间
                ClientCarFunctionDto friendClientCarFunction = clientCarFunctionService.selectUnionServerTime(deviceAndStatusVO.getDeviceId(), FunctionIdConstant.phone_service_relate);
                if (!Objects.isNull(friendClientCarFunction)) {
                    String expTime = DateUtil.formatDateTime(friendClientCarFunction.getExpireTime());
                    deviceAndStatusVO.setExpTime(expTime);
                    deviceAndStatusVO.setExpired(clientUserRelate.getEffectiveness());
                    deviceAndStatusVO.setServiceStatus(1);
                } else {
                    //服务未激活
                    deviceAndStatusVO.setServiceStatus(2);
                }

            }
            //当前设备所属用户不是自己and（好友关联服务过期or好友状态失效）设置最后点位
            if(deviceAndStatusVO.getListType() != 0
                    &&(CarExpiredConstant.CAR_EXPIRED_YES.equals(deviceAndStatusVO.getExpired())
                    || 1 == deviceAndStatusVO.getIsInvalidity())){
                setExpPosition(mapType, deviceAndStatusVO.getCarStatusVo(), clientUserRelate);
            }
        }
    }

    /**
     * 设置过期后的经纬度
     * @param mapType 地图类型
     * @param carStatusVo 车辆状态
     * @param clientUserRelate 好友关联关系
     */
    private void setExpPosition(Integer mapType, ToClientCarStatusVo carStatusVo, ClientUserRelate clientUserRelate) {
        //服务过期则传最后一个点位并且将状态置为离线
        ClientExpirePosition clientExpirePosition = clientExpirePositionService.selectByRelateId(clientUserRelate.getId());
        if (Objects.isNull(carStatusVo)) {
            return;
        }
        carStatusVo.setOnline(0);
        if (!Objects.isNull(clientExpirePosition)) {
            carStatusVo.setLon(clientExpirePosition.getExpireLastLon());
            carStatusVo.setLat(clientExpirePosition.getExpireLastLat());
            CoordinateDto coordinate = calibrateService.calCoordinate(carStatusVo.getLat(), carStatusVo.getLon(), mapType);
            carStatusVo.setLonc(coordinate.getLonc());
            carStatusVo.setLatc(coordinate.getLatc());
        } else {
            carStatusVo.setLon(null);
            carStatusVo.setLonc(null);
            carStatusVo.setLat(null);
            carStatusVo.setLatc(null);
        }
    }

    @Override
    public DeviceAndStatusVO getToClientFriendAndStatus(Long userId, Long deviceId, Integer mapType) {
        //设备信息
        Device device = deviceService.selectById(deviceId);
        DeviceAndStatusVO deviceAndStatusVO = BeanUtil.copyToEntity(device, DeviceAndStatusVO.class);
        deviceAndStatusVO.setActiveTime(DateUtil.formatDateTime(device.getActiveTime()));
        deviceAndStatusVO.setServiceTime(DateUtil.formatDateTime(device.getServiceTime()));
        deviceAndStatusVO.setPlatformTime(DateUtil.formatDateTime(device.getPlatformTime()));
        deviceAndStatusVO.setToClientUserId(device.getUserId());
        deviceAndStatusVO.setUserId(device.getUserId());
        deviceAndStatusVO.setDeviceId(device.getId());
        deviceAndStatusVO.setSceneType(1);
        //好友关系
        ClientUserRelate clientUserRelate = clientUserRelateService.selectByUserIdAndDeviceId(userId, deviceId);
        deviceAndStatusVO.setNickName(clientUserRelate.getNickName());

        deviceAndStatusVO.setInitiator(clientUserRelate.getInitiator() == 1 ? 0 : 1);
        //好友信息
        ToClientUser friendInfo = toClientUserService.getByUserId(device.getUserId());
        deviceAndStatusVO.setToClientUserName(friendInfo.getUserName());
        deviceAndStatusVO.setLinkPhone(friendInfo.getLinkPhone());
        deviceAndStatusVO.setRealName(friendInfo.getName());
        String userImageId = userImageService.getUserImageId(UserConstant.ACCOUNT_CLIENT_USER, device.getUserId());
        String userImageUrl = imageService.getUrlByImageId(userImageId);
        deviceAndStatusVO.setImageURL(userImageUrl);
        deviceAndStatusVO.setIsInvalidity(clientUserRelate.getStatus());
        //状态信息
        ArrayList<Long> deviceIds = new ArrayList<>();
        deviceIds.add(deviceId);
        try{
            List<CarStatusDto> statusByDeviceIds = carStatusService.getStatusByDeviceIds(deviceIds, mapType);
            if (!CollUtil.isEmpty(statusByDeviceIds)) {
                CarStatusDto carStatus = statusByDeviceIds.get(0);
                deviceAndStatusVO.setCarStatusVo(BeanUtil.copyToEntity(carStatus, ToClientCarStatusVo.class));
            } else {
                deviceAndStatusVO.setCarStatusVo(new ToClientCarStatusVo());
            }
        }catch (Exception e){
            log.warn("获取车辆状态异常！deviceId={}", deviceId);
        }
        return deviceAndStatusVO;
    }

}
