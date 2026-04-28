package com.swd.ljdw.location.consumer.service.locparse;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.location.constant.CellParsingTypeEnum;
import com.swd.ljdw.location.consumer.util.HttpUtil;
import com.swd.ljdw.location.entity.dto.comsumer.AddressParseDto;
import com.swd.ljdw.location.entity.dto.comsumer.LBSInfo;
import com.swd.ljdw.location.entity.dto.comsumer.WifiInfo;
import com.swd.ljdw.location.entity.dto.comsumer.baidu.LocApiReq;
import com.swd.ljdw.location.entity.dto.comsumer.baidu.LocApiResp;
import com.swd.ljdw.location.entity.dto.position.Point;
import com.swd.ljdw.location.service.CalibrateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author LSY
 * @since 2022/7/5
 */
@Service
public class BaiduApiServiceImpl implements BaiduApiService{
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private Environment environment;

    @PostConstruct
    public void init() {
        LocApiConfig.init(environment);
    }

    @Override
    public Point wifiList2Point(String imei, List<WifiInfo> wifiInfoList) {
        if (CollectionUtils.isEmpty(wifiInfoList)) {
            return null;
        }
        LocApiReq wifiLocApiReq = LocApiReq.getWifiLocApiReq(imei, wifiInfoList, LocApiConfig.getInland());
        LocApiResp locApiResp = HttpUtil.postJson(LocApiConfig.getUrl(), wifiLocApiReq, LocApiResp.class);
        LocApiResp.LocApiRespBody locApiRespBody;
        if (Objects.isNull(locApiRespBody = getFirstLocApiRespBody(locApiResp))) {
            return null;
        }
        Point point = locApiRespBody2Point(locApiRespBody);
        return calibrateService.calibrate(point, LocApiConfig.getInland() ? MapConstant.MAP_BAIDU : MapConstant.MAP_ORI, MapConstant.MAP_ORI);
    }

    private LocApiResp.LocApiRespBody getFirstLocApiRespBody(LocApiResp locApiResp) {
        return Optional.ofNullable(locApiResp)
                .filter(LocApiResp::isSuccess)
                .map(LocApiResp::getBody)
                .map(body -> body.get(0))
                .filter(LocApiResp.LocApiRespBody::isSuccess)
                .orElse(null);
    }

    private Point locApiRespBody2Point(LocApiResp.LocApiRespBody locApiRespBody) {
        String location = locApiRespBody.getLocation();
        if (CharSequenceUtil.isBlank(location)) {
            return null;
        }
        return new Point(location);
    }

    @Override
    public Point lbsList2Point(String imei, List<LBSInfo> lbsList) {
        if (CollectionUtils.isEmpty(lbsList)) {
            return null;
        }
        LocApiReq lbsLocApiReq = LocApiReq.getLbsLocApiReq(imei, lbsList, LocApiConfig.getInland());
        LocApiResp locApiResp = HttpUtil.postJson(LocApiConfig.getUrl(), lbsLocApiReq, LocApiResp.class);
        LocApiResp.LocApiRespBody locApiRespBody;
        if (Objects.isNull(locApiRespBody = getFirstLocApiRespBody(locApiResp))) {
            return null;
        }
        Point point = locApiRespBody2Point(locApiRespBody);
        return calibrateService.calibrate(point, LocApiConfig.getInland() ? MapConstant.MAP_BAIDU : MapConstant.MAP_ORI, MapConstant.MAP_ORI);
    }


    @Override
    public AddressParseDto wifiList2Point(String imei, List<WifiInfo> wifiInfoList, String requestId) {
        if (CollectionUtils.isEmpty(wifiInfoList)) {
            return null;
        }
        Date requestTime = new Date();
        LocApiReq wifiLocApiReq = LocApiReq.getWifiLocApiReq(imei, wifiInfoList, LocApiConfig.getInland());
        LocApiResp locApiResp = HttpUtil.postJson(LocApiConfig.getUrl(), wifiLocApiReq, LocApiResp.class);
        LocApiResp.LocApiRespBody locApiRespBody = getFirstLocApiRespBody(locApiResp);
        Point point = null;
        if (!Objects.isNull(locApiRespBody)){
            point = locApiRespBody2Point(locApiRespBody);
        }
        return AddressParseDto.builder()
                .imei(imei)
                .point(point)
                .requestId(requestId)
                .params(JSON.toJSONString(wifiInfoList))
                .remoteType(Integer.valueOf(CellParsingTypeEnum.Baidu.getType()))
                .requestType(1)
                .status(Objects.isNull(point) ? 1 : 0)
                .requestTime(requestTime)
                .remark(Objects.isNull(point) ? JSON.toJSONString(locApiResp) : null)
                .build();
    }


    @Override
    public AddressParseDto lbsList2Point(String imei, List<LBSInfo> lbsList, String requestId) {
        if (CollectionUtils.isEmpty(lbsList)) {
            return null;
        }
        Date requestTime = new Date();
        LocApiReq lbsLocApiReq = LocApiReq.getLbsLocApiReq(imei, lbsList, LocApiConfig.getInland());
        LocApiResp locApiResp = HttpUtil.postJson(LocApiConfig.getUrl(), lbsLocApiReq, LocApiResp.class);
        LocApiResp.LocApiRespBody locApiRespBody = getFirstLocApiRespBody(locApiResp);
        Point point = null;
        if (!Objects.isNull(locApiRespBody)) {
            point = locApiRespBody2Point(locApiRespBody);
            if (!Objects.isNull(point)) {
                point = calibrateService.calibrate(point, LocApiConfig.getInland() ? MapConstant.MAP_BAIDU : MapConstant.MAP_ORI, MapConstant.MAP_ORI);
            }
        }
        return AddressParseDto.builder()
                .imei(imei)
                .point(point)
                .requestId(requestId)
                .params(JSON.toJSONString(lbsList))
                .remoteType(Integer.valueOf(CellParsingTypeEnum.Baidu.getType()))
                .requestType(0)
                .status(Objects.isNull(point) ? 1 : 0)
                .requestTime(requestTime)
                .remark(Objects.isNull(point) ? JSON.toJSONString(locApiResp) : "")
                .build();
    }
}
