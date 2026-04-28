package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.multimedia.entity.dto.Point;

/**
 * 校准service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface CalibrateService {
    /**
     * 通用校准接口
     * @param point
     * @param from
     * @param to
     */
    Point calibrate(Point point, Integer from, Integer to);

    /**
     * 获取校准点
     */
    Point calibrateOffSet(double lo, double la, int mapType);

//    /**
//     * 通用校准经纬度
//     * @param lat
//     * @param lon
//     * @param mapType
//     * @return
//     */
//    Coordinate calCoordinate(Double lat, Double lon, Integer mapType);
//    /**
//     * 校准位置
//     * @param position
//     * @param mapType
//     */
//    void calPosition(Position position, Integer mapType);
//
//    /**
//     * 校准轨迹
//     * @param position
//     * @param mapType
//     */
//    void calPosition(List<Position> positions, Integer mapType);
}
