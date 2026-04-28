package com.swd.ljdw.base.core.service.address;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * @author zcone
 */
@Component
public class AddressParserByTencent implements AddressParser {

    AddressParserByTencent(){
        super();
        addressParserMap.put(AddrParsePlatformConstant.MAP_TENCENT, this);
    }

    @Override
    public int getAddressParsePlatform() {
        return AddrParsePlatformConstant.MAP_TENCENT;
    }

    /**
     * 根据腾讯接口获取详细地址
     */
    @Override
    public String getAddressByPlatform(Double lon, Double lat, String geoKey) {
        String address = "";
        if (StringUtils.isNotBlank(geoKey)) {
            //该接口的最大qps为5，在单线程下调用有效
            long intervalTime = 200;

            String url = String.format("%s?location=%s,%s&key=%s&output=json", PlatformConstant.tencentTakeAddressURL, lat, lon, geoKey);
            long start = System.currentTimeMillis();
            String result = HttpUtil.get(url);
            long speedTime = System.currentTimeMillis() - start;
            if (speedTime < intervalTime) {
                try {
                    Thread.sleep(intervalTime - speedTime);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            if (StringUtils.isNotBlank(result)) {
                JSONObject jsonObject = JSON.parseObject(result);
                address = jsonObject.getJSONObject("result") == null ? "" : jsonObject.getJSONObject("result").getString("address");
            }
        }
        return address;
    }

}
