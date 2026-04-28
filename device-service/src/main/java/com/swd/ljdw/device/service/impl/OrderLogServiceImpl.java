package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.device.RemoteAttachmentReqDto;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.RemoteControlConstant;
import com.swd.ljdw.device.constant.RemoteControlMsg;
import com.swd.ljdw.device.convertor.OrderLogConvertor;
import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.entity.dto.OrderLogReq;
import com.swd.ljdw.device.entity.dto.req.OilCutLogRequestDto;
import com.swd.ljdw.device.entity.po.OrderLog;
import com.swd.ljdw.device.entity.pojo.business.VoiceControlDto;
import com.swd.ljdw.device.mapper.core.OrderLogDao;
import com.swd.ljdw.device.service.OrderLogService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service("orderLogService" )
public class OrderLogServiceImpl implements OrderLogService {
    @Autowired
    private OrderLogDao orderLogDao;
    @Autowired
    private RedisService redisService;
    @Autowired
    private RemoteControlMsg remoteControlMsg;

    @Override
    public void insert(OrderLogDto orderLogDto) {
        orderLogDao.insert(OrderLogConvertor.INSTANCE.savePoFromDto(orderLogDto));
    }

    @Override
    public void insertIntoBehavior(OrderLogDto orderLogDto) {
        orderLogDao.insertIntoBehavior(orderLogDto);
    }

    @Override
    public void update(String serNO, Integer state, String response) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("serNO", serNO);
        params.put("state", state);
        params.put("response", response);
        params.put("respTime", DateTimeUtil.getUTCNowTime());
        orderLogDao.update(params);
    }

    @Override
    public void updateBehavior(String serNO, Integer state, String response) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("serNO", serNO);
        params.put("state", state);
        params.put("response", response);
        params.put("respTime", DateTimeUtil.getUTCNowTime());
        orderLogDao.updateBehavior(params);
    }

    @Override
    public OrderLogDto getBySerNO(String serNO) {
        return orderLogDao.getBySerNO(serNO);
    }

    @Override
    public OrderLogDto getBySerNOFromBehavior(String serNO) {
        return orderLogDao.getBySerNOFromBehavior(serNO);
    }

    @Override
    public Integer queryByCarIdPageCount(Long carId) {
        return orderLogDao.queryByCarIdPageCount(carId);
    }

    @Override
    public List<OrderLogDto> queryByCarIdPage(Long carId, Integer rowCount, Integer pageNO) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("carId", carId);
        params.put("rowCount", rowCount);
        params.put("rowIndex", rowCount * (pageNO - 1));

        return orderLogDao.queryByCarIdPage(params);
    }

    @Override
    public Integer queryByUserPageCount(Integer fkIdType, Long fkId, List<Integer> orderTypes) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("fkIdType", fkIdType);
        params.put("fkId", fkId);
        params.put("orderTypes", StringUtil.getListString(orderTypes));

        return orderLogDao.queryByUserPageCount(params);
    }

    @Override
    public List<OrderLogDto> queryByUserPage(Integer fkIdType, Long fkId, List<Integer> orderTypes, Integer rowCount, Integer pageNO) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("fkIdType", fkIdType);
        params.put("fkId", fkId);
        params.put("orderTypes", StringUtil.getListString(orderTypes));
        params.put("rowCount", rowCount);
        params.put("rowIndex", rowCount * (pageNO - 1));

        return orderLogDao.queryByUserPage(params);
    }

    @Override
    public Integer getListCount(TokenUser userToken, OrderLogReq params) {
        Integer fkIdType = FkIdType.fromUserType(userToken.getUserType());
        return orderLogDao.getListCount(params, fkIdType, userToken.getUserId());
    }

    @Override
    public List<OrderLogDto> getList(TokenUser userToken, OrderLogReq params) {
        Integer fkIdType = FkIdType.fromUserType(userToken.getUserType());
        return orderLogDao.getList(params, fkIdType, userToken.getUserId());
    }

    @Override
    public Integer countList(TokenUser userToken, OrderLogReq params) {
        Integer fkIdType = FkIdType.fromUserType(userToken.getUserType());
        return orderLogDao.countList(params, fkIdType, userToken.getUserId());
    }

    @Override
    public void insertOnlineByRemote(VoiceControlDto controlDto) {
        OrderLogDto orderLog = new OrderLogDto();
        BeanUtils.copyProperties(controlDto, orderLog);
        orderLog.setOrderType(String.valueOf(controlDto.getControlType()));
        orderLog.setOrderValue(controlDto.getParamName());
        orderLog.setSendType(0);//在线指令
        orderLog.setSerNO(controlDto.getSerNO());
        orderLog.setState(RemoteControlConstant.STATE_CONTROL_SEND_NO);//未下发
        orderLog.setSendTime(DateTimeUtil.getUTCNowTime());
        @SuppressWarnings("unchecked" )
        Map<Object, Object> map = JSONObject.parseObject(controlDto.getParamKv(), Map.class);
        orderLog.setParamKeyValue(StringUtil.map2String(map));
        orderLog.setVoiceType(controlDto.getVoiceType());
        this.insert(orderLog);
    }

    @Override
    public void updateDeleteFlag(String serNo) {
        orderLogDao.updateDeleteFlag(serNo);
    }

    @Override
    public Integer queryPageCount(Integer userType, Long userId, String name) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userType", userType);
        params.put("userId", userId);
        params.put("name", name);

        return orderLogDao.queryPageCount(params);
    }

    @Override
    public void updateState(String serNO, Integer state) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("serNO", serNO);
        params.put("state", state);

        orderLogDao.updateState(params);
    }

    @Override
    public List<OrderLogDto> getBySerNOBatch(List<String> serNOs) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("serNOs", StringUtil.getArrayListString(serNOs));

        return orderLogDao.getBySerNOBatch(params);
    }

    @Override
    public OrderLogDto getTop1ByType(Integer fkIdType, Long fkId, List<Integer> orderTypes) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("fkIdType", fkIdType);
        params.put("fkId", fkId);
        params.put("orderTypes", StringUtil.getListString(orderTypes));

        return orderLogDao.getTop1ByType(params);
    }

    @Override
    public OrderLogDto getLastLog(Long carId, List<String> orderValueList) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("carId", carId);
        params.put("orderValueList", orderValueList);
        OrderLogDto log = OrderLogConvertor.INSTANCE.saveDtoFromPo(orderLogDao.getLastLog(params));
        if(Objects.nonNull(log)) {
            Map<String,String> map = StringUtil.string2Map(log.getParamKeyValue());
            // 开关机状态调整：从原来的指令记录表里获取->从网关定位包里获取
            String onlineStatus = map.get("status");
            if (Objects.nonNull(onlineStatus)) {
                String imei = log.getImei();
                String onlineState = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX);
                if (Objects.isNull(onlineState) || onlineState.equals(RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO)) {
                    // redis没有field，或者为0时则表示设备远程开机
                    onlineStatus = "1";
                } else if (onlineState.equals(RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES)) {
                    // field为1时则表示设备远程关机
                    onlineStatus = "0";
                }
                map.put("status", onlineStatus);
            }

            log.setParamKeyValue(null);
            log.setParamKv(map);
        }
        return log;
    }

    @Override
    public OrderLogDto getVoiceLastLog(Long carId, Integer state) {
        return OrderLogConvertor.INSTANCE.saveDtoFromPo(orderLogDao.getVoiceLastLog(carId, state));
    }

    @Override
    public void updateToOffline(String serNO,Integer state) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("serNO", serNO);
        params.put("state", state);

        orderLogDao.updateToOffline(params);
    }

    @Override
    public void updateAttachmentBatchId(RemoteAttachmentReqDto remoteAttachmentReqDto) {
        Map<String, Object> map = new HashMap<>();
        map.put("serNO", remoteAttachmentReqDto.getSerNO());
        map.put("state", remoteAttachmentReqDto.getState());
        map.put("respTime", remoteAttachmentReqDto.getRespTime());
        map.put("attachmentBatchId", remoteAttachmentReqDto.getAttachmentBatchId());
        orderLogDao.updateAttachmentBatchId(map);
    }

    @Override
    public Integer clearCopy(LocalDateTime startTime, Integer batchSize) {
        return orderLogDao.clearCopy(startTime, batchSize);
    }

    @Override
    public LocalDateTime getMinSendTimeByLimit(LocalDateTime startTime, Integer batchSize) {
        return orderLogDao.getMinSendTimeByLimit(startTime, batchSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void orderLogMigrate(LocalDateTime startTime, LocalDateTime endTime) {
        orderLogDao.backup(startTime, endTime);
        orderLogDao.delete(startTime, endTime);
    }

    @Override
    public IPage<OrderLogDto> queryPage(TokenUser tokenUser, String queryStr, Integer rowCount, Integer pageNO) {
        IPage<OrderLogDto> resPage = orderLogDao.queryPage(Page.of(pageNO, rowCount), queryStr, FkIdType.fromUserType(tokenUser.getUserType()), tokenUser.getUserId());
        List<OrderLogDto> records = resPage.getRecords();
        if (!CollectionUtils.isEmpty(records)) {
            remoteControlMsg.getRemoteMsg(tokenUser.getLang(), records);
        }
        return resPage;
    }

    @Override
    public OrderLog getOilCutLastLog(Integer controlTypeOil, Long carId, Integer state) {
        return orderLogDao.getOilCutLastLog(controlTypeOil,carId, state);
    }

    @Override
    public Page<OrderLog> getOilCutLogPage(Page<OrderLog> page, OilCutLogRequestDto oilCutLogRequestDto) {
        return orderLogDao.getOilCutLogPage(page, oilCutLogRequestDto);
    }
}
