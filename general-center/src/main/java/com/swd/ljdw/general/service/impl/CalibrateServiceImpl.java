package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.general.config.properties.ChinaMapProperty;
import com.swd.ljdw.general.entity.pojo.Coordinate;
import com.swd.ljdw.general.entity.pojo.Point;
import com.swd.ljdw.general.entity.pojo.Position;
import com.swd.ljdw.general.service.CalibrateService;
import com.swd.ljdw.general.util.MapUtils;
import com.swd.ljdw.general.util.calibrate.CalibrateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.List;

@Service("calibrateService")
public class CalibrateServiceImpl implements CalibrateService {
    @Autowired
    private ChinaMapProperty chinaMapProperty;

    /**
     * 经纬度格式化
     */
    private DecimalFormat df = new DecimalFormat("#.######");

    /**
     * 经纬度转换（原始坐标、百度坐标、谷歌坐标之间相互转换）, x 或 y 为Null 时 直接返回
     */
    @Override
    public Point calibrate(Point point, Integer from, Integer to) {
        if (point.getX() == null || point.getY() == null) {
            return point;
        }
        if (from.equals(MapConstant.MAP_ORI) && to.equals(MapConstant.MAP_BAIDU)) {
            /*原始到百度*/
            point = calibrate(point, MapConstant.MAP_BAIDU);
        } else if (from.equals(MapConstant.MAP_ORI) && to.equals(MapConstant.MAP_GOOGLE)) {
            /*原始到谷歌*/
            point = calibrate(point, MapConstant.MAP_GOOGLE);
        } else if (from.equals(MapConstant.MAP_BAIDU) && to.equals(MapConstant.MAP_ORI)) {
            /*百度到原始*/
            point = baiduToOrigial(point);
        } else if (from.equals(MapConstant.MAP_GOOGLE) && to.equals(MapConstant.MAP_ORI)) {
            /*谷歌到原始*/
            point = googleToOrigial(point);
        } else if (from.equals(MapConstant.MAP_GAODE) && to.equals(MapConstant.MAP_ORI)) {
			/*高德到原始*/
			point = gaoDeToOrigial(point);
		}

        return point;
    }

    /**
     * 获取校准点
     */
    @Override
    public Point calibrateOffSet(double lo, double la, int mapType) {
//		Point point=new Point(lo,la);
//
//		/**国外区域不做校准*/
//		if(MapUtils.isInPolygon(lo, la, ChinaMapConstant.pts)){
//			if(MapConstant.MAP_BAIDU==mapType){
//				double[] latlng=CalibrateUtil.oriToBaidu(la, lo);
//				point.setX(latlng[1]);
//				point.setY(latlng[0]);
//			}else if(MapConstant.MAP_GOOGLE==mapType){
//				double[] latlng=CalibrateUtil.oriToGoogle(la, lo);
//				point.setX(latlng[1]);
//				point.setY(latlng[0]);
//			}
//		}
//		return point;

		Point point=new Point(lo,la);
		//进行校准---国外区域不做校准
		if(MapConstant.MAP_BAIDU==mapType){
			if(MapUtils.isInPolygon(lo, la, chinaMapProperty.getPtsBaidu())){
				double[] latlng=CalibrateUtil.oriToBaidu(la, lo);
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
	
	/**获取逆向校准点*/
	public Point calibrateRecerseOffSet(double lo, double la, int mapType) {
//		Point point = new Point(lo, la);
//		/** 国外区域不做校准 */
//		if (MapUtils.isInPolygon(lo, la, ChinaMapConstant.pts)) {
//			if (MapConstant.MAP_BAIDU == mapType) {
//				double[] latlng = CalibrateUtil.baiduToOri(la, lo);
//				point.setX(latlng[1]);
//				point.setY(latlng[0]);
//			} else if (MapConstant.MAP_GOOGLE == mapType) {
//				double[] latlng = CalibrateUtil.googleToOri(la, lo);
//				point.setX(latlng[1]);
//				point.setY(latlng[0]);
//			}
//		}
//		return point;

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
	public void calPosition(Position position, Integer mapType) {
		double lng = position.getLon();
		double lat = position.getLat();
		
		Point p = calibrateOffSet(lng, lat,mapType);
		position.setLonc(Double.parseDouble(df.format(p.getX())));
		position.setLatc(Double.parseDouble(df.format(p.getY())));
	}
	
	@Override
	public Coordinate calCoordinate(Double lat, Double lon, Integer mapType) {
		Coordinate  coor = new Coordinate();
		Point p = calibrateOffSet(lon, lat, mapType);
		coor.setLonc(Double.parseDouble(df.format(p.getX())));
		coor.setLatc(Double.parseDouble(df.format(p.getY())));
		return coor;
	} 


    @Override
    public void calPosition(List<Position> positions, Integer mapType) {
        for (Position p : positions) {
            calPosition(p, mapType);
        }
    }

}  