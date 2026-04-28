package com.swd.ljdw.location.service.address;

import cn.hutool.core.lang.generator.SnowflakeGenerator;
import com.swd.ljdw.location.consumer.service.locparse.BaiduApiService;
import com.swd.ljdw.location.consumer.service.locparse.WayzApiService;
import com.swd.ljdw.location.entity.dto.comsumer.AddressParseDto;
import com.swd.ljdw.location.entity.dto.comsumer.LBSInfo;
import com.swd.ljdw.location.entity.dto.comsumer.RemoteLbsWifiParseLog;
import com.swd.ljdw.location.entity.dto.comsumer.WifiInfo;
import com.swd.ljdw.location.entity.dto.position.Point;
import com.swd.ljdw.location.service.mq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
public class AddressParseHandler {
    private static final SnowflakeGenerator snowflakeGenerator = new SnowflakeGenerator();
    @Autowired
    private BaiduApiService baiduApiService;
    @Autowired
    private WayzApiService wayzApiService;
    @Autowired
    private MQProducer mqProducer;

    /**
     * wifi信息转换为经纬度
     *
     * @param imei         imei
     * @param wifiInfoList wifi信息列表
     * @return 经纬度
     */
    public Point wifiList2Point(String imei, List<WifiInfo> wifiInfoList) {
        if (CollectionUtils.isEmpty(wifiInfoList)) {
            return null;
        }
        String requestId = UUID.randomUUID().toString();
        // 请求百度地址解析
        AddressParseDto addressParseDto = baiduApiService.wifiList2Point(imei, wifiInfoList, requestId);
        if (addressParseDto.getStatus().equals(1)) {
            // 维智地址解析
            addressParseDto = wayzApiService.wifiList2Point(imei, wifiInfoList, requestId);
        }
        // 去掉统计日志
//        sendLogMsg(addressParseDto);
        return addressParseDto.getPoint();
    }


    /**
     * lbs信息转换为经纬度
     *
     * @param imei    imei
     * @param lbsList lbs信息列表
     * @return 经纬度
     */
    public Point lbsList2Point(String imei, List<LBSInfo> lbsList) {
        if (CollectionUtils.isEmpty(lbsList)) {
            return null;
        }
        String requestId = UUID.randomUUID().toString();
        AddressParseDto addressParseDto = baiduApiService.lbsList2Point(imei, lbsList, requestId);
        if (addressParseDto.getStatus().equals(1)) {
            addressParseDto = wayzApiService.lbsList2Point(imei, lbsList, requestId);
        }
        // 去掉统计日志
//        sendLogMsg(addressParseDto);
        return addressParseDto.getPoint();
    }


    /**
     * wifi信息转换为经纬度
     *
     * @param imei         imei
     * @param wifiInfoList wifi信息列表
     * @return 经纬度
     */
    public Point wifiList2PointAbroad(String imei, List<WifiInfo> wifiInfoList) {
        if (CollectionUtils.isEmpty(wifiInfoList)) {
            return null;
        }
        String requestId = UUID.randomUUID().toString();
        // 维智海外WIFI地址解析
//        AddressParseDto addressParseDto = wayzApiService.wifiList2PointAbroad(imei, wifiInfoList, requestId);
//        if (addressParseDto.getStatus().equals(1)) {
// 请求百度地址解析
// 维智地址解析参数错误，暂时屏蔽
        AddressParseDto  addressParseDto = baiduApiService.wifiList2Point(imei, wifiInfoList, requestId);
//        }
        // 去掉统计日志
//        sendLogMsg(addressParseDto);
        return addressParseDto.getPoint();
    }

    /**
     * lbs信息转换为经纬度
     *
     * @param imei    imei
     * @param lbsList lbs信息列表
     * @return 经纬度
     */
    public Point lbsList2PointAbroad(String imei, List<LBSInfo> lbsList) {
        if (CollectionUtils.isEmpty(lbsList)) {
            return null;
        }
        String requestId = UUID.randomUUID().toString();
        // 维智海外LBS地址解析
//        AddressParseDto addressParseDto = wayzApiService.lbsList2PointAbroad(imei, lbsList, requestId);
//        if (addressParseDto.getStatus().equals(1)) {
            // 请求百度地址解析
        // 维智地址解析参数错误，暂时屏蔽
        AddressParseDto addressParseDto = baiduApiService.lbsList2Point(imei, lbsList, requestId);
//        }
        // 去掉统计日志
//        sendLogMsg(addressParseDto);
        return addressParseDto.getPoint();
    }

    /**
     * 异步发送 第三方请求日志 消息
     *
     * @param addressParseDto
     */
    private void sendLogMsg(AddressParseDto addressParseDto) {
        try {
            RemoteLbsWifiParseLog remoteLbsWifiParseLog = new RemoteLbsWifiParseLog();
            BeanUtils.copyProperties(addressParseDto, remoteLbsWifiParseLog);
            remoteLbsWifiParseLog.setId(snowflakeGenerator.next());
            if (!Objects.isNull(addressParseDto.getPoint())) {
                remoteLbsWifiParseLog.setLat(addressParseDto.getPoint().getY().toString());
                remoteLbsWifiParseLog.setLon(addressParseDto.getPoint().getX().toString());
            }
            // 发送 第三方请求日志 消息
            mqProducer.sendAddressParseLog(remoteLbsWifiParseLog);
        } catch (BeansException e) {
            log.error("地址解析异常：{}", e);
        }
    }
}
