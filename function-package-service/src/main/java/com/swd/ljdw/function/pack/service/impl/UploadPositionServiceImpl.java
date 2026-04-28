package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.constant.CustomPackageTypeConstant;
import com.swd.ljdw.function.pack.constant.FunctionStatusConstant;
import com.swd.ljdw.function.pack.constant.UploadTypeConstant;
import com.swd.ljdw.function.pack.entity.dto.mid.Device;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.function.CarFunction;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.VirtualOrderDTO;
import com.swd.ljdw.function.pack.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.function.pack.entity.pojo.phone.vo.PhoneAvailableFunc;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.ClientFriendService;
import com.swd.ljdw.function.pack.service.feign.ClientUserRelateService;
import com.swd.ljdw.function.pack.service.feign.ClientUserService;
import com.swd.ljdw.function.pack.service.feign.DeviceService;
import com.swd.ljdw.function.pack.service.mq.MQProducer;
import com.swd.ljdw.function.pack.util.CVSUtil;
import com.swd.ljdw.function.pack.util.ExcelUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author yanzu
 * @description 上传位置信息
 * @create 2023-06-26 14:24
 **/
@Service
public class UploadPositionServiceImpl implements UploadPositionService {

    @Autowired
    private MQProducer mqProducer;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private ClientUserRelateService clientUserRelateService;

    @Autowired
    private CarFunctionService carFunctionService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private ClientUserService clientUserService;

    @Autowired
    private ClientPackageService clientPackageService;

    @Autowired
    private ClientPayService clientPayService;

    @Autowired
    private ClientOrderService toClientClientOrderService;

    @Autowired
    private ClientImeiPackageUpdateRecordService imeiPackageUpdateRecordService;

    @Autowired
    private ClientFriendService clientFriendService;

    @Override
    public PhoneAvailableFunc getPhoneAvailableFunc(Long userId) {
        PhoneAvailableFunc availableFunc = new PhoneAvailableFunc();
        // 查询自己关联自己的记录
        ClientUserRelate userRelate = clientUserRelateService.selectByUserIdAndTargetUserId(userId, userId);
        if (Objects.nonNull(userRelate)){
            // 套餐状态是否失效（1.是 0.否）
            Integer effectiveness = userRelate.getEffectiveness();
            if (YesOrNoConstant.NO.compareTo(effectiveness) == 0){
                availableFunc.setRelateFriends(FunctionStatusConstant.ENLIGHTEN);

            }else {
                // 套餐状态失效，查自己的手机设备
                Device device = deviceService.selectPhoneByUserId(userId);
                // 查这台设备有没有手机定位套餐
                CarFunction carFunction = carFunctionService.getByCarId(device.getId());
                if (Objects.isNull(carFunction)) {
                    availableFunc.setRelateFriends(FunctionStatusConstant.ENLIGHTEN_NOT);
                } else {
                    availableFunc.setRelateFriends(FunctionStatusConstant.EXPIRE);
                }
            }
        }else {
            availableFunc.setRelateFriends(FunctionStatusConstant.EXPIRE);
        }
        //获取共可关联人数、已关联人数
        Long initiativeRelateFriends = clientFriendService.getInitiativeRelateFriends(userId);
        Long totalRelateCount = clientFriendService.getTotalRelateCount(userId);
        availableFunc.setRelatedCount(initiativeRelateFriends);
        availableFunc.setTotalRelatedCount(totalRelateCount);
        // 有效好友数量
        Long validNum = clientFriendService.countValidFriends(userId);
        // 失效好友数量
        Long failureNum = clientFriendService.countFailureFriends(userId);
        availableFunc.setEnableFriendCount(validNum);
        availableFunc.setDisableFriendCount(failureNum);
        return availableFunc;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, List<String>> settingPackage(TokenUser userToken, MultipartFile file, Long packId, Integer uploadType, String[] phones) {
        if (Objects.isNull(packId)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        List<String> filePhones = new ArrayList<>();
        if (UploadTypeConstant.FILE_UPLOAD.equals(uploadType)){
            filePhones = getFilePhone(file);
        }else {
            filePhones = Arrays.stream(phones).map(String::trim).distinct().collect(Collectors.toList());
        }
        //手机号去重
        filePhones = filePhones.stream().map(String::trim).distinct().collect(Collectors.toList());
        //返回
        Map<String, List<String>> resultMap = new HashMap<>();
        //不属于C端的手机号
        List<String> notBelongPhones = new ArrayList<>();
        //属于C端的手机号
        List<String> belongPhones = new ArrayList<>();
        //属于C端的deviceIds
        List<String> belongImeis = new ArrayList<>();
        Map<String, Long> maps = new HashMap<>();
        if (CollectionUtil.isNotEmpty(filePhones)) {
            List<ToClientUser> users = clientUserService.getListByPhone(filePhones);
            if (CollectionUtil.isNotEmpty(users)){
                belongPhones = users.stream().map(ToClientUser::getPhone).collect(Collectors.toList());
                for (String phone : filePhones) {
                    if (!belongPhones.contains(phone)) {
                        notBelongPhones.add(phone);
                    }else {
                        String imei = this.generateImei(phone);
                        String id = redisService.get(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_TER_ID);
                        if (StrUtil.isEmpty(id)){
                            Device device = deviceService.selectByImei(imei);
                            maps.put(imei,device.getId());
                        }else {
                            maps.put(imei,Long.valueOf(id));
                        }
                        belongImeis.add(imei);
                    }
                }
            }
        }
        ClientPackage aClientPackage = clientPackageService.getById(packId);
        if (Objects.isNull(aClientPackage) || ! CustomPackageTypeConstant.PHONE_POSITION.equals(aClientPackage.getPackType())) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        //套餐日志
        Long packageLogId = clientPayService.saveVirtualOrderPackageLog(aClientPackage);
        //生成虚拟订单
        VirtualOrderDTO virtualOrderDTO = toClientClientOrderService.generateVirtualOrder(belongImeis, packId, maps, packageLogId, aClientPackage);
        //记录套餐修改操作信息
        Long batchNo = imeiPackageUpdateRecordService.recordImeiPackageUpdateInfo(userToken,belongImeis,packId,virtualOrderDTO.getImeiAndOrderId(), null);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // 事务提交后操作
                //发送mq
                for (String busTradeNo : virtualOrderDTO.getBusTradeNos()) {
                    mqProducer.sendEndowPackageToQueue(RocketMQConstant.TOPIC_CLIENT_ENDOW_PACKAGE, busTradeNo);
                }
            }
        });
        if (notBelongPhones.size() > 0) {
            resultMap.put("手机号不属于C端，不予添加", notBelongPhones);
        }
        if (belongPhones.size() > 0) {
            resultMap.put("操作成功的手机号", belongPhones);
        }
        return resultMap;
    }

    private List<String> getFilePhone(MultipartFile file) {
        List<String> filePhones = new ArrayList<>();
        String originalFilename = file.getOriginalFilename();
        int lastIndexOf = originalFilename.lastIndexOf(".");
        if (lastIndexOf < 0 || !ExcelUtil.isExcelFile(originalFilename)) {
            throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
        }
        // 读取Excel数据获取imei
        if (file.getOriginalFilename().endsWith(".csv")) {
            filePhones = CVSUtil.readCVS(file);
        } else {
            filePhones = ExcelUtil.readExcel(file);
        }
        return filePhones;
    }

    public String generateImei(String phone) {
        return "9" + phone + "156";
    }

}
