package com.swd.ljdw.general.util.calibrate;

/**
 * 坐标转换类
 */
public class CalibrateUtil {
    private static final double PI = 3.14159265358979324;
    private static final double A = 6378245.0;
    private static final double EE = 0.00669342162296594323;

    private static final double X_PI = 3.14159265358979324 * 3000.0 / 180.0;
    /**
     * 谷歌 转 原始
     *
     * @param lat 纬度
     * @param lon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] oriToGoogle(double lat, double lon) {
        return wgs84ToGcj02(lat, lon);
    }

    /**
     * 原始 转 谷歌
     *
     * @param lat 纬度
     * @param lon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] googleToOri(double lat, double lon) {
        return gcj02ToWgs84(lat, lon);
    }

    /**
     * 谷歌 转 百度
     *
     * @param lat 纬度
     * @param lon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] googleToBaidu(double lat, double lon) {
        return gcj02ToBd09(lat, lon);
    }

    /**
     * 百度 转 谷歌
     *
     * @param lat 纬度
     * @param lon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] baiduToGoogle(double lat, double lon) {
        return bd09ToGcj02(lat, lon);
    }

    /**
     * 百度 转 原始
     *
     * @param lat 纬度
     * @param lon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] baiduToOri(double lat, double lon) {
        return bd09ToWgs84(lat, lon);
    }

    /**
     * 原始 转 百度
     *
     * @param lat 纬度
     * @param lon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] oriToBaidu(double lat, double lon) {
        return wgs84ToBd09(lat, lon);
    }


    /**
     * WGS-84坐标系（GPS）转 GCJ02 坐标系（国测局坐标系，或火星坐标系
     * GCJ02坐标系与WGS84坐标系之间的偏差大概在50-700m左右
     * <p>
     * GPS/谷歌（国外） 转 高德/qq地图/谷歌（国内）
     *
     * @param lat 纬度
     * @param lon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] wgs84ToGcj02(double lat, double lon) {
        double dLat = transformLat(lon - 105.0, lat - 35.0);
        double dLon = transformLon(lon - 105.0, lat - 35.0);
        double radLat = lat / 180.0 * PI;
        double magic = Math.sin(radLat);
        magic = 1 - EE * magic * magic;
        double sqrtMagic = Math.sqrt(magic);
        dLat = (dLat * 180.0) / ((A * (1 - EE)) / (magic * sqrtMagic) * PI);
        dLon = (dLon * 180.0) / (A / sqrtMagic * Math.cos(radLat) * PI);
        double mgLat = lat + dLat;
        double mgLon = lon + dLon;
        return new double[]{mgLat, mgLon};
    }

    /**
     * GCJ02 坐标系（国测局坐标系，或火星坐标系） 转 WGS-84坐标系（GPS）
     * GCJ02坐标系与WGS84坐标系之间的偏差大概在50-700m左右
     * <p>
     * 高德/qq地图/谷歌（国内） 转 GPS/谷歌（国外）
     *
     * @param gcjLat 纬度
     * @param gcjLon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] gcj02ToWgs84(double gcjLat, double gcjLon) {
        double dLat = transformLat(gcjLon - 105.0, gcjLat - 35.0);
        double dLon = transformLon(gcjLon - 105.0, gcjLat - 35.0);
        double radLat = gcjLat / 180.0 * PI;
        double magic = Math.sin(radLat);
        magic = 1 - EE * magic * magic;
        double sqrtMagic = Math.sqrt(magic);
        dLat = (dLat * 180.0) / ((A * (1 - EE)) / (magic * sqrtMagic) * PI);
        dLon = (dLon * 180.0) / (A / sqrtMagic * Math.cos(radLat) * PI);
        double mgLat = gcjLat - dLat;
        double mgLon = gcjLon - dLon;
        return new double[]{mgLat, mgLon};
    }

    /**
     * GCJ02 坐标系（国测局坐标系，或火星坐标系） 转 BD09坐标系（百度地图）
     * <p>
     * 高德/qq地图/谷歌（国内） 转 百度地图
     *
     * @param gcjLat 纬度
     * @param gcjLon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] gcj02ToBd09(double gcjLat, double gcjLon) {
        double x = gcjLon, y = gcjLat;
        double z = Math.sqrt(x * x + y * y) + 0.00002 * Math.sin(y * X_PI);
        double theta = Math.atan2(y, x) + 0.000003 * Math.cos(x * X_PI);
        double bdLon = z * Math.cos(theta) + 0.0065;
        double bdLat = z * Math.sin(theta) + 0.006;
        return new double[]{bdLat, bdLon};
    }

    /**
     * BD09坐标系（百度地图）转 GCJ02 坐标系（国测局坐标系，或火星坐标系）
     *
     * <p>
     * 百度地图 转 高德/qq地图/谷歌（国内）
     *
     * @param bdLat 纬度
     * @param bdLon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] bd09ToGcj02(double bdLat, double bdLon) {
        double x = bdLon, y = bdLat;
        double z = Math.sqrt(x * x + y * y) - 0.00002 * Math.sin(y * X_PI);
        double theta = Math.atan2(y, x) - 0.000003 * Math.cos(x * X_PI);
        double gcjLon = z * Math.cos(theta) - 0.0065;
        double gcjLat = z * Math.sin(theta) - 0.006;
        return new double[]{gcjLat, gcjLon};
    }

    /**
     * BD09坐标系（百度地图）转 WGS-84坐标系（GPS）
     * <p>
     * 百度地图 转 GPS/谷歌（国外）
     *
     * @param bdLat 纬度
     * @param bdLon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] bd09ToWgs84(double bdLat, double bdLon) {
        double[] gcj02 = bd09ToGcj02(bdLat, bdLon);
        return gcj02ToWgs84(gcj02[0], gcj02[1]);

    }

    /**
     * WGS-84坐标系（GPS）转 BD09坐标系（百度地图）
     * <p>
     * GPS/谷歌（国外） 转 百度地图
     *
     * @param lat 纬度
     * @param lon 经度
     * @return double 数组，第一位是维度，第二位是经度
     */
    public static double[] wgs84ToBd09(double lat, double lon) {
        double[] doubles = wgs84ToGcj02(lat, lon);
        return gcj02ToBd09(doubles[0], doubles[1]);
    }

    /**
     * Out of china boolean.
     *
     * @param lat the lat
     * @param lon the lon
     * @return boolean boolean
     * @Description 判断是否在中国范围内
     */
    public static boolean outOfChina(double lat, double lon) {
        if (lon < 72.004 || lon > 137.8347) {
            return true;
        }
        return lat < 0.8293 || lat > 55.8271;
    }

    /**
     * transform
     *
     * @param lat lat
     * @param lon lon
     * @return double
     */
    private static double[] transform(double lat, double lon) {
        double dLat = transformLat(lon - 105.0, lat - 35.0);
        double dLon = transformLon(lon - 105.0, lat - 35.0);
        double radLat = lat / 180.0 * PI;
        double magic = Math.sin(radLat);
        magic = 1 - EE * magic * magic;
        double sqrtMagic = Math.sqrt(magic);
        dLat = (dLat * 180.0) / ((A * (1 - EE)) / (magic * sqrtMagic) * PI);
        dLon = (dLon * 180.0) / (A / sqrtMagic * Math.cos(radLat) * PI);
        double mgLat = lat + dLat;
        double mgLon = lon + dLon;
        return new double[]{mgLat, mgLon};
    }

    /**
     * transform
     *
     * @param x the x
     * @param y the y
     * @return double
     */
    private static double transformLat(double x, double y) {
        double ret = -100.0 + 2.0 * x + 3.0 * y + 0.2 * y * y + 0.1 * x * y + 0.2 * Math.sqrt(Math.abs(x));
        ret += (20.0 * Math.sin(6.0 * x * PI) + 20.0 * Math.sin(2.0 * x * PI)) * 2.0 / 3.0;
        ret += (20.0 * Math.sin(y * PI) + 40.0 * Math.sin(y / 3.0 * PI)) * 2.0 / 3.0;
        ret += (160.0 * Math.sin(y / 12.0 * PI) + 320 * Math.sin(y * PI / 30.0)) * 2.0 / 3.0;
        return ret;
    }

    /**
     * Transform lon double.
     *
     * @param x the x
     * @param y the y
     * @return double
     */
    private static double transformLon(double x, double y) {
        double ret = 300.0 + x + 2.0 * y + 0.1 * x * x + 0.1 * x * y + 0.1 * Math.sqrt(Math.abs(x));
        ret += (20.0 * Math.sin(6.0 * x * PI) + 20.0 * Math.sin(2.0 * x * PI)) * 2.0 / 3.0;
        ret += (20.0 * Math.sin(x * PI) + 40.0 * Math.sin(x / 3.0 * PI)) * 2.0 / 3.0;
        ret += (150.0 * Math.sin(x / 12.0 * PI) + 300.0 * Math.sin(x / 30.0 * PI)) * 2.0 / 3.0;
        return ret;
    }


}
