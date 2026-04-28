package com.swd.ljdw.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.FunctionIdConstant;
import com.swd.ljdw.commons.constant.PositionStatusConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.HomePageOrderMatchConstant;
import com.swd.ljdw.device.entity.dto.*;
import com.swd.ljdw.device.entity.pojo.ClientFunctionLevel;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.vo.*;
import com.swd.ljdw.device.feign.impl.ClientFunctionLevelService;
import com.swd.ljdw.device.service.OrderLogService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.RemoteControlService;
import com.swd.ljdw.device.service.ToClientInstructionService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.ImeiUtil;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @Description C端APP-指令
 * @Author ZCone
 * @Since 2022/11/12 11:12
 */
@Service
public class ToClientInstructionServiceImpl implements ToClientInstructionService {

    @Autowired
    private RedisService redisService;

    @Autowired
    private RemoteControlService remoteControlService;

    @Autowired
    private OrderLogService orderLogService;
    @Autowired
    private ClientFunctionLevelService clientFunctionLevelService;

    @Override
    public ToClientOnlineStateVo getCarOnlineState(String imei) {
        ToClientOnlineStateVo onlineStateVo = new ToClientOnlineStateVo();
        String onlineState = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_REMOTE_OFFLINE_PREFIX);
        if (Objects.isNull(onlineState) || onlineState.equals(RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO)) {
            // redis没有field，或者为0时则表示设备远程开机
            onlineStateVo.setOnlineState(1);
        } else if (onlineState.equals(RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES)) {
            // field为1时则表示设备远程关机
            onlineStateVo.setOnlineState(0);
        }
        return onlineStateVo;
    }

    @Override
    public ToClientSerNoVo sendInstruction(ToClientInstructionDto instructionDto) {
        RemoteControl remoteControl = BeanUtil.copyToEntity(instructionDto, RemoteControl.class);
        remoteControl.setReissueInstructions(true);
        RemoteControlResDto remoteControlVo = remoteControlService.control(remoteControl);
        return BeanUtil.copyToEntity(remoteControlVo, ToClientSerNoVo.class);
    }

    @Override
    public ToClientInstructionVo pollInstructionResult(String serNO, Integer controlType) {
        RemoteControl remoteControl = remoteControlService.getControlRes(serNO);
        if (remoteControl != null && controlType != null && controlType != 0) {
            remoteControl.setParamValue(null);
        }
        ToClientInstructionVo instructionVo = BeanUtil.copyToEntity(remoteControl, ToClientInstructionVo.class);
        return instructionVo;
    }

    @Override
    public ToClientInstructionLogVo getInstructionList(Long carId, String orderValue) {
        List<String> orderValueList = JSONObject.parseArray(orderValue, String.class);

        Boolean redisFlag = Boolean.FALSE;
        String hashId = RedisConstant.CLIENT_INSTRUCTION_PREFIX + carId;
        // 临时处理，为首页轮询工作模式指令做缓存
        if (CollUtil.isNotEmpty(orderValueList) && orderValueList.size() == 1) {
            if (HomePageOrderMatchConstant.orderMatch(orderValueList.get(0))) {
                redisFlag = Boolean.TRUE;
            }
        }
        if (redisFlag) {
            String orderRedis = redisService.get(hashId);
            if (CharSequenceUtil.isNotBlank(orderRedis)) {
                return Objects.equals(orderRedis, "{}") ? null : JSON.parseObject(orderRedis, ToClientInstructionLogVo.class);
            }
        }
        OrderLogDto log = orderLogService.getLastLog(carId, orderValueList);
        ToClientInstructionLogVo logVo = BeanUtil.copyToEntity(log, ToClientInstructionLogVo.class);
        if (redisFlag) {
            if (Objects.nonNull(logVo)) {
                redisService.setNx(hashId, JSON.toJSONString(logVo), 5, TimeUnit.MINUTES);
            } else {
                redisService.setNx(hashId, "{}", 5, TimeUnit.MINUTES);
            }
        }
        return logVo;
    }

    @Override
    public ToClientPointDurationVo getPointDuration(Long carId) {
        List<ClientFunctionLevel> clientFunctionLevels = clientFunctionLevelService.getFuncParamByFuncCode(carId, FunctionIdConstant.func_location_duration, DateTimeUtil.getUTCNowTime());
        // 定位间隔取最小值，默认为10s
        Integer pointInterval = clientFunctionLevels.stream()
                .mapToInt(ClientFunctionLevel::getParam)
                .min()
                .orElse(10);
        return new ToClientPointDurationVo(pointInterval);
    }

    @Override
    public ToClientPoilStatusVo getPoilStatus(String imei) {
        if (!ImeiUtil.isImei(imei)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        String positionString = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_POS);
        String heartTimeString = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_PKGDT);

        boolean positionStringBlank = StringUtil.isBlank(positionString) || positionString.equalsIgnoreCase("null");
        boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || heartTimeString.equalsIgnoreCase("null");
        // 未激活设备
        if (positionStringBlank && heartTimeStringBlank) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 无定位数据，有心跳
        if (positionStringBlank) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 有定位，无心跳，异常数据
        if (heartTimeStringBlank) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 有定位,有心跳
        Position position = JSONObject.parseObject(positionString, Position.class);
        if (position == null) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }

        String status = position.getStatus();
        int resultStatus = 0;
        ToClientPoilStatusVo poilStatusVo = new ToClientPoilStatusVo();
        if (StringUtil.isNotBlank(status) && status.contains(PositionStatusConstant.FUEL_AND_POWER_OUTAGE_STATUS)) {
            resultStatus = 1;
        }
        poilStatusVo.setPoilStatus(resultStatus);
        return poilStatusVo;
    }

    @Override
    public PageVO<ToClientInstructionOrderLogVo> getList(TokenUser userToken, ToClientOrderLogReqDto toClientOrderLogReqDto) {


        if (StringUtil.isBlank(toClientOrderLogReqDto.getSearch())) {
            toClientOrderLogReqDto.setSearch(null);
        }
        OrderLogReq params = BeanUtil.copyToEntity(toClientOrderLogReqDto, OrderLogReq.class);

        Integer count = orderLogService.getListCount(userToken, params);
        List<ToClientInstructionOrderLogVo> orderLogs = new ArrayList<>(count + 1);

        if (count > 0) {
            // 翻译由B端完成
            List<OrderLogDto> list = orderLogService.getList(userToken, params);
            orderLogs.addAll(BeanUtil.copyToList(list, ToClientInstructionOrderLogVo.class));
        }
//        List<ToClientInstructionOrderLogVo> list=BeanUtil.copyToList(orderLogs, ToClientInstructionOrderLogVo.class);
        PageVO<ToClientInstructionOrderLogVo> pageVO=new PageVO<>();
        pageVO.setData(orderLogs);
        pageVO.setTotal(count);
        return pageVO;
    }


    @Override
    public ClientDefenceStatusVo getDefenceStatus(String imei) {
        if (!ImeiUtil.isImei(imei)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        String positionString = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_POS);
        String heartTimeString = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_LAST_PKGDT);

        boolean positionStringBlank = StringUtil.isBlank(positionString) || positionString.equalsIgnoreCase("null");
        boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || heartTimeString.equalsIgnoreCase("null");
        // 未激活设备
        if (positionStringBlank && heartTimeStringBlank) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 无定位数据，有心跳
        if (positionStringBlank) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 有定位，无心跳，异常数据
        if (heartTimeStringBlank) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 有定位,有心跳
        Position position = JSONObject.parseObject(positionString, Position.class);
        if (position == null) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }

        ClientDefenceStatusVo defenceStatusVo = new ClientDefenceStatusVo();
        defenceStatusVo.setDefenceStatus(PositionStatusConstant.DEFENCE_SETTING_NO);
        String status = position.getStatus();
        if (Objects.nonNull(position.getStatus()) && status.contains(PositionStatusConstant.DEFENCE_SETTING_YES)) {
            defenceStatusVo.setDefenceStatus(PositionStatusConstant.DEFENCE_SETTING_YES);
        }
        return defenceStatusVo;
    }

}
