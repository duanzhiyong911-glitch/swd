package com.swd.ljdw.location.consumer.service.locparse;

import com.swd.ljdw.location.entity.dto.comsumer.AddressParseDto;
import com.swd.ljdw.location.entity.dto.comsumer.LBSInfo;
import com.swd.ljdw.location.entity.dto.comsumer.WifiInfo;
import com.swd.ljdw.location.entity.dto.position.Point;

import java.util.List;

/**
 * @author LSY
 * @since 2022/7/5
 */
public interface BaiduApiService {
    /**
     * wifi信息转换为经纬度
     * @param imei imei
     * @param wifiInfoList wifi信息列表
     * @return 经纬度
     */
    Point wifiList2Point(String imei, List<WifiInfo> wifiInfoList);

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

    /**
     * lbs信息转换为经纬度
     * @param imei imei
     * @param lbsList lbs信息列表
     * @return 经纬度
     */
    AddressParseDto lbsList2Point(String imei, List<LBSInfo> lbsList,String requestId);
}
