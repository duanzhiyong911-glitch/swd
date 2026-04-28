package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Snowflake;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundQueryDto;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.MD5PasswordUtil;
import com.swd.ljdw.device.constant.BoundOperateTypeConstant;
import com.swd.ljdw.device.entity.dto.*;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.userCarBound.*;
import com.swd.ljdw.device.entity.pojo.vo.ToClientCarServiceVo;
import com.swd.ljdw.device.entity.pojo.vo.ValidCar;
import com.swd.ljdw.device.entity.pojo.vo.ValidImeiVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.device.feign.ToClientUserService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.ToClientUserCarBoundDao;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.util.*;
import com.swd.ljdw.device.util.validator.ValidatorUtils;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/1/16 10:06
 */
@Service
@Slf4j
public class ToClientUserCarBoundServiceImpl extends ServiceImpl<ToClientUserCarBoundDao, ToClientUserCarBound> implements ToClientUserCarBoundService {

    @Autowired
    private ToClientUserCarBoundDao toClientUserCarBoundDao;

    @Autowired
    private RedisService redisService;

    @Autowired
    @Lazy
    private ToClientCarService toClientCarService;
    @Autowired
    private ToClientUserService toClientUserService;
    @Autowired
    private ToClientTokenService toClientTokenService;

    @Autowired
    private ServiceProviderService serviceProviderService;
//
//    @Autowired
//    private ToClientUserDao toClientUserDao;

    @Autowired
    private CarService carService;

    @Autowired
    private MachineTypeService machineTypeService;

    @Autowired
    private ClientUserCarBoundRelationService clientUserCarBoundRelationService;

    @Autowired
    private ClientAmazonRelationService clientAmazonRelationService;

    @Autowired
    private UserService userService;

    @Autowired
    private ICarBoundLogService iCarBoundLogService;

    @Override
    public Boolean authUserCarBound(Long userId, Long carId) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("carId", carId);
        ToClientUserCarBound toClientUserCarBound = toClientUserCarBoundDao.authUserCarBound(params);
        if (Objects.isNull(toClientUserCarBound)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public List<Long> getCarIdsByUserId(Long userId) {
        return toClientUserCarBoundDao.getCarIdsByUserId(userId);
    }
    @Override
    public List<UserCarBoundForNickNameDto> getByUserId(Long userId){
        return toClientUserCarBoundDao.getByUserId(userId);
    }


    @Override
    public Integer updateByUserIdAndCarId(Long userId, Long carId, String nickName) {
        return toClientUserCarBoundDao.updateByUserIdAndCarId(userId, carId, nickName);
    }

    @Override
    public String getNickName(Long userId, Long carId) {
        return toClientUserCarBoundDao.getNickName(userId, carId);
    }

    @Override
    public void equipmentTransferUpdateServiceProvider(Long targetServiceUserId,Long carId,Long carOldServiceUserId) {
        // 获取目标服务商id
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(targetServiceUserId);
        Long targetServiceProviderId = null;
        if (Objects.nonNull(serviceProviderDTO)){
            targetServiceProviderId = serviceProviderDTO.getId();
        }else {
            // 尝试获取上级服务商
            targetServiceProviderId = getSupServiceProviderId(targetServiceUserId, targetServiceProviderId);
        }
        // 获取设备未修改前的设备服务商id
        ServiceProviderDTO providerDTO = serviceProviderService.selectByBisUserId(carOldServiceUserId);
        Long carOldServiceProviderId = null;
        if (Objects.nonNull(providerDTO)){
            carOldServiceProviderId = providerDTO.getId();
        } else {
            // 尝试获取上级服务商
            carOldServiceProviderId = getSupServiceProviderId(carOldServiceUserId, carOldServiceProviderId);
        }
        // 查询绑定该设备的C端用户信息
        LambdaQueryWrapper<ToClientUserCarBound> queryWrapper = Wrappers.lambdaQuery(ToClientUserCarBound.class);
        queryWrapper.eq(ToClientUserCarBound::getCarId,carId)
                .eq(ToClientUserCarBound::getIsBound,1);
        ToClientUserCarBound toClientUserCarBound = toClientUserCarBoundDao.selectOne(queryWrapper);
        if (Objects.isNull(toClientUserCarBound)){
            LogUtil.info("设备id:{},未绑定手机用户");
            return;
        }
        ToClientUser userinfo = toClientUserService.getByUserId(toClientUserCarBound.getUserId());
        if (!Objects.isNull(userinfo)){
            // 如果绑定该设备的c端用户所属服务商是当前设备服务商，则更新当前用户服务商为目标服务商
            if (userinfo.getServiceUserId().equals(carOldServiceProviderId)){
                ToClientUser clientUser = new ToClientUser();
                clientUser.setUserId(userinfo.getUserId());
                clientUser.setServiceUserId(targetServiceProviderId);
                toClientUserService.updateServiceUserId(clientUser);
                LogUtil.info("设备id:{} 为c端用户：{} 第一台绑定设备，c端用户服务商id更新为该设备最新服务商id：{}", carId,
                        userinfo.getUserId(), targetServiceProviderId);
            } else {
                LogUtil.info("设备id:{} 不是c端用户:{} 绑定的首台设备，不做处理", carId, userinfo.getUserId());
            }
        }
    }

    @Override
    public Integer validBoundCar(Long userId) {
        List<UserCarBoundForNickNameDto> byUserId = toClientUserCarBoundDao.getByUserId(userId);
        if (CollectionUtils.isEmpty(byUserId)){
            return YesOrNoConstant.NO;
        }else {
            return YesOrNoConstant.YES;
        }
    }

    @Override
    public ValidImeiVo validImei(String imei) {
        if (Objects.isNull(imei)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        ValidImeiVo validImeiVo = new ValidImeiVo();
        validImeiVo.setValidImei(YesOrNoConstant.NO);
        // 不属于C端的设备不支持绑定
        ToClientCarServiceVo carServiceVo = toClientCarService.getToClientCarIdByImei(imei);
        if (Objects.nonNull(carServiceVo)) {
            validImeiVo.setValidImei(YesOrNoConstant.YES);
            validImeiVo.setCarId(carServiceVo.getCarId());
        }
        return validImeiVo;
    }

    @Override
    public ValidCar validCarId(String imei) {
        if (Objects.isNull(imei)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        ValidCar validCar = new ValidCar();
        validCar.setValidCar(YesOrNoConstant.NO);
        CarDto car = carService.getByImei(imei);
        if (Objects.isNull(car)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 已绑定其他账号的设备无法再绑定
        ToClientUserCarBound boundCar = toClientUserCarBoundDao.getBoundCarByCarId(car.getCarId());
        if (Objects.nonNull(boundCar)) {
            validCar.setValidCar(YesOrNoConstant.YES);
        }
        return validCar;
    }

    @Nullable
    private Long getSupServiceProviderId(Long userId, Long carServiceProviderId) {
        if (Objects.isNull(carServiceProviderId)){
            UserDto userInfo = userService.getByUserId(userId);
            String[] userIds = userInfo.getParentLink().split("\\.");
            for (int i = 1; i < userIds.length; i++) {
                String userIdStr = userIds[i];
                ServiceProviderDTO parentServiceInfoDTO = serviceProviderService.selectByBisUserId(Long.valueOf(userIdStr));
                if(!Objects.isNull(parentServiceInfoDTO)){
                    carServiceProviderId = parentServiceInfoDTO.getId();
                    break;
                }
            }
        }
        return carServiceProviderId;
    }

    //    @Override
//    public List<ToClientTreeCar> getCarsByUserId(Long userId) {
//        return toClientUserCarBoundDao.getCarsByUserId(userId);
//    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void boundCar(ToClientUserCarBoundDto boundDto, ToClientUser tokenUser) {
        Long userId = boundDto.getUserId();
        String imei = boundDto.getImei();
        // imei号格式错误
        if (Boolean.FALSE.equals(ImeiUtil.isImei(imei))) {
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        // 不属于C端的设备不支持绑定
        ToClientCarServiceVo carServiceVo = toClientCarService.getToClientCarIdByImei(imei);
        if (Objects.isNull(carServiceVo)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        Long carId = carServiceVo.getCarId();
        if (Objects.isNull(carId)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        // 已绑定其他账号的设备无法再绑定
        ToClientUserCarBound boundCar = toClientUserCarBoundDao.getBoundCarByCarId(carId);
        if (Objects.nonNull(boundCar)&& !userId.equals(boundCar.getUserId())) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }else if(Objects.nonNull(boundCar)){
            //设备已绑定，请勿重复添加
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }


        boundDto.setCarId(carId);
        ToClientUserCarBound userCarBound;
        // 新增
        userCarBound = ToClientUserCarBound.builder()
                .userId(userId)
                .carId(carId)
                .isBound(1)
                .createTime(DateTimeUtil.getUTCNowTime())
                .updateTime(DateTimeUtil.getUTCNowTime())
                .build();
        toClientUserCarBoundDao.insert(userCarBound);
        //修改用户所属的服务商
        if(tokenUser.getServiceUserId() == null || tokenUser.getServiceUserId() == 1){
            ServiceProviderDTO provider = serviceProviderService.getServiceProviderByImei(imei);
            tokenUser.setServiceUserId(Objects.nonNull(provider) ? provider.getId() : UserConstant.SUPER_ADMIN_NUM);
            int res = toClientUserService.updateServiceUserId(tokenUser);
            if (res != 1) log.warn("用户id:{},修改用户所属的服务商异常：tokenUser={}", userId, JSON.toJSONString(tokenUser));
        }
        // 设备绑定日志表新增记录
        insertBoundLog(imei, BoundOperateTypeConstant.BOUND, tokenUser);
        //数据库更新后，也更新Redis中的值
        tokenUser.setCarId(carId);
        toClientTokenService.setToClientUser(tokenUser.getToken(), tokenUser);
        // 绑定设备关联用户，用于告警开关和推送
        redisService.add(RedisUtil.getUserBoundCarKey(carId), String.valueOf(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void abroadBoundCar(ToClientUserCarBoundDto boundDto, ToClientUser tokenUser) {
        Long userId = boundDto.getUserId();
        String imei = boundDto.getImei();
//        if (StringUtil.isEmpty(boundDto.getAmazonOrder())){
//            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
//        }
//        ClientUserCarBoundRelationVo clientUserCarBoundRelationVo = clientUserCarBoundRelationService.selectByAmazonOrder(boundDto.getAmazonOrder());
//        if (clientUserCarBoundRelationVo == null || StringUtil.isEmpty(clientUserCarBoundRelationVo.getAmazonOrder())){
//            throw new BaseException(DeviceErrorType.NUMBER_NOT_EXIST);
//        }
//        ClientAmazonRelationVo clientAmazonRelationVo = clientAmazonRelationService.selectByAmazonImei(imei);
//        if (clientAmazonRelationVo != null){
//            throw new BaseException(DeviceErrorType.DEVICE_IS_BIND);
//        }
        // imei号格式错误
        if (Boolean.FALSE.equals(ImeiUtil.isImei(imei))) {
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        // 不属于C端的设备不支持绑定
        ToClientCarServiceVo carServiceVo = toClientCarService.getToClientCarIdByImei(imei);
        if (Objects.isNull(carServiceVo)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        Long carId = carServiceVo.getCarId();
        if (Objects.isNull(carId)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        // 已绑定其他账号的设备无法再绑定
        ToClientUserCarBound boundCar = toClientUserCarBoundDao.getBoundCarByCarId(carId);
        if (Objects.nonNull(boundCar)) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
        boundDto.setCarId(carId);
        ToClientUserCarBound userCarBound;
        // 新增
        userCarBound = ToClientUserCarBound.builder()
                .userId(userId)
                .carId(carId)
                .isBound(1)
                .createTime(DateTimeUtil.getUTCNowTime())
                .updateTime(DateTimeUtil.getUTCNowTime())
                .build();
        toClientUserCarBoundDao.insert(userCarBound);

//        //添加 carId imei号  TODO 这里应该是插入
//        String currentTime = DateUtil.formatDateTime(new Date());
//        ClientAmazonRelationDto clientAmazonRelationDto = new ClientAmazonRelationDto();
//        clientAmazonRelationDto.setId(new Snowflake().nextId());
//        clientAmazonRelationDto.setAmazonId(clientUserCarBoundRelationVo.getId());
//        clientAmazonRelationDto.setCarId(carId);
//        clientAmazonRelationDto.setImei(imei);
//        clientAmazonRelationDto.setCreateTime(currentTime);
//        clientAmazonRelationDto.setUpdateTime(currentTime);
//
//        clientAmazonRelationService.insert(clientAmazonRelationDto);

        //修改用户所属的服务商 todo 刷数据，旧数据需添加用户的第一台设备的所属服务商
        if(tokenUser.getServiceUserId() == null || tokenUser.getServiceUserId() == 1){
//            Long serviceUserIdByCarId = carService.getServiceUserIdByCarId(carId);
            Long serviceUserIdByCarId = 0L;
            tokenUser.setServiceUserId(serviceUserIdByCarId);
            int res = toClientUserService.updateServiceUserId(tokenUser);
            if (res != 1) log.warn("用户id:{},修改用户所属的服务商异常：tokenUser={}", userId, JSON.toJSONString(tokenUser));
        }
        // 设备绑定日志表新增记录
        insertBoundLog(imei, BoundOperateTypeConstant.BOUND, tokenUser);
        //数据库更新后，也更新Redis中的值
        tokenUser.setCarId(carId);
        toClientTokenService.setToClientUser(tokenUser.getToken(), tokenUser);
        // 绑定设备关联用户，用于告警开关和推送
        redisService.add(RedisUtil.getUserBoundCarKey(carId), String.valueOf(userId));
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unboundCar(ToClientUserCarUnboundDto unboundDto, ToClientUser tokenUser) {
        String uuid = unboundDto.getUuid();
        String phone = unboundDto.getPhone();
        String verificationCode = unboundDto.getVerificationCode();
        String imei = unboundDto.getImei();
        String email = unboundDto.getEmail();
        //userName可能是邮箱或手机号
        String userName = phone != null ? phone : email;
        ToClientUser toClientUser = toClientUserService.getByUserName(userName);
        // 该用户不存在
        if (Objects.isNull(toClientUser)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // userName是手机号
        if(PhoneNumberUtil.checkPhoneNumber(userName)){
            // 手机验证码错误
            String cacheVerificationCode = redisService.get(RedisUtil.getSmsUuidKey(uuid, phone));
            if (StringUtil.isBlank(cacheVerificationCode) || !cacheVerificationCode.equals(verificationCode)) {
                throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
            }
        }
        // userName是邮箱
        if(ValidatorUtils.isEmail(userName)){
            // redis缓存key
            String emailUuidKey = RedisUtil.getEmailUuidKey(userName, uuid);
            String cacheVerificationCode = redisService.get(emailUuidKey);
            //传参邮箱和发验证码的邮箱不一致，或者验证码失效
            if (StringUtil.isBlank(cacheVerificationCode)) {
                throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
            }
            // 邮箱验证码错误
            if (!cacheVerificationCode.equals(verificationCode)) {
                throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
            }
        }
        ToClientCarServiceVo carServiceVo = toClientCarService.getToClientCarIdByImei(imei);
        // imei查不到设备抛异常
        if (Objects.isNull(carServiceVo)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long carId = carServiceVo.getCarId();

        ToClientUserCarBoundDto boundDto = ToClientUserCarBoundDto.builder()
                .userId(toClientUser.getUserId())
                .carId(carId)
                .build();
        ToClientUserCarBound dbUserCarBound = toClientUserCarBoundDao.getBoundCarByUserIdAndCarId(boundDto);
        if (Objects.isNull(dbUserCarBound)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 软删除
        ToClientUserCarBound userCarBound = BeanUtil.copyToEntity(dbUserCarBound, ToClientUserCarBound.class);
        userCarBound.setIsBound(0);
        userCarBound.setUpdateTime(DateTimeUtil.getUTCNowTime());
        toClientUserCarBoundDao.update(userCarBound);
        updateServiceUserId(toClientUser, carId);

        //亚马逊订单解绑  传入carId
        clientAmazonRelationService.unboundCarRelation(carId);

        // 设备绑定日志表新增记录
        insertBoundLog(imei, BoundOperateTypeConstant.UNBOUND, tokenUser);

        //数据库更新后，重新选择一台绑定设备更新Redis中的值，如果没有设备则为null
        ToClientUser redisUser = BeanUtil.copyToEntity(tokenUser, ToClientUser.class);
        List<Long> boundCarIds = toClientUserCarBoundDao.getCarIdsByUserId(tokenUser.getUserId());
        redisUser.setCarId(CollUtil.isNotEmpty(boundCarIds) ? boundCarIds.get(0) : null);
        redisUser.setServiceUserId(toClientUser.getServiceUserId());
        toClientTokenService.setToClientUser(tokenUser.getToken(), redisUser);
        // 解绑设备关联用户关系
        redisService.del(RedisUtil.getUserBoundCarKey(carId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void insertBoundLog(String imei, Integer operateType, ToClientUser tokenUser){
        // 设备绑定日志表新增记录
        CarDto byImei = carService.getByImei(imei);
        MachineType byMachineTypeId = machineTypeService.getByMachineTypeId(byImei.getMachineType());
        CarBoundLogInsertDTO logInsertDTO = CarBoundLogInsertDTO.builder()
                .imei(imei)
                .machineType(byMachineTypeId.getMachineTypeName())
                .machineName(byImei.getMachineName())
                .operateType(operateType)
                .build();
        iCarBoundLogService.insert(logInsertDTO, tokenUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchUpdate(List<Long> carIds, Long userId, Integer isBound, String updateTime) {
        return toClientUserCarBoundDao.batchUpdate(carIds, userId, isBound, updateTime);
    }

    @Override
    public ToClientUserCarBound getBoundCarByCarId(Long carId) {
        return toClientUserCarBoundDao.getBoundCarByCarId(carId);
    }

//    @Override
//    public ToClientUser getBoundUserByCarId(Long carId) {
//        return toClientUserCarBoundDao.getBoundUserByCarId(carId);
//    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unboundCarByServiceProvider(ClientServiceProviderCarUnboundDto carUnboundDto, ToClientUser tokenUser) {
        String clientUserName = carUnboundDto.getClientUserName();
        // 该字段目前前端传进来的是B端用户id，即tuser表的userId和client_service_provider的bis_user_id
        Long serviceProviderId = carUnboundDto.getServiceProviderId();
        String imei = carUnboundDto.getImei();
        ToClientUser toClientUser = toClientUserService.getByUserName(clientUserName);
        ToClientCarServiceVo carServiceVo = toClientCarService.getToClientCarIdByImei(imei);
        // B端用户id查用户
        UserDto byUserId = userService.getByUserId(serviceProviderId);
        if (null == byUserId){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 转换成C端用户
        ToClientUser serviceUser = BeanUtil.copyToEntity(byUserId, ToClientUser.class);

        Long carId = carServiceVo.getCarId();
        ToClientUserCarBoundDto boundDto = ToClientUserCarBoundDto.builder()
                .userId(toClientUser.getUserId())
                .carId(carId)
                .build();
        ToClientUserCarBound dbUserCarBound = toClientUserCarBoundDao.getBoundCarByUserIdAndCarId(boundDto);
        if (Objects.isNull(dbUserCarBound)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 软删除
        ToClientUserCarBound userCarBound = BeanUtil.copyToEntity(dbUserCarBound, ToClientUserCarBound.class);
        userCarBound.setIsBound(0);
        userCarBound.setUpdateTime(DateTimeUtil.getUTCNowTime());
        toClientUserCarBoundDao.update(userCarBound);

        // 设备绑定日志表新增记录
        insertBoundLog(imei, BoundOperateTypeConstant.UNBOUND, serviceUser);

        //亚马逊订单解绑  传入carId
        clientAmazonRelationService.unboundCarRelation(carId);

        //更新服务商
        updateServiceUserId(toClientUser, carId);
        List<Long> boundCarIds = toClientUserCarBoundDao.getCarIdsByUserId(toClientUser.getUserId());
        //token不为空时更新
        if(!Objects.isNull(tokenUser)){
            tokenUser.setCarId(CollUtil.isNotEmpty(boundCarIds) ? boundCarIds.get(0) : null);
            tokenUser.setServiceUserId(toClientUser.getServiceUserId());
            toClientTokenService.setToClientUser(toClientUser.getToken(), tokenUser);
        }
        // 解绑设备关联用户关系
        redisService.del(RedisUtil.getUserBoundCarKey(carId));

        LogUtil.info("服务商解绑手机用户的设备，服务商id（即B端用户id）={}，手机用户={}，imei={}", serviceProviderId, clientUserName, imei);
    }

    /**
     * 修改用户服务商
     * @param toClientUser C端用户
     * @param carId 解绑的目标设备
     */
    private void updateServiceUserId(ToClientUser toClientUser, Long carId) {
        int res = 0;
        //修改用户所属服务商
//        Long serviceUserIdByCarId = carService.getServiceUserIdByCarId(carId);
        Long serviceUserIdByCarId = 0L;
        if (Objects.isNull(serviceUserIdByCarId)){
            CarDto byCarId = carService.getByCarId(carId);
            // 如果服务商为空，代表是进销商，获取上级服务商
            serviceUserIdByCarId = getSupServiceProviderId(byCarId.getUserId(), serviceUserIdByCarId);
        }
        if(toClientUser.getServiceUserId() == null || toClientUser.getServiceUserId().equals(serviceUserIdByCarId)){
            //获取该用户的所有绑定设备的升序列表
            List<Long> carIdsByUserId = toClientUserCarBoundDao.getCarIdsByUserId(toClientUser.getUserId());
            if(!carIdsByUserId.isEmpty()){
//                Long newServiceUserId = carService.getServiceUserIdByCarId(carIdsByUserId.get(0));
                Long newServiceUserId = 0L;
                if (Objects.isNull(newServiceUserId)){
                    CarDto byCarId = carService.getByCarId(carIdsByUserId.get(0));
                    // 如果服务商为空，代表是进销商，获取上级服务商
                    newServiceUserId = getSupServiceProviderId(byCarId.getUserId(), newServiceUserId);
                }
                toClientUser.setServiceUserId(newServiceUserId);
                res = toClientUserService.updateServiceUserId(toClientUser);
            }else {
                toClientUser.setServiceUserId(UserConstant.SUPER_ADMIN_NUM);
                res = toClientUserService.updateServiceUserId(toClientUser);
            }
            if (res != 1) log.warn("用户id:{},修改用户所属的服务商异常", toClientUser.getUserId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RelateUserDto relateUser(ToClientRelateUserDto boundDto, ToClientUser carUser) {
        verifyRelate(boundDto,carUser);
        RelateUserDto clientUser = register(boundDto,carUser);
        if (clientUser.getFlag()){
            toClientUserService.registerAfter(clientUser.getUserId(),clientUser.getUserName());
        }
        ToClientUserCarBound userCarBound = ToClientUserCarBound.builder()
                .userId(clientUser.getUserId())
                .carId(carUser.getUserId())
                .isBound(1)
                .createTime(DateTimeUtil.getUTCNowTime())
                .updateTime(DateTimeUtil.getUTCNowTime())
                .build();
        toClientUserCarBoundDao.insert(userCarBound);
        // 构建手机用户
        ToClientUser phoneUser = new ToClientUser();
        phoneUser.setUserId(clientUser.getUserId());
        phoneUser.setUserType(UserConstant.ACCOUNT_CLIENT_USER);
        phoneUser.setUserName(boundDto.getPhone());
        phoneUser.setLinkPhone(boundDto.getPhone());
        // 设备绑定日志表新增记录
        insertBoundLog(carUser.getUserName(), BoundOperateTypeConstant.BOUND, phoneUser);
        return clientUser;
    }

    @Override
    public List<ToClientUserCarBound> getBoundUserByCarIdList(List<Long> carIds) {
        return toClientUserCarBoundDao.getBoundUserByCarIdList(carIds);
    }

    @Override
    public Long getBoundUserIdByCarId(Long carId) {
        return toClientUserCarBoundDao.getBoundUserIdByCarId(carId);
    }

    @Override
    public List<ToClientUserCarBound> getBoundList(RemoteClientUserCarBoundQueryDto queryDto) {
        LambdaQueryWrapper<ToClientUserCarBound> queryWrapper = Wrappers.lambdaQuery(ToClientUserCarBound.class);
        queryWrapper.eq(ToClientUserCarBound::getUserId, queryDto.getUserId());
        queryWrapper.eq(ToClientUserCarBound::getIsBound, 1);
        if (CollUtil.isNotEmpty(queryDto.getCarIds())) {
            queryWrapper.in(ToClientUserCarBound::getCarId, queryDto.getCarIds());
        }
        return toClientUserCarBoundDao.selectList(queryWrapper);
    }

    private RelateUserDto register(ToClientRelateUserDto boundDto, ToClientUser carUser) {
        ToClientUser user = toClientUserService.getUserByPhone(boundDto.getPhone());
        RelateUserDto returnUser = null;
        if (Objects.nonNull(user)){
            //更新服务商
            Long serviceUserId = user.getServiceUserId();
            if(UserConstant.SUPER_ADMIN_NUM.compareTo(serviceUserId) == 0){
                ServiceProviderDTO provider = serviceProviderService.getServiceProviderByImei(carUser.getUserName());
                if (Objects.nonNull(provider)){
                    ToClientUser newUser = ToClientUser.builder()
                            .userId(user.getUserId())
                            .serviceUserId(provider.getId())
                            .updateTime(DateTimeUtil.getUTCNowTime())
                            .build();
                    toClientUserService.updateSelective(newUser);
                }
            }
            returnUser = RelateUserDto.builder().userId(user.getUserId())
                    .userName(user.getUserName())
                    .flag(Boolean.FALSE)
                    .build();
            return returnUser;
        }
        //获取服务商id
        ServiceProviderDTO provider = serviceProviderService.getServiceProviderByImei(carUser.getUserName());
        user = ToClientUser
                .builder()
                .userId(new Snowflake().nextId())
                .serviceUserId(Objects.nonNull(provider) ? provider.getId() : UserConstant.SUPER_ADMIN_NUM)
                .userName(boundDto.getPhone())
                .userType(UserConstant.ACCOUNT_CLIENT_USER)
                .password(MD5PasswordUtil.MD5("123456"))
                .name("")
                .linkMan("")
                .linkPhone(boundDto.getPhone())
                .invitationCode(RandomGeneratorUtil.generateRandomString(8))
                .email("")
                .address("")
                .remark("")
                .deleted(YesOrNoConstant.NO)
                .createTime(DateTimeUtil.getUTCNowTime())
                .updateTime(DateTimeUtil.getUTCNowTime())
                .build();
        toClientUserService.insert(user);
        returnUser = RelateUserDto.builder().userId(user.getUserId())
                .userName(user.getUserName())
                .password("123456")
                .flag(Boolean.TRUE)
                .build();
        return returnUser;
    }

    private void verifyRelate(ToClientRelateUserDto boundDto, ToClientUser user) {
        // 手机号码不合法
        if (!PhoneNumberUtil.checkPhoneNumber(boundDto.getPhone())) {
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        // 验证码错误
        String cacheVerificationCode = redisService.get(RedisUtil.getSmsUuidKey(boundDto.getUuid(), boundDto.getPhone()));
        if (StringUtil.isBlank(cacheVerificationCode) || !cacheVerificationCode.equals(boundDto.getVerificationCode())) {
            throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
        }
        ToClientUserCarBoundDto carBoundDto = ToClientUserCarBoundDto.builder().carId(user.getUserId()).build();
        ToClientUserCarBound boundCarByUserIdAndCarId = toClientUserCarBoundDao.getBoundCarByUserIdAndCarId(carBoundDto);
        if (Objects.nonNull(boundCarByUserIdAndCarId)) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }

    }
}
