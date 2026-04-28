package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ShardingIdHandlerUtil;
import com.swd.ljdw.device.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.device.entity.dto.CarRenewOriginDto;
import com.swd.ljdw.device.entity.dto.CarRenewReqDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.mid.UserMsgDigestDto;
import com.swd.ljdw.device.entity.dto.res.RenewReadOverViewResDto;
import com.swd.ljdw.device.entity.po.CarRenew;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.business.CarRenewDto;
import com.swd.ljdw.device.entity.pojo.query.CarRenewReq;
import com.swd.ljdw.device.mapper.core.CarRenewDao;
import com.swd.ljdw.device.service.CarRenewService;
import com.swd.ljdw.device.feign.UserMsgDigestService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.HMapUtils;
import com.swd.ljdw.device.util.ListUtils;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author admin
 */
@Slf4j
@Service("carRenewService")
public class CarRenewServiceImpl implements CarRenewService {

    @Autowired
    private CarRenewDao carRenewDao;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private UserMsgDigestService userMsgDigestService;
    @Autowired
    private UserService userService;

    @Override
    public void insert(CarRenew carRenew) {

        String uuid = StringUtil.getSimpleUUID();
        carRenew.setDetailId(uuid);
        carRenewDao.insert(carRenew);
        //续费 生成摘要信息
        UserMsgDigestDto msgDigest = new UserMsgDigestDto();
        msgDigest.setTitle(carRenew.getMachineName());
        msgDigest.setCreateUTCTime(carRenew.getCreateTime());
        msgDigest.setReadFlag(Boolean.FALSE);
        msgDigest.setPrimaryKind(UserMsgDigestKindConstant.CAR_RENEW);
        msgDigest.setDetailId(uuid);
        msgDigest.setFkId(carRenew.getFkId());
        msgDigest.setFkIdType(carRenew.getFkIdType());
        //1 条续费
        msgDigest.setExData("1");
        userMsgDigestService.insert(msgDigest);
    }


    @Override
    public Integer insertBatch(List<CarRenewOriginDto> carRenews) {
        return carRenewDao.insertBatch(carRenews);
    }

    /**
     *
     * 站内消息通过detailId查询CarRenew消息详情
     */
    @Override
    public List<CarRenew> getRenewMsgByUuid(CarRenewReq params) {
        Map map = JSONObject.parseObject(JSONObject.toJSONString(params), HashMap.class);
        return carRenewDao.getRenewMsgByUuid(map);
    }


    @Override
    public Integer getRenewMsgCount(CarRenewReq params) {
        Map map = JSONObject.parseObject(JSONObject.toJSONString(params), HashMap.class);
        return carRenewDao.getRenewMsgCount(map);
    }

    /**
     * 获取用户续费记录总数
     *
     * @author: saiuna
     * @Date: 2020/11/12  12:05
     */
    @Override
    public Integer getRenewListCount(CarRenewReqDto params) {
        Map map = JSON.parseObject(JSON.toJSONString(params), HashMap.class);
        return carRenewDao.getByUserIdCount(map);
    }

    /**
     * 获取用户续费记录
     *
     * @author: saiuna
     * @Date: 2020/11/12  12:07
     */
    @Override
    public List<CarRenew> getRenewList(CarRenewReqDto params) {
        Map map = JSON.parseObject(JSON.toJSONString(params), HashMap.class);
        return carRenewDao.getByUserId(map);
    }

    /**
     * 获取续费记录的未读数量
     * @author: saiuna
     * @Date: 2020/11/12  12:38
     */
    @Override
    public Integer getRenewUnReadCount(CarRenewReq params) {
        Map map = JSONObject.parseObject(JSONObject.toJSONString(params), HashMap.class);
        return carRenewDao.getRenewUnReadCount(map);
    }

    @Override
    public Integer getRenewCount(CarRenewReq params) {
        Map map = JSONObject.parseObject(JSONObject.toJSONString(params), HashMap.class);
        return carRenewDao.getRenewCount(map);
    }

    /**
     * 将该用户下的未读续费记录设置为已读
     *
     * @author: saiuna
     * @Date: 2020/11/12  12:09
     */
    @Override
    public void updateRenewRead(TokenUser user) {
        carRenewDao.updateRenewRead(Objects.requireNonNull(new HMapUtils().put("userId", user.getUserId())).put("userType", user.getUserType()));
    }

    /**
     * 获取续费记录概览信息
     *
     * @param user
     * @author: saiuna
     * @Date: 2020/11/18  14:15
     */
    @Override
    public RenewReadOverViewResDto getRenewReadOverView(TokenUser user) {
        RenewReadOverViewResDto resDto = new RenewReadOverViewResDto(0, 0, null);
        if (Objects.isNull(user.getUserId())) {
            return resDto;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("fkId", user.getUserId());
        map.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        CarRenew lastRenew = carRenewDao.getLastByMap(map);
        if (lastRenew != null) {
            resDto.setTime(lastRenew.getCreateTime());
        }

        Integer allCount = carRenewDao.getRenewCount(map);
        if (allCount == 0) {
            return resDto;
        }
        resDto.setAllCount(allCount);

        Integer unReadCount = carRenewDao.getRenewUnReadCount(map);
        if (unReadCount == 0) {
            return resDto;
        }
        resDto.setUnReadCount(unReadCount);

        return resDto;
    }

    @Override
    public void syncSave(List<CarRenew> carRenews) {
        if (CollectionUtils.isEmpty(carRenews)) {
            return;
        }
        MqMsg<List<CarRenew>> mqMsg = new MqMsg<>();
        mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_RECORD_NOTICE);
        mqMsg.setData(carRenews);
        mQProducer.sendCarRenewQueue(RocketMQConstant.TOPIC_CAR_RENEW, JSONObject.toJSONString(mqMsg));
    }

    @Override
    public void handleBatch(List<CarRenewOriginDto> renews) {
        if (CollectionUtils.isEmpty(renews)) {
            return;
        }
        List<UserMsgDigestDto> msgDigestList = new ArrayList<>(renews.size());
        for (CarRenewOriginDto carRenew : renews) {
            String digestId = ShardingIdHandlerUtil.genUserMsgDigestId(carRenew.getFkId(), carRenew.getFkIdType(), UserMsgDigestKindConstant.CAR_RENEW);
            carRenew.setDetailId(digestId);

            //续费 生成摘要信息
            UserMsgDigestDto msgDigest = new UserMsgDigestDto();
            msgDigest.setDigestId(digestId);
            msgDigest.setTitle(carRenew.getMachineName());
            msgDigest.setCreateUTCTime(carRenew.getCreateTime());
            msgDigest.setReadFlag(Boolean.FALSE);
            msgDigest.setPrimaryKind(UserMsgDigestKindConstant.CAR_RENEW);
            msgDigest.setDetailId(digestId);
            msgDigest.setFkId(carRenew.getFkId());
            msgDigest.setFkIdType(carRenew.getFkIdType());
            //1 条续费
            msgDigest.setExData("1");
            msgDigestList.add(msgDigest);
        }

        List<List<CarRenewOriginDto>> subRenewList = ListUtils.subList(renews, 120);
        for (List<CarRenewOriginDto> carRenews : subRenewList) {
            this.insertBatch(carRenews);
        }
        List<List<UserMsgDigestDto>> subList = ListUtils.subList(msgDigestList, 200);
        for (List<UserMsgDigestDto> msgDigests : subList) {
            userMsgDigestService.insertBatch(msgDigests);
        }
    }

    @Override
    public void handleBatch(CarRenewDto carRenewDto) {
        if (carRenewDto == null || carRenewDto.getUserId() == null || carRenewDto.getUserType() == null || CollectionUtils.isEmpty(carRenewDto.getCarRenews())) {
            log.error("<<< 记录批量续费通知参数异常-----------{} >>>", carRenewDto.toString());
            return;
        }
        Long userId = carRenewDto.getUserId();
        Integer userType = FkIdType.fromUserType(carRenewDto.getUserType());

        // 业务 其中receiver 作为car的userId 使用
        List<CarRenewOriginDto> userCarRenewList = new ArrayList<>();
        List<CarRenewOriginDto> opearterRenewList = new ArrayList<>();
        Map<Long, UserDto> userMap = new HashMap<>();

        for (CarRenewOriginDto carRenew : carRenewDto.getCarRenews()) {
            Long carUserId = carRenew.getFkId();
            //1、 产生一条消息给操作人
            carRenew.setFkId(userId);
            carRenew.setFkIdType(userType);
            opearterRenewList.add(carRenew);
            if (StringUtil.isNotBlank(carRenew.getServiceTime())) {
                continue;
            }

            //2、imei（终端）用户 没有设置用户到期时才记录
            CarRenewOriginDto renewImei = new CarRenewOriginDto();
            BeanUtils.copyProperties(carRenew, renewImei);
            renewImei.setFkId(carRenew.getCarId());
            System.out.println(renewImei.getFkId());
            renewImei.setFkIdType(UserConstant.USER_TYPE_CAR);
            userCarRenewList.add(renewImei);

            //3、 越级 充值(设备持有者)
            if (!userId.equals(carUserId)) {
                UserDto byUserId;
                if (userMap.containsKey(carUserId)) {
                    byUserId = userMap.get(carUserId);
                } else {
                    byUserId = userService.getByUserId(carUserId);
                    if (byUserId != null) {
                        userMap.put(carUserId, byUserId);
                    }
                }

                if (byUserId != null) {
                    CarRenewOriginDto crossRenew = new CarRenewOriginDto();
                    BeanUtils.copyProperties(carRenew, crossRenew);
                    crossRenew.setFkId(byUserId.getUserId());
                    crossRenew.setFkIdType(FkIdType.fromUserType(byUserId.getUserType()));
                    userCarRenewList.add(crossRenew);
                }
            }
        }

        //notice normal user / imei user
        this.handleBatch(userCarRenewList);

        //notice operater
        String uuid= StringUtil.getSimpleUUID();
        opearterRenewList.forEach(carRenew -> carRenew.setDetailId(uuid));
        List<List<CarRenewOriginDto>> subRenewList = ListUtils.subList(opearterRenewList, 120);
        for (List<CarRenewOriginDto> carRenews : subRenewList) {
            this.insertBatch(carRenews);
        }
        CarRenewOriginDto renew = opearterRenewList.get(0);
        UserMsgDigestDto msgDigest = new UserMsgDigestDto();
        msgDigest.setTitle(renew.getMachineName());
        msgDigest.setCreateUTCTime(DateTimeUtil.getUTCNowTime());
        msgDigest.setReadFlag(Boolean.FALSE);
        msgDigest.setPrimaryKind(UserMsgDigestKindConstant.CAR_RENEW);
        msgDigest.setDetailId(uuid);
        msgDigest.setFkId(renew.getOpeartUserId());
        msgDigest.setFkIdType(renew.getFkIdType());
        //renew size
        msgDigest.setExData(opearterRenewList.size() + "");
        userMsgDigestService.insert(msgDigest);
    }

    @Override
    public void asyncSaveBatch(CarRenewDto carRenewDto) {
        if (carRenewDto == null || CollectionUtils.isEmpty(carRenewDto.getCarRenews())) {
            return;
        }
        MqMsg<CarRenewDto> mqMsg = new MqMsg<>();
        mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_RECORD_NOTICE_BATCH);
        mqMsg.setData(carRenewDto);
        mQProducer.sendCarRenewQueue(RocketMQConstant.TOPIC_CAR_RENEW, JSONObject.toJSONString(mqMsg));
    }

}