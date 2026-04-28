package com.swd.ljdw.location.consumer.service.locparse;

import com.swd.ljdw.location.entity.dto.comsumer.AddressParseDto;
import com.swd.ljdw.location.entity.dto.comsumer.LBSInfo;
import com.swd.ljdw.location.entity.dto.comsumer.WifiInfo;
import com.swd.ljdw.location.entity.dto.position.Point;

import java.util.List;

public interface WayzApiService {
    /**
     * lbs信息转换为经纬度
     * @param imei imei
     * @param lbsList lbs信息列表
     * @return 经纬度
     */
    Point lbsList2Point(String imei, List<LBSInfo> lbsList);

    /**
     * wifi信息转换为经纬度
     * @param imei imei
     * @param wifiInfoList wifi信息列表
     * @return 经纬度
     */
    AddressParseDto wifiList2Point(String imei, List<WifiInfo> wifiInfoList, String requestId);

    AddressParseDto lbsList2Point(String imei, List<LBSInfo> lbsList,String requestId);

    /**
     * LBS信息转换为经纬度，海外
     * @param imei imei
     * @param lbsList lbs信息列表
     * @return 经纬度
     */
    AddressParseDto lbsList2PointAbroad(String imei, List<LBSInfo> lbsList, String requestId);

    /**
     * wifi信息转换为经纬度，海外
     * @param imei imei
     * @param wifiInfoList wifi信息列表
     * @return 经纬度
     */
    AddressParseDto wifiList2PointAbroad(String imei, List<WifiInfo> wifiInfoList, String requestId);

}
