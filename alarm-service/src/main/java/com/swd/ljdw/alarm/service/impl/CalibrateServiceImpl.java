package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.config.ChinaMapProperty;
import com.swd.ljdw.alarm.entity.dto.mid.Coordinate;
import com.swd.ljdw.alarm.entity.dto.mid.Point;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanAddDto;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanUpdateDto;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.entity.po.UserFence;
import com.swd.ljdw.alarm.service.CalibrateService;
import com.swd.ljdw.alarm.util.CalibrateUtil;
import com.swd.ljdw.alarm.util.GeoUtil;
import com.swd.ljdw.alarm.util.MapUtils;
import com.swd.ljdw.commons.constant.MapConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

@Service
public class CalibrateServiceImpl implements CalibrateService {
    @Autowired
    private ChinaMapProperty chinaMapProperty;

	/**
	 * 经纬度格式化
	 */
	private DecimalFormat df = new DecimalFormat("#.######");

    /**
     * 获取校准点
     */
    @Override
    public Point calibrateOffSet(double lo, double la, int mapType) {
		Point point=new Point(lo,la);
		//进行校准---国外区域不做校准
		if(MapConstant.MAP_BAIDU==mapType){
			if(MapUtils.isInPolygon(lo, la, chinaMapProperty.getPtsBaidu())){
				double[] latlng= CalibrateUtil.oriToBaidu(la, lo);
				point.setX(latlng[1]);
				point.setY(latlng[0]);
			}
		}else if(MapConstant.MAP_GOOGLE==mapType){
			if(MapUtils.isInPolygon(lo, la, chinaMapProperty.getPtsGuge())) {
				double[] latlng=CalibrateUtil.oriToGoogle(la, lo);
				point.setX(latlng[1]);
				point.setY(latlng[0]);
			}
		}else if(MapConstant.MAP_GAODE==mapType){
			if(MapUtils.isInPolygon(lo, la, chinaMapProperty.getPtsGaode())) {
				double[] latlng=CalibrateUtil.oriToGoogle(la, lo);
				point.setX(latlng[1]);
				point.setY(latlng[0]);
			}
		}
		point.setX(Double.parseDouble(df.format(point.getX())));
		point.setY(Double.parseDouble(df.format(point.getY())));
		return point;
	}
	
	@Override
	public Coordinate calCoordinate(Double lat, Double lon, Integer mapType) {
		Coordinate coor = new Coordinate();
		Point p = calibrateOffSet(lon, lat, mapType);
		coor.setLonc(Double.parseDouble(df.format(p.getX())));
		coor.setLatc(Double.parseDouble(df.format(p.getY())));
		return coor;
	}

	@Override
	public void calCarFence(CarFence carFence, Integer oriMapType, Integer targetMapType) {
		List<Point> points = GeoUtil.getPoints(carFence);
		List<Point> pointCs = new ArrayList<>();
		for (Point point : points) {
			pointCs.add(calibrate(point, oriMapType, targetMapType));
		}
		String pointToString = GeoUtil.getPointToString(carFence.getType(), pointCs);
		carFence.setPoints(pointToString);
	}

	/**
	 * 经纬度转换（原始坐标、百度坐标、谷歌坐标之间相互转换）, x 或 y 为Null 时 直接返回
	 */
	public Point calibrate(Point point, Integer from, Integer to) {
		if (point.getX() == null || point.getY() == null) {
			return point;
		}
		if (from == MapConstant.MAP_ORI && to == MapConstant.MAP_BAIDU) {
			/*原始到百度*/
			point = calibrate(point, MapConstant.MAP_BAIDU);
		} else if (from == MapConstant.MAP_ORI && to == MapConstant.MAP_GOOGLE) {
			/*原始到谷歌*/
			point = calibrate(point, MapConstant.MAP_GOOGLE);
		} else if (from == MapConstant.MAP_BAIDU && to == MapConstant.MAP_ORI) {
			/*百度到原始*/
			point = baiduToOrigial(point);
		} else if (from == MapConstant.MAP_GOOGLE && to == MapConstant.MAP_ORI) {
			/*谷歌到原始*/
			point = googleToOrigial(point);
		} else if (from == MapConstant.MAP_GAODE && to == MapConstant.MAP_ORI) {
			/*高德到原始*/
			point = gaoDeToOrigial(point);
		}

		return point;
	}

	/**经纬度校准*/
	public Point calibrate(Point point, Integer mapType) {
		Point cP=calibrateOffSet(point.getX(), point.getY(), mapType);
		return new Point(Double.parseDouble(df.format(cP.getX())),Double.parseDouble(df.format(cP.getY())));
	}

	/**百度坐标转原始坐标*/
	public Point baiduToOrigial(Point point) {
		Point bP=calibrateRecerseOffSet(point.getX(), point.getY(), MapConstant.MAP_BAIDU);
		return new Point(Double.parseDouble(df.format(bP.getX())),Double.parseDouble(df.format(bP.getY())));
	}

	/**获取逆向校准点*/
	public Point calibrateRecerseOffSet(double lo, double la, int mapType) {
		Point point=new Point(lo,la);
		//进行校准---国外区域不做校准
		if(MapConstant.MAP_BAIDU==mapType){
			if(MapUtils.isInPolygon(lo, la, chinaMapProperty.getPtsBaidu())){
				double[] latlng= CalibrateUtil.baiduToOri(la, lo);
				point.setX(latlng[1]);
				point.setY(latlng[0]);
			}
		}else if(MapConstant.MAP_GOOGLE==mapType){
			if(MapUtils.isInPolygon(lo, la, chinaMapProperty.getPtsGuge())) {
				double[] latlng= CalibrateUtil.googleToOri(la, lo);
				point.setX(latlng[1]);
				point.setY(latlng[0]);
			}
		}else if(MapConstant.MAP_GAODE==mapType){
			if(MapUtils.isInPolygon(lo, la, chinaMapProperty.getPtsGaode())) {
				double[] latlng= CalibrateUtil.googleToOri(la, lo);
				point.setX(latlng[1]);
				point.setY(latlng[0]);
			}
		}
		return point;
	}

	/**谷歌坐标转原始坐标*/
	public Point googleToOrigial(Point point) {
		Point bP=calibrateRecerseOffSet(point.getX(), point.getY(), MapConstant.MAP_GOOGLE);
		return new Point(Double.parseDouble(df.format(bP.getX())),Double.parseDouble(df.format(bP.getY())));
	}

	/**高德坐标转原始坐标*/
	public Point gaoDeToOrigial(Point point) {
		Point bP=calibrateRecerseOffSet(point.getX(), point.getY(), MapConstant.MAP_GAODE);
		return new Point(Double.parseDouble(df.format(bP.getX())),Double.parseDouble(df.format(bP.getY())));
	}

	@Override
	public void calPathPlanAdd(PathPlanAddDto pathPlanAddDto) {
		//长度异常双点的数据过滤掉
		String[] pointArray = pathPlanAddDto.getPoints().split(";");
		String filterPoint = "";
		for (int i = 0; i < pointArray.length; i++) {
			String[] lonlat = pointArray[i].split(",");
			if (lonlat.length == 2) {
				if (lonlat[0].indexOf(".") != -1 || lonlat[1].indexOf(".") != -1) {
					String ss1 = lonlat[0].substring(lonlat[0].indexOf(".") + 1, lonlat[0].length());
					String ss2 = lonlat[1].substring(lonlat[1].indexOf(".") + 1, lonlat[1].length());
					if (ss1.indexOf(".") == -1 && ss2.indexOf(".") == -1) {
						filterPoint += lonlat[0] + "," + lonlat[1] + ";";
					}
				}
			}
		}

		List<Point> points = GeoUtil.getPoints(filterPoint);
		pathPlanAddDto.setPoints(GeoUtil.getPointToString(points));
	}

	@Override
	public void calPathPlanUpdate(PathPlanUpdateDto pathPlanUpdateDto, Integer oriMapType, Integer targetMapType) {
		List<Point> points = GeoUtil.getPoints(pathPlanUpdateDto.getPoints());

		List<Point> pointCs = new ArrayList<>();
		for (Point point : points) {
			pointCs.add(calibrate(point, oriMapType, targetMapType));
		}

		pathPlanUpdateDto.setPoints(GeoUtil.getPointToString(pointCs));
	}

	@Override
	public void calCarAlarm(List<CarAlarm> carAlarms, Integer mapType) {
		for (CarAlarm carAlarm : carAlarms) {
			double lng = carAlarm.getLon();
			double lat = carAlarm.getLat();
			Point p = calibrateOffSet(lng, lat,mapType);
			carAlarm.setLonC(Double.parseDouble(df.format(p.getX())));
			carAlarm.setLatC(Double.parseDouble(df.format(p.getY())));
		}
	}


	@Override
	public void calUserFence(UserFence userFence, Integer oriMapType, Integer targetMapType) {
		List<Point> points=GeoUtil.getPoints(userFence.getPoints());

		List<Point> pointCs=new ArrayList<Point>();
		for(Point point:points){
			pointCs.add(calibrate(point,oriMapType,targetMapType));
		}

		userFence.setPoints(GeoUtil.getPointToString(pointCs));
	}
}  