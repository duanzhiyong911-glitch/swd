package com.swd.ljdw.location.service.impl;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.swd.ljdw.api.pojo.alarm.RemoteAisimApiResDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.po.PositionTotalArchive;
import com.swd.ljdw.location.entity.pojo.openApi.AiSimParamDto;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.service.AisimLocationService;
import com.swd.ljdw.location.service.AlarmService;
import com.swd.ljdw.location.service.CalibrateService;
import com.swd.ljdw.location.service.PositionTotalArchiveService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * @author zcone
 */
@Slf4j
@Service
public class AisimLocationServiceImpl implements AisimLocationService {

    @Autowired
    private CarService carService;

    @Autowired
    private CalibrateService calibrateService;

    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;

    @Autowired
    private AlarmService alarmService;

    private static final String URL = "http://open.zhiheiot.com/api/Car/gps_sync";

    @Override
    public void processLocation(Position position) {
        AiSimParamDto paramDto = new AiSimParamDto();
        String imei = position.getImei();
        paramDto.setImei(imei);
        CarDto car = carService.getByImei(imei);
        if (Objects.isNull(car)) {
            log.error("设备信息为空，暂不推送");
            return;
        }
        if (Objects.nonNull(car.getMachineName())) {
            paramDto.setCar_plate(car.getMachineName());
        }
        paramDto.setPoint_time(position.getPointDt());
        paramDto.setPoint_type(position.getPointType().toString());
        /**校准*/
        calibrateService.calPosition(position, MapConstant.MAP_BAIDU);
        paramDto.setLon(position.getLon().toString());
        paramDto.setLat(position.getLat().toString());
        paramDto.setLonc(position.getLonc().toString());
        paramDto.setLatc(position.getLatc().toString());
        paramDto.setSpeed(position.getSpeed().toString());
        paramDto.setDir(position.getDir().toString());
        if (StrUtil.isNotBlank(position.getStatus())) {
            paramDto.setStatus(Integer.parseInt(position.getStatus()));
        }
        paramDto.setStop_time(position.getStopTime());
        // 累计里程，只拿累计到昨天的归档里程数据
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectByImei(imei);
        if (Objects.nonNull(positionTotalArchive)) {
            paramDto.setMileage(positionTotalArchive.getMileages().toString());
        }
        paramDto.setSignal_mile(position.getSignalMile().toString());
        paramDto.setIs_stop(checkIsStop(position));
        if (StrUtil.isNotBlank(position.getRemark())) {
            paramDto.setRemark(position.getRemark());
        }
        // 通过用户ID拿到appId、appKey
        List<RemoteAisimApiResDto> apiResDtoList = alarmService.getByEntId(car.getEntId());
        if (CollectionUtils.isEmpty(apiResDtoList)) {
            log.info("艾信推送，获取不到用户的推送渠道，imei={}", imei);
            return;
        }
        processSendAiSimApi(paramDto, apiResDtoList);
    }

    private void processSendAiSimApi(AiSimParamDto paramDto, List<RemoteAisimApiResDto> apiResDtoList) {
        for (RemoteAisimApiResDto remoteAisimApiResDto : apiResDtoList) {
            paramDto.setAppid(remoteAisimApiResDto.getAppId());
            paramDto.setNonce_str(UUID.randomUUID().toString().replace("-", ""));
            String handledParam = handleParam(JSON.toJSONString(paramDto), remoteAisimApiResDto.getApiKey());
            String sign = DigestUtil.md5Hex(handledParam).toUpperCase();
            paramDto.setSign(sign);
            String response = HttpUtil.post(URL, JSON.parseObject(JSON.toJSONString(paramDto)));
            log.info("艾信网络能源推送加密定位信息：{},返回结果：{}", paramDto, response);
        }
    }

    private String handleParam(String reqParamJson, String apiKey) {
        // 解析JSON
        JsonObject jsonObject = JsonParser.parseString(reqParamJson).getAsJsonObject();

        // 使用TreeMap对参数按照ASCII字典顺序排序
        Map<String, String> sortedParams = new TreeMap<>();

        // 处理顶级参数
        for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            sortedParams.put(entry.getKey(), entry.getValue().getAsString());
        }

        // 构建格式化的字符串
        StringBuilder formattedString = new StringBuilder();
        boolean firstParam = true;
        for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
            if (!firstParam) {
                formattedString.append("&");
            }
            formattedString.append(entry.getKey()).append("=").append(entry.getValue());
            firstParam = false;
        }
        formattedString.append("&key=").append(apiKey);
        return formattedString.toString();
    }

    /**
     * 停留点判断
     * @param position 定位数据
     * @return Boolean
     */
    private Integer checkIsStop(Position position) {
        if (position.getSpeed() == 0 || position.getStopTime() == 0) {
            return 1;
        } else {
            return 0;
        }
    }
}
