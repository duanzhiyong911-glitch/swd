package com.swd.ljdw.location.entity.dto.comsumer.baidu;

import com.swd.ljdw.location.consumer.service.locparse.LocApiConfig;
import com.swd.ljdw.location.entity.dto.comsumer.LBSInfo;
import com.swd.ljdw.location.entity.dto.comsumer.WifiInfo;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 智能定位请求实体
 * @author LSY
 * @since 2022/7/5
 */
public class LocApiReq {
    /** 申请服务版本号 */
    private String ver = LocApiConfig.getVer();
    /** 是否开启trace，若为true，则将定位记录到鹰眼 */
    private Boolean trace = LocApiConfig.getTrace();
    /** 产品线名称，开发者可自定义 */
    private String prod = LocApiConfig.getProd();
    /** 定位请求来源，厂商标识，开发者可自定义 */
    private String src = LocApiConfig.getSrc();
    /** 用户唯一标识 */
    private String key = LocApiConfig.getKey();
    /** 请求体 */
    private List<LocApiReqBody> body;

    public String getVer() {
        return ver;
    }

    public void setVer(String ver) {
        this.ver = ver;
    }

    public Boolean getTrace() {
        return trace;
    }

    public void setTrace(Boolean trace) {
        this.trace = trace;
    }

    public String getProd() {
        return prod;
    }

    public void setProd(String prod) {
        this.prod = prod;
    }

    public String getSrc() {
        return src;
    }

    public void setSrc(String src) {
        this.src = src;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public List<LocApiReqBody> getBody() {
        return body;
    }

    public void setBody(List<LocApiReqBody> body) {
        this.body = body;
    }

    /**
     * 获取wifi定位请求参数
     * @param imei imei
     * @param wifiInfoList wifi列表
     * @return wifi定位请求参数
     */
    public static LocApiReq getWifiLocApiReq(String imei, List<WifiInfo> wifiInfoList, boolean inland) {
        LocApiReq locApiReq = new LocApiReq();
        locApiReq.setBody(LocApiReqBody.getWifiLocApiReqBodyList(imei, wifiInfoList, inland));
        return locApiReq;
    }

    public static LocApiReq getLbsLocApiReq(String imei, List<LBSInfo> lbsList, boolean inland) {
        LocApiReq locApiReq = new LocApiReq();
        locApiReq.setBody(LocApiReqBody.getLbsLocApiReqBodyList(imei, lbsList, inland));
        return locApiReq;
    }

    public static class LocApiReqBody {
        /**
         * 移动端接入网络方式 可选值：<br>
         * 移动接入网络：0<br>
         * wifi接入网络：1<br>
         * 仅gps坐标转换：2<br>
         * 默认值：无
         */
        private Integer accesstype;
        /** 手机mac码 默认值：无 */
        private String smac;
        /** 移动网关IP 默认值：无 */
        private String clientip;
        /**
         * 是否为cdma。<br>
         * 非cdma：0; cdma：1 默认值为：0
         */
        private Integer cdma;
        /** 移动用户识别码 默认值：无 */
        private String imsi;
        /** 手机GPS数据  取值规则: 经度|纬度|半径 */
        private String gps;
        /** 无线网络类型 GSM/GPRS/EDGE/HSUPA/HSDPA/WCDMA (注意大写) */
        private String network;
        /** 手机号码 */
        private String tel;
        /** 基站信息<br>
         * 非CDMA格式为：mcc, mnc,lac,cellid,signal；其中lac，cellid必须填写，signal如无法获取请填写50，前两位mcc, mnc 如无法获取，请填写-1<br>
         * CDMA格式为：sid,nid,bid,lon,lat,signal   其中lon,lat可为空，格式为：sid,nid,bid,,,signal
         */
        private String bts;
        /** 周边基站信息 基站信息1|基站信息2|基站信息3… */
        private String nearbts;
        /** 已连热点mac信息 mac,signal,ssid。 如：f0:7d:68:9e:7d:18,-41,TPLink */
        private String mmac;
        /** WI-FI列表中mac信息 单mac信息同mmac，mac之间使用“|”分隔。 必须填写2个及2个以上,30个以内的方可正常定位。 */
        private String macs;
        /**
         * 可指定坐标系(GCJ02|BD09LL)，注意大写。<br>
         * 国内（包含港澳台）默认返回BD09LL坐标系。<br>
         * 国外不论填写任何坐标系类型，均返回WGS84坐标系。
         */
        private String coor;
        /** 返回数据格式类型(注意大写) 可选值：JSON, XML 默认值：JSON 一期只支持JSON */
        private String output = "JSON";
        /** imei */
        private String imei;
        /** 客户端时间戳 */
         private String ctime = Objects.toString(System.currentTimeMillis());
        /**
         * 返回地址信息，默认不返回<br>
         * Y : 返回rgc结果 N : 不返回rgc结果
         */
        private String needRgc;

        public String getSmac() {
            return smac;
        }

        public void setSmac(String smac) {
            this.smac = smac;
        }

        public String getGps() {
            return gps;
        }

        public void setGps(String gps) {
            this.gps = gps;
        }

        public String getTel() {
            return tel;
        }

        public void setTel(String tel) {
            this.tel = tel;
        }

        public String getMmac() {
            return mmac;
        }

        public void setMmac(String mmac) {
            this.mmac = mmac;
        }

        public String getBts() {
            return bts;
        }

        public void setBts(String bts) {
            this.bts = bts;
        }

        public String getOutput() {
            return output;
        }

        public void setOutput(String output) {
            this.output = output;
        }

        public Integer getAccesstype() {
            return accesstype;
        }

        public void setAccesstype(Integer accesstype) {
            this.accesstype = accesstype;
        }

        public String getMacs() {
            return macs;
        }

        public void setMacs(String macs) {
            this.macs = macs;
        }

        public String getImei() {
            return imei;
        }

        public void setImei(String imei) {
            this.imei = imei;
        }

        public String getCtime() {
            return ctime;
        }

        public void setCtime(String ctime) {
            this.ctime = ctime;
        }

        public String getNearbts() {
            return nearbts;
        }

        public void setNearbts(String nearbts) {
            this.nearbts = nearbts;
        }

        public Integer getCdma() {
            return cdma;
        }

        public void setCdma(Integer cdma) {
            this.cdma = cdma;
        }

        public String getNeedRgc() {
            return needRgc;
        }

        public void setNeedRgc(String needRgc) {
            this.needRgc = needRgc;
        }

        public String getNetwork() {
            return network;
        }

        public void setNetwork(String network) {
            this.network = network;
        }

        public String getClientip() {
            return clientip;
        }

        public void setClientip(String clientip) {
            this.clientip = clientip;
        }

        public String getImsi() {
            return imsi;
        }

        public void setImsi(String imsi) {
            this.imsi = imsi;
        }

        public String getCoor() {
            return coor;
        }

        public void setCoor(String coor) {
            this.coor = coor;
        }

        private static final String FIELD_DELIMITER = ",";
        private static final String DELIMITER = "|";
        private static final String DEFAULT_SSID = "";

        private static final int DEFAULT_LBS_SIGNAL = 50;

        public static List<LocApiReqBody> getWifiLocApiReqBodyList(String imei, List<WifiInfo> wifiInfoList, boolean inland) {
            LocApiReqBody locApiReqBody = new LocApiReqBody();
            locApiReqBody.setImei(imei);
            locApiReqBody.setAccesstype(AccessType.WIFI.ordinal());
            locApiReqBody.setMacs(getMacs(wifiInfoList));
            locApiReqBody.setCoor(inland ? "BD09LL" : "WGS84");
            return Collections.singletonList(locApiReqBody);
        }

        private static String getMacs(List<WifiInfo> wifiInfoList) {
            return wifiInfoList.stream()
                    .map(wifiInfo -> String.join(FIELD_DELIMITER, wifiInfo.getMac(), Objects.toString(wifiInfo.getSignal()), DEFAULT_SSID))
                    .collect(Collectors.joining(DELIMITER));
        }

        public static List<LocApiReqBody> getLbsLocApiReqBodyList(String imei, List<LBSInfo> lbsList, boolean inland) {
            LocApiReqBody locApiReqBody = new LocApiReqBody();
            locApiReqBody.setImei(imei);
            locApiReqBody.setAccesstype(AccessType.LBS.ordinal());
            locApiReqBody.setCdma(0);
            lbsList.sort(Comparator.comparingInt(
                    (lbs) -> Optional.ofNullable(lbs)
                            .map(LBSInfo::getSignal)
                            .orElse(DEFAULT_LBS_SIGNAL)
            ));
            locApiReqBody.setBts(getBts(lbsList.get(0)));
            if (lbsList.size() > 1) {
                locApiReqBody.setNearbts(getNearbts(lbsList.subList(1, lbsList.size() - 1)));
            }
            locApiReqBody.setCoor(inland ? "BD09LL" : "WGS84");
            return Collections.singletonList(locApiReqBody);
        }

        private static String getBts(LBSInfo lbsInfo) {
            return String.join(FIELD_DELIMITER,
                    Objects.toString(lbsInfo.getMcc()),
                    Objects.toString(lbsInfo.getMnc()),
                    Objects.toString(lbsInfo.getLac()),
                    Objects.toString(lbsInfo.getCellId()),
                    Objects.toString(lbsInfo.getSignal()));
        }

        private static String getNearbts(List<LBSInfo> lbsList) {
            return lbsList.stream()
                    .map(LocApiReqBody::getBts)
                    .collect(Collectors.joining(DELIMITER));
        }

        static enum AccessType {
            LBS,
            WIFI,
            GPS
        }
    }
}
