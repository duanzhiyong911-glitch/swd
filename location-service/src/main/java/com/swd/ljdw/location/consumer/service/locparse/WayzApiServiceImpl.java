package com.swd.ljdw.location.consumer.service.locparse;

import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpException;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.location.config.WayzApiConfig;
import com.swd.ljdw.location.constant.CellParsingTypeEnum;
import com.swd.ljdw.location.entity.dto.comsumer.AddressParseDto;
import com.swd.ljdw.location.entity.dto.comsumer.LBSInfo;
import com.swd.ljdw.location.entity.dto.comsumer.WifiInfo;
import com.swd.ljdw.location.entity.dto.comsumer.wayz.*;
import com.swd.ljdw.location.entity.dto.position.Point;
import com.swd.ljdw.location.service.CalibrateService;
import com.swd.ljdw.location.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class WayzApiServiceImpl implements WayzApiService {

    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private WayzApiConfig wayzApiConfig;

    @Nullable
    private static Point getPoint(String imei, JSONObject resObj) {
        Point pointRes;
        if (Objects.isNull(resObj)) {
            return null;
        }
        JSONObject locationObj = resObj.getJSONObject("location");
        if (Objects.isNull(locationObj)) {
            return null;
        }
        JSONObject position = locationObj.getJSONObject("position");
        if (Objects.isNull(position)) {
            return null;
        }
        JSONObject point = position.getJSONObject("point");
        if (Objects.isNull(point)) {
            return null;
        }
        pointRes = new Point();
        String latitude = point.getString("latitude");
        String longitude = point.getString("longitude");
        pointRes.setX(Double.valueOf(longitude));
        pointRes.setY(Double.valueOf(latitude));
        log.info("{},imei:{},解析经纬度成功：{}", CellParsingTypeEnum.WayZ.getDesc(), imei, JSONObject.toJSONString(resObj));
        return pointRes;
    }

    @Nullable
    private static Point getPointAbroad(String imei, JSONObject resObj) {
        Point pointRes;
        if (Objects.isNull(resObj)) {
            return null;
        }
        JSONObject locationObj = resObj.getJSONObject("location");
        if (Objects.isNull(locationObj)) {
            return null;
        }
        pointRes = new Point();
        String latitude = locationObj.getString("lat");
        String longitude = locationObj.getString("lng");
        pointRes.setX(Double.valueOf(longitude));
        pointRes.setY(Double.valueOf(latitude));
        log.info("{},imei:{},解析经纬度成功：{}", CellParsingTypeEnum.WayZ_Abroad.getDesc(), imei, JSONObject.toJSONString(resObj));
        return pointRes;
    }

    @Override
    public Point lbsList2Point(String imei, List<LBSInfo> lbsList) {
        try {
            String url = wayzApiConfig.getUrl();
            String accessKey = wayzApiConfig.getAccessKey();
            String responseSprf = wayzApiConfig.getResponseSprf();
            // 使用String.format将占位符替换为指定的值
            String apiUrl = String.format(url, accessKey, responseSprf);
            long timestamp = DateUtil.date().getTime();
            // 设备信息
            Asset asset = Asset.builder().id(imei).build();

            ArrayList<Cellular> cellulars = new ArrayList<>();
            lbsList.forEach(lbsInfo -> {
                Cellular cellular = Cellular.builder().timestamp(timestamp)
                        .cellId(lbsInfo.getCellId())
                        .signalStrength(lbsInfo.getSignal())
                        .mobileCountryCode(lbsInfo.getMcc())
                        .mobileNetworkCode(lbsInfo.getMnc())
                        .locationAreaCode(lbsInfo.getLac()).build();
                cellulars.add(cellular);
            });
            Location location = Location.builder().cellulars(cellulars).build();

            WayzReq wayzReq = WayzReq.builder()
                    .id(UUID.randomUUID().toString())
                    .timestamp(timestamp)
                    .asset(asset)
                    .location(location).build();
            log.info("{},imei:{},请求路径:{},请求体参数:{}", CellParsingTypeEnum.WayZ.getDesc(), imei, apiUrl, JSONObject.toJSONString(wayzReq));

            HttpResponse response = HttpUtil.createPost(apiUrl)
                    .body(JSONObject.toJSONString(wayzReq))
                    // 设置请求超时时间，单位为毫秒
                    .timeout(10000)
                    // 设置连接超时时间，单位为毫秒
                    .setConnectionTimeout(10000)
                    .contentType("application/json").execute();
            log.info("{},imei:{},接口返回码:{},接口返回:{}", CellParsingTypeEnum.WayZ.getDesc(), imei, response.getStatus(), JSONObject.toJSONString(response.body()));
            if (response.isOk()) {
                JSONObject resObj = JSONObject.parseObject(response.body());
                Point point = getPoint(imei, resObj);
                if (Objects.isNull(point)) {
                    log.warn("{},imei:{},lbsList:{},基站信息解析失败！", CellParsingTypeEnum.WayZ.getDesc(), imei, JSONObject.toJSONString(lbsList));
                    return null;
                }
                return calibrateService.calibrate(point, LocApiConfig.getInland() ? MapConstant.MAP_BAIDU : MapConstant.MAP_ORI, MapConstant.MAP_ORI);
            }
        } catch (Exception e) {
            log.error("{},imei:{},基站信息解析经纬度失败,{}", CellParsingTypeEnum.WayZ.getDesc(), imei, e);
        }
        return null;
    }

    @Override
    public AddressParseDto lbsList2Point(String imei, List<LBSInfo> lbsList, String requestId) {
        Point point = null;
        Date requestTime = new Date();
        WayzReq wayzReq = null;
        HttpResponse response = null;
        try {
            String url = wayzApiConfig.getUrl();
            String accessKey = wayzApiConfig.getAccessKey();
            String responseSprf = wayzApiConfig.getResponseSprf();
            // 使用String.format将占位符替换为指定的值
            String apiUrl = String.format(url, accessKey, responseSprf);
            long timestamp = DateUtil.date().getTime();
            // 设备信息
            Asset asset = Asset.builder().id(imei).build();

            ArrayList<Cellular> cellulars = new ArrayList<>();
            lbsList.forEach(lbsInfo -> {
                Cellular cellular = Cellular.builder().timestamp(timestamp)
                        .cellId(lbsInfo.getCellId())
                        .signalStrength(lbsInfo.getSignal())
                        .mobileCountryCode(lbsInfo.getMcc())
                        .mobileNetworkCode(lbsInfo.getMnc())
                        .locationAreaCode(lbsInfo.getLac()).build();
                cellulars.add(cellular);
            });
            Location location = Location.builder().cellulars(cellulars).build();

            wayzReq = WayzReq.builder()
                    .id(requestId)
                    .timestamp(timestamp)
                    .asset(asset)
                    .location(location).build();
            log.info("{},imei:{},请求路径:{},请求体参数:{}", CellParsingTypeEnum.WayZ.getDesc(), imei, apiUrl, JSONObject.toJSONString(wayzReq));


            response = HttpUtil.createPost(apiUrl)
                    .body(JSONObject.toJSONString(wayzReq))
                    // 设置请求超时时间，单位为毫秒
                    .timeout(10000)
                    // 设置连接超时时间，单位为毫秒
                    .setConnectionTimeout(10000)
                    .contentType("application/json").execute();
            log.info("{},imei:{},接口返回码:{},接口返回:{}", CellParsingTypeEnum.WayZ.getDesc(), imei, response.getStatus(), JSONObject.toJSONString(response.body()));
            if (response.isOk()) {
                JSONObject resObj = JSONObject.parseObject(response.body());
                Point pointSrc = getPoint(imei, resObj);
                point = calibrateService.calibrate(pointSrc, LocApiConfig.getInland() ? MapConstant.MAP_BAIDU : MapConstant.MAP_ORI, MapConstant.MAP_ORI);
            }
        } catch (Exception e) {
            log.error("{},imei:{},基站信息解析经纬度失败,{}", CellParsingTypeEnum.WayZ.getDesc(), imei, e);
        }
        return AddressParseDto.builder()
                .imei(imei)
                .point(point)
                .requestId(requestId)
                .params(JSON.toJSONString(lbsList))
                .remoteType(Integer.valueOf(CellParsingTypeEnum.WayZ.getType()))
                .requestType(0)
                .status(Objects.isNull(point) ? 1 : 0)
                .requestTime(requestTime)
                .remark(Objects.isNull(point) ? JSONObject.toJSONString(response.body()) : "")
                .build();
    }

    @Override
    public AddressParseDto wifiList2Point(String imei, List<WifiInfo> wifiInfoList, String requestId) {
        Point point = null;
        Date requestTime = null;
        HttpResponse response = null;
        try {
            String url = wayzApiConfig.getUrl();
            String accessKey = wayzApiConfig.getAccessKey();
            String responseSprf = wayzApiConfig.getResponseSprf();
            // 使用String.format将占位符替换为指定的值
            String apiUrl = String.format(url, accessKey, responseSprf);
            long timestamp = DateUtil.date().getTime();
            // 设备信息
            Asset asset = Asset.builder().id(imei).build();

            ArrayList<WayZWifi> wifis = new ArrayList<>();

            wifiInfoList.forEach(wifiInfo -> {
                WayZWifi wifi = WayZWifi.builder()
                        .macAddress(wifiInfo.getMac())
                        .signalStrength(wifiInfo.getSignal())
                        .build();
                wifis.add(wifi);
            });

            Location location = Location.builder()
                    .wifis(wifis)
                    .build();
            WayzReq wayzReq = WayzReq.builder()
                    .id(StringUtil.isEmpty(requestId) ? UUID.randomUUID().toString() : requestId)
                    .timestamp(timestamp)
                    .asset(asset)
                    .location(location).build();
            log.info("{},imei:{},请求路径:{},请求体参数:{}", CellParsingTypeEnum.WayZ.getDesc(), imei, apiUrl, JSONObject.toJSONString(wayzReq));

            point = null;
            requestTime = new Date();
            response = HttpUtil.createPost(apiUrl)
                    .body(JSONObject.toJSONString(wayzReq))
                    // 设置请求超时时间，单位为毫秒
                    .timeout(10000)
                    // 设置连接超时时间，单位为毫秒
                    .setConnectionTimeout(10000)
                    .contentType("application/json").execute();
            log.info("{},imei:{},接口返回码:{},接口返回:{}", CellParsingTypeEnum.WayZ.getDesc(), imei, response.getStatus(), JSONObject.toJSONString(response.body()));
            if (response.isOk()) {
                JSONObject resObj = JSONObject.parseObject(response.body());
                Point pointSrc = getPoint(imei, resObj);
                point = calibrateService.calibrate(pointSrc, LocApiConfig.getInland() ? MapConstant.MAP_BAIDU : MapConstant.MAP_ORI, MapConstant.MAP_ORI);
            }
        } catch (HttpException e) {
            log.error("{},imei:{},wifi信息解析失败,", CellParsingTypeEnum.WayZ.getDesc(), imei, e);
        }
        return AddressParseDto.builder()
                .imei(imei)
                .point(point)
                .requestId(requestId)
                .params(JSON.toJSONString(wifiInfoList))
                .remoteType(Integer.valueOf(CellParsingTypeEnum.WayZ.getType()))
                .requestType(1)
                .status(Objects.isNull(point) ? 1 : 0)
                .requestTime(requestTime)
                .remark(Objects.isNull(point) ? JSONObject.toJSONString(response.body()) : "")
                .build();
    }

    @Override
    public AddressParseDto lbsList2PointAbroad(String imei, List<LBSInfo> lbsList, String requestId) {
        Point point = null;
        Date requestTime = new Date();
        HttpResponse response = null;
        try {
            String url = wayzApiConfig.getUrl();
            String accessKey = wayzApiConfig.getAccessKey();
            // 使用String.format将占位符替换为指定的值
            String apiUrl = String.format(url, accessKey);
            JSONObject wayzReq = new JSONObject();
            JSONArray ltes = new JSONArray();
            lbsList.forEach(lbsInfo -> {
                JSONObject lte = new JSONObject();
                lte.put("mcc", lbsInfo.getMcc());
                lte.put("mnc", lbsInfo.getMnc());
                lte.put("cid", lbsInfo.getCellId());
                ltes.add(lte);
            });
            wayzReq.put("lte", ltes);

            log.info("{},imei:{},请求路径:{},请求体参数:{}", CellParsingTypeEnum.WayZ_Abroad.getDesc(), imei, apiUrl, JSONObject.toJSONString(wayzReq));

            response = HttpUtil.createPost(apiUrl)
                    .body(JSONObject.toJSONString(wayzReq))
                    // 设置请求超时时间，单位为毫秒
                    .timeout(10000)
                    // 设置连接超时时间，单位为毫秒
                    .setConnectionTimeout(10000)
                    .contentType("application/json").execute();

            log.info("{},imei:{},接口返回码:{},接口返回:{}", CellParsingTypeEnum.WayZ_Abroad.getDesc(), imei, response.getStatus(), JSONObject.toJSONString(response.body()));
            if (response.isOk()) {
                JSONObject resObj = JSONObject.parseObject(response.body());
                point = getPointAbroad(imei, resObj);
            }
        } catch (Exception e) {
            log.error("{},imei:{},基站信息解析经纬度失败,", CellParsingTypeEnum.WayZ_Abroad.getDesc(), imei, e);
        }
        return AddressParseDto.builder()
                .imei(imei)
                .point(point)
                .requestId(requestId)
                .params(JSON.toJSONString(lbsList))
                .remoteType(Integer.valueOf(CellParsingTypeEnum.WayZ_Abroad.getType()))
                .requestType(0)
                .status(Objects.isNull(point) ? 1 : 0)
                .requestTime(requestTime)
                .remark(Objects.isNull(point) ? JSONObject.toJSONString(Objects.requireNonNull(response).body()) : "")
                .build();
    }

    @Override
    public AddressParseDto wifiList2PointAbroad(String imei, List<WifiInfo> wifiInfoList, String requestId) {
        Point point = null;
        Date requestTime = new Date();
        HttpResponse response = null;
        try {
            String url = wayzApiConfig.getUrl();
            String accessKey = wayzApiConfig.getAccessKey();
            // 使用String.format将占位符替换为指定的值
            String apiUrl = String.format(url, accessKey);
            JSONObject wayzReq = new JSONObject();
            JSONArray wlans = new JSONArray();
            wifiInfoList.forEach(wifiInfo -> {
                JSONObject wlan = new JSONObject();
                wlan.put("mac", wifiInfo.getMac());
                wlan.put("rss", wifiInfo.getSignal());
                wlans.add(wlan);
            });
            wayzReq.put("wlan", wlans);

            log.info("{},imei:{},请求路径:{},请求体参数:{}", CellParsingTypeEnum.WayZ_Abroad.getDesc(), imei, apiUrl, JSONObject.toJSONString(wayzReq));

            response = HttpUtil.createPost(apiUrl)
                    .body(JSON.toJSONString(wayzReq))
                    // 设置请求超时时间，单位为毫秒
                    .timeout(10000)
                    // 设置连接超时时间，单位为毫秒
                    .setConnectionTimeout(10000)
                    .contentType("application/json").execute();
            log.info("{},imei:{},接口返回码:{},接口返回:{}", CellParsingTypeEnum.WayZ_Abroad.getDesc(), imei, response.getStatus(), JSONObject.toJSONString(response.body()));

            if (response.isOk()) {
                JSONObject resObj = JSONObject.parseObject(response.body());
                point = getPointAbroad(imei, resObj);
            }
        } catch (HttpException e) {
            log.error("{},imei:{},wifi信息解析失败,", CellParsingTypeEnum.WayZ_Abroad.getDesc(), imei, e);
        }
        return AddressParseDto.builder()
                .imei(imei)
                .point(point)
                .requestId(requestId)
                .params(JSON.toJSONString(wifiInfoList))
                .remoteType(Integer.valueOf(CellParsingTypeEnum.WayZ_Abroad.getType()))
                .requestType(1)
                .status(Objects.isNull(point) ? 1 : 0)
                .requestTime(requestTime)
                .remark(Objects.isNull(point) ? JSONObject.toJSONString(Objects.requireNonNull(response).body()) : "")
                .build();
    }

}
