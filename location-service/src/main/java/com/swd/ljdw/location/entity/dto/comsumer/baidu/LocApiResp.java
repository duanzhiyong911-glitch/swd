package com.swd.ljdw.location.entity.dto.comsumer.baidu;

import java.util.List;

/**
 * @author LSY
 * @since 2022/7/5
 */
public class LocApiResp {

    private Integer errcode;
    private String msg;
    private List<LocApiRespBody> body;

    public Integer getErrcode() {
        return errcode;
    }

    public void setErrcode(Integer errcode) {
        this.errcode = errcode;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public List<LocApiRespBody> getBody() {
        return body;
    }

    public void setBody(List<LocApiRespBody> body) {
        this.body = body;
    }

    public boolean isSuccess() {
        return errcode == 0;
    }

    public static class LocApiRespBody {
        /** 定位类型，0:没有得到定位结果;1:gps定位结果;2:wifi定位结果;3:混合定位结果;4:基站定位结果;5:其他-- */
        private Integer type;
        /** 定位经纬度(经度,纬度) */
        private String location;
        /** 定位精度半径，单位:米 */
        private Integer radius;
        /** 位置描述 */
        private Integer desc;
        /** 国家 */
        private String country;
        /** 省 */
        private String province;
        /** 市 */
        private String city;
        /** 城市编码 */
        private String citycode;
        /** 县区 */
        private String district;
        /** 道路名 */
        private String road;
        /** 客户端请求时间戳，批量请求时用于匹配 服务端响应和客户端请求 */
        private String ctime;
        /** 建筑物简称 */
        private String bldg;
        /** 建筑物ID */
        private String bldgid;
        /** 建筑物 */
        private String bldgname;
        /** 楼层 */
        private String floor;
        /** 是否室内:0:室外 1:室内 */
        private String indoor;
        /** 定位是否成功 0: 成功 -1:失败 */
        private Integer error;

        public Integer getDesc() {
            return desc;
        }

        public void setDesc(Integer desc) {
            this.desc = desc;
        }

        public Integer getType() {
            return type;
        }

        public void setType(Integer type) {
            this.type = type;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public Integer getRadius() {
            return radius;
        }

        public void setRadius(Integer radius) {
            this.radius = radius;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getProvince() {
            return province;
        }

        public void setProvince(String province) {
            this.province = province;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getCitycode() {
            return citycode;
        }

        public void setCitycode(String citycode) {
            this.citycode = citycode;
        }

        public String getDistrict() {
            return district;
        }

        public void setDistrict(String district) {
            this.district = district;
        }

        public String getRoad() {
            return road;
        }

        public void setRoad(String road) {
            this.road = road;
        }

        public String getCtime() {
            return ctime;
        }

        public void setCtime(String ctime) {
            this.ctime = ctime;
        }

        public String getIndoor() {
            return indoor;
        }

        public void setIndoor(String indoor) {
            this.indoor = indoor;
        }

        public Integer getError() {
            return error;
        }

        public void setError(Integer error) {
            this.error = error;
        }

        public String getBldg() {
            return bldg;
        }

        public void setBldg(String bldg) {
            this.bldg = bldg;
        }

        public String getBldgid() {
            return bldgid;
        }

        public void setBldgid(String bldgid) {
            this.bldgid = bldgid;
        }

        public String getBldgname() {
            return bldgname;
        }

        public void setBldgname(String bldgname) {
            this.bldgname = bldgname;
        }

        public String getFloor() {
            return floor;
        }

        public void setFloor(String floor) {
            this.floor = floor;
        }

        public boolean isSuccess() {
            return error == 0;
        }
    }
}
