package com.swd.ljdw.location.util;

/**
 * @ClassName DistanceUtils
 * @Author wuyz
 * @Date 2023/1/11 10:54
 **/

import com.swd.ljdw.location.entity.po.PhonePosition;
import org.gavaghan.geodesy.Ellipsoid;
import org.gavaghan.geodesy.GeodeticCalculator;
import org.gavaghan.geodesy.GeodeticCurve;
import org.gavaghan.geodesy.GlobalCoordinates;


public class DistanceUtils {
    /**
     * 根据经纬度计算距离
     *
     * @param lon1 经度1
     * @param lat1 纬度1
     * @param lon2 经度2
     * @param lat2 纬度2
     * @return 距离 （m）
     */
    public static double getDistanceByString(String lon1, String lat1, String lon2, String lat2) {
        GlobalCoordinates source = new GlobalCoordinates(Double.parseDouble(lat1), Double.parseDouble(lon1));
        GlobalCoordinates target = new GlobalCoordinates(Double.parseDouble(lat2), Double.parseDouble(lon2));
        GeodeticCurve geoCurve = new GeodeticCalculator().calculateGeodeticCurve(Ellipsoid.Sphere, source, target);
        double distance = geoCurve.getEllipsoidalDistance();
        return distance;
    }

    public static double getDistance(Double lon1, Double lat1, Double lon2, Double lat2) {
        GlobalCoordinates source = new GlobalCoordinates(lat1, lon1);
        GlobalCoordinates target = new GlobalCoordinates(lat2, lon2);
        GeodeticCurve geoCurve = new GeodeticCalculator().calculateGeodeticCurve(Ellipsoid.Sphere, source, target);
        double distance = geoCurve.getEllipsoidalDistance();
        return distance;
    }

    public static Double calculateDistance(PhonePosition phonePosition, PhonePosition lastPosition) {
        return DistanceUtils.getDistance(phonePosition.getLon(), phonePosition.getLat(), lastPosition.getLon(), lastPosition.getLat());
    }

}
