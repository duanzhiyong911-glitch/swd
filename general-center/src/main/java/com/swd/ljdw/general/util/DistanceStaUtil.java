package com.swd.ljdw.general.util;

import com.swd.ljdw.api.pojo.general.PositionDistance;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.commons.constant.PointTypeGroupConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.base.core.exception.BaseException;
import org.apache.commons.collections.CollectionUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

/**
 * 行程统计
 * @author Leon
 * 2018年8月29日 下午9:12:02
 */
public class DistanceStaUtil {

	/**默认加油量*/
	private static final  Double OILING = -20D;

	/**消耗量*/
	private static final  Double CONSUME = 10D;
	/**行程间隔 60 分钟*/
	private static final  long DRIVE_SPAN_MILLIS_SECOND = 61 * 60 * 1000;
	/** 运动-静止 判定为停留 */
	private static final long RUN_TO_STOP_MILLIS_SECOND = 3 * 60 * 1000;

	/**获取*行程间隔 20 分钟*/
	public static long getDriveSpanTime() {
		return DRIVE_SPAN_MILLIS_SECOND;
	}
	/**
	 * 按imei进行汇总统计，数据无法提前过滤
	 * @param positions
	 * @return
	 */
	public static List<GroupByCarSta> mileageImeiSta(List<Position> positions){
		if(positions==null||positions.size()==0) {
			return new ArrayList<>(0);
		}
		//按IMEI进行数据分类
		Map<String, List<Position>> imeiPositionMap = new LinkedHashMap<>();
		for(Position position : positions) {
			String imei = position.getImei();
			List<Position> positionList = imeiPositionMap.get(imei);
			if (positionList == null || positionList.size()==0) {
				positionList = new ArrayList<>();
				positionList.add(position);
				imeiPositionMap.put(imei, positionList);
			} else {
				positionList.add(position);
			}
		}

		List<GroupByCarSta> mileageImeiStaList = new ArrayList<>(imeiPositionMap.size());
		for (Entry<String, List<Position>> entry : imeiPositionMap.entrySet()) {
			List<Position> positionDB = entry.getValue();
			positionDB = HistoryFilterUtil.filterPositionByPointType(positionDB, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
			// TODO car
			//过滤异常轨迹
			List<Position> trackPositions = HistoryFilterUtil.filterPosition(Boolean.TRUE, null, positionDB, 180L, false);
			if (trackPositions == null || trackPositions.size() == 0) {
				continue;
			}
			GroupByCarSta mileageImeiSta = new GroupByCarSta();
			mileageImeiSta.setImei(trackPositions.get(0).getImei());
			mileageImeiSta.setMileage(trackPositions.get(trackPositions.size() - 1).getMileage());
			int stopCount = 0;
			for (Position position : trackPositions) {
				if (position.getIsStop()) {
					++stopCount;
				}
			}
			mileageImeiSta.setStopCount(stopCount);
			mileageImeiStaList.add(mileageImeiSta);
		}
		return mileageImeiStaList;
	}
	
	public static GroupByCarSta mileageSumForSingalImei(List<Position> filterPositions){
			if(filterPositions==null||filterPositions.size()==0) {
				return null;
			}
			
			GroupByCarSta mileageImeiSta =  new GroupByCarSta();
			mileageImeiSta.setImei(filterPositions.get(0).getImei());
			mileageImeiSta.setMileage(0);
			for(Position filterPosition:filterPositions) {
				//-1是补传的数据
				if(filterPosition.getSignalMile()<=0) {
					continue;
				}
				mileageImeiSta.setMileage(mileageImeiSta.getMileage()+filterPosition.getSignalMile());
			}
		
		return mileageImeiSta;
	}
	
	public static Integer oilVolumeSta(List<Position> positions){
		if(positions==null||positions.size()==0) {
			return null;
		}
		
		List<Integer> oilVolList = new ArrayList<>();
		for(Position position:positions) {
			//解析单个油箱油量：主油箱,副油箱
			List<Integer> oilVols = new ArrayList<>();
			String[] oilTanks = {"ov","ov1"};
			for(String oilTank:oilTanks) {
				String ovStr = CarStatusUtil.parseExData(oilTank, position.getExData());
				if(StringUtil.isNotBlank(ovStr)) {
					oilVols.add(Integer.valueOf(ovStr));
				}
			}
			//汇总油量
			if(oilVols.size()>0) {
				int oilSum = 0;
				for(Integer oilVol:oilVols) {
					oilSum = oilSum + oilVol;
				}
				oilVolList.add(oilSum);
			}
		}
		//一条数据无法做统计
		if(oilVolList.size()<=1) {
			return null;
		}
		
		int oilConsumption = 0;
		for(int i=1;i<oilVolList.size();i++) {
			Integer preVol = oilVolList.get(i-1);
			Integer currentVol = oilVolList.get(i);
			Integer oilGap = currentVol - preVol;
			if(oilGap<0) {
				oilConsumption = oilConsumption + oilGap*(-1);
			}
		}
		return oilConsumption;
	}

//	/**
//	 * 获取运动的行程段 原版
//	 */
//	public static List<List<Position>> getDriveSpanPosition(List<Position> positions){
//		List<List<Position>> driveSpanList = new ArrayList<>();
//		List<Position> driveSpan = new ArrayList<>();
//		//一条数据没有统计意义，不处理
//		if (positions == null || positions.size() <= 1) {
//			return driveSpanList;
//		}
//
//		for (Position position : positions) {
//			//补发数据不做统计,signalMile为0静止不做统计
//			if (position.getStopTime() < 0 || position.getSignalMile() <= 0) {
//				continue;
//			}
//
//			//运动结束的定位点
//			if (position.getSpeed().equals(0)) {
//				driveSpan.add(position);
//				//只有运动结束的定位点，没有统计意义
//				if (driveSpan.size() <= 1) {
//					driveSpan = new ArrayList<>();
//					continue;
//				}
//				driveSpanList.add(driveSpan);
//				driveSpan = new ArrayList<>();
//				continue;
//			}
//			if (driveSpan.size() == 0) {
//				position.setStopTime(0);
//				position.setSignalMile(0);
//			}
//			//运动过程中的定位数据
//			driveSpan.add(position);
//		}
//		return driveSpanList;
//	}

	/**
	 * 获取运动的行程段
	 */
	public static List<List<Position>> getDriveSpanPosition(List<Position> positions, Long intervalTime){
		intervalTime = intervalTime == null ? RUN_TO_STOP_MILLIS_SECOND : intervalTime * 1000;

		List<List<Position>> driveSpanList = new ArrayList<>();
		List<Position> driveSpan = new ArrayList<>();
		//一条数据没有统计意义，不处理
		if (positions == null || positions.size() <= 1) {
			return driveSpanList;
		}
		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);

		Position prePos = positions.get(0);
		Position curPos;
		try {
			long preTime = sdf.parse(prePos.getPointDt()).getTime();
			long curTime;
			// 最近的运动时间
			long lastRunTime = 0;
			for (int i = 0; i < positions.size(); i++) {
				curPos = positions.get(i);
				curTime = sdf.parse(curPos.getPointDt()).getTime();
				//补发数据不做统计,signalMile为0静止不做统计
				if (curPos.getStopTime() < 0 || curPos.getSignalMile() < 0) {
					preTime = curTime;
					continue;
				}

				//运动结束的定位点
				if (isTripeOver(curPos, curTime, preTime, lastRunTime, driveSpan, intervalTime)) {
					//只有运动结束的定位点，没有统计意义
					if (driveSpan.size() == 0) {
						preTime = curTime;
						continue;
					}

					// <= 阈值,添加当前点
					if (curTime - preTime <= DRIVE_SPAN_MILLIS_SECOND) {
						driveSpan.add(curPos);
					}

					//结束
					if (driveSpan.size() > 1) {
						driveSpanList.add(driveSpan);
					}
					driveSpan = new ArrayList<>();
					preTime = curTime;
					continue;
				}

				lastRunTime = curTime;

				//modify by zzc 2021-12-04 第一次运动的起始点里程置0
				if (driveSpan.size() == 0 && driveSpanList.size() == 0) {
					curPos.setStopTime(0);
					curPos.setSignalMile(0);
				}
				//运动过程中的定位数据
				driveSpan.add(curPos);
				preTime = curTime;
			}
			// 最后一个运动区间
			if(driveSpan.size() > 1){
				driveSpanList.add(driveSpan);
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return driveSpanList;
	}

	public static List<List<PositionDistance>> getDriveSpanPositionDistance(List<PositionDistance> positions, Long intervalTime){
		intervalTime = intervalTime == null ? RUN_TO_STOP_MILLIS_SECOND : intervalTime * 1000;

		List<List<PositionDistance>> driveSpanList = new ArrayList<>();
		List<PositionDistance> driveSpan = new ArrayList<>();
		//一条数据没有统计意义，不处理
		if (positions == null || positions.size() <= 1) {
			return driveSpanList;
		}
		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);

		PositionDistance prePos = positions.get(0);
		PositionDistance curPos;
		try {
			long preTime = sdf.parse(prePos.getPointDt()).getTime();
			long curTime;
			// 最近的运动时间
			long lastRunTime = 0;
			for (int i = 0; i < positions.size(); i++) {
				curPos = positions.get(i);
				curTime = sdf.parse(curPos.getPointDt()).getTime();
				//补发数据不做统计,signalMile为0静止不做统计
				if (curPos.getStopTime() < 0 || curPos.getSignalMile() < 0) {
					preTime = curTime;
					continue;
				}

				//运动结束的定位点
				if (isTripeOverDistance(curPos, curTime, preTime, lastRunTime, driveSpan, intervalTime)) {
					//只有运动结束的定位点，没有统计意义
					if (driveSpan.size() == 0) {
						preTime = curTime;
						continue;
					}

					// <= 阈值,添加当前点
					if (curTime - preTime <= DRIVE_SPAN_MILLIS_SECOND) {
						driveSpan.add(curPos);
					}

					//结束
					if (driveSpan.size() > 1) {
						driveSpanList.add(driveSpan);
					}
					driveSpan = new ArrayList<>();
					preTime = curTime;
					continue;
				}

				lastRunTime = curTime;

				//modify by zzc 2021-12-04 第一次运动的起始点里程置0
				if (driveSpan.size() == 0 && driveSpanList.size() == 0) {
					curPos.setStopTime(0);
					curPos.setSignalMile(0);
				}
				//运动过程中的定位数据
				driveSpan.add(curPos);
				preTime = curTime;
			}
			// 最后一个运动区间
			if(driveSpan.size() > 1){
				driveSpanList.add(driveSpan);
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return driveSpanList;
	}


	public static List<DistanceSta> getDriveSpanStatisticAll(Long carId, List<List<Position>> driveSpanList){
		if(driveSpanList==null||driveSpanList.size()==0) {
			return new ArrayList<>();
		}

		List<DistanceSta> distanceStas=new ArrayList<>(driveSpanList.size());
		int maxSpeed;
		for(List<Position> driveSpan:driveSpanList) {
			DistanceSta distanceSta = new DistanceSta();
			distanceSta.setCarId(carId);
			distanceSta.setMileage(0);
			//一条数据没有统计意义，不处理
			if (driveSpan == null || driveSpan.size() <= 1) {
				break;
			}
			Position startPos = driveSpan.get(0);
			Position endPos = driveSpan.get(driveSpan.size()-1);
			distanceSta.setStartLon(startPos.getLon());
			distanceSta.setStartLat(startPos.getLat());
			distanceSta.setStartTime(startPos.getPointDt());
			distanceSta.setImei(startPos.getImei());
			String startOv = ExDataUtil.getKeyValue(startPos.getExData(), "ov");
			String startOv2 = ExDataUtil.getKeyValue(startPos.getExData(), "ov2");
			if (StringUtil.isNotBlank(startOv)) {
				distanceSta.setStartOil(Integer.parseInt(startOv));
			}
			if (StringUtil.isNotBlank(startOv2)) {
				distanceSta.setStartOil1(Integer.parseInt(startOv2));
			}

			distanceSta.setEndLon(endPos.getLon());
			distanceSta.setEndLat(endPos.getLat());
			distanceSta.setEndTime(endPos.getPointDt());
			String endOv = ExDataUtil.getKeyValue(endPos.getExData(), "ov");
			String endOv2 = ExDataUtil.getKeyValue(endPos.getExData(), "ov2");
			if (StringUtil.isNotBlank(endOv)) {
				distanceSta.setEndOil(Integer.parseInt(endOv));
			}
			if (StringUtil.isNotBlank(endOv2)) {
				distanceSta.setEndOil1(Integer.parseInt(endOv2));
			}
			//里程汇总
			maxSpeed = 0;
			for(Position position:driveSpan) {
				maxSpeed = Math.max(maxSpeed, position.getSpeed());
				distanceSta.setMileage(distanceSta.getMileage()+position.getSignalMile());
			}
			distanceSta.setMaxSpeed(maxSpeed);
			//平均速度
			Integer timeInterval=DateTimeUtil.getTime(distanceSta.getStartTime(), distanceSta.getEndTime());
			Double averageSpeed = (distanceSta.getMileage()*1.0/(timeInterval*1000))*60*60;
			distanceSta.setAverageSpeed(averageSpeed.intValue());

			distanceStas.add(distanceSta);
		}
		return distanceStas;
	}

	/**
	 * 新方法，变更实体，去除无用计算
	 * @param carId
	 * @param driveSpanList
	 * @return
	 */
	public static List<DistanceSta> getDriveSpanStatisticAllNew(Long carId, List<List<PositionDistance>> driveSpanList){
		if(driveSpanList==null||driveSpanList.size()==0) {
			return new ArrayList<>();
		}

		List<DistanceSta> distanceStas=new ArrayList<>(driveSpanList.size());
		int maxSpeed;
		for(List<PositionDistance> driveSpan:driveSpanList) {
			DistanceSta distanceSta = new DistanceSta();
			distanceSta.setCarId(carId);
			distanceSta.setMileage(0);
			//一条数据没有统计意义，不处理
			if (driveSpan == null || driveSpan.size() <= 1) {
				break;
			}
			PositionDistance startPos = driveSpan.get(0);
			PositionDistance endPos = driveSpan.get(driveSpan.size()-1);
			distanceSta.setStartLon(startPos.getLon());
			distanceSta.setStartLat(startPos.getLat());
			distanceSta.setStartTime(startPos.getPointDt());

			distanceSta.setEndLon(endPos.getLon());
			distanceSta.setEndLat(endPos.getLat());
			distanceSta.setEndTime(endPos.getPointDt());

			//里程汇总
			maxSpeed = 0;
			for(PositionDistance position:driveSpan) {
				maxSpeed = Math.max(maxSpeed, position.getSpeed());
				distanceSta.setMileage(distanceSta.getMileage()+position.getSignalMile());
			}
			distanceSta.setMaxSpeed(maxSpeed);
			//平均速度
			Integer timeInterval=DateTimeUtil.getTime(distanceSta.getStartTime(), distanceSta.getEndTime());
			Double averageSpeed = (distanceSta.getMileage()*1.0/(timeInterval*1000))*60*60;
			distanceSta.setAverageSpeed(averageSpeed.intValue());

			distanceStas.add(distanceSta);
		}
		return distanceStas;
	}



	public static List<DistanceSta> getDriveSpanStatisticAllByFilter(Long carId, List<List<Position>> driveSpanList,Integer mileage, Integer driveTime){
		if(driveSpanList==null||driveSpanList.size()==0) {
			return new ArrayList<>();
		}

		List<DistanceSta> distanceStas=new ArrayList<>(driveSpanList.size());
		int maxSpeed;
		for(List<Position> driveSpan:driveSpanList) {
			DistanceSta distanceSta = new DistanceSta();
			distanceSta.setCarId(carId);
			distanceSta.setMileage(0);
			//一条数据没有统计意义，不处理
			if (driveSpan == null || driveSpan.size() <= 1) {
				break;
			}
			Position startPos = driveSpan.get(0);
			Position endPos = driveSpan.get(driveSpan.size()-1);
			distanceSta.setStartLon(startPos.getLon());
			distanceSta.setStartLat(startPos.getLat());
			distanceSta.setStartTime(startPos.getPointDt());
			distanceSta.setImei(startPos.getImei());
			String startOv = ExDataUtil.getKeyValue(startPos.getExData(), "ov");
			String startOv2 = ExDataUtil.getKeyValue(startPos.getExData(), "ov2");
			if (StringUtil.isNotBlank(startOv)) {
				distanceSta.setStartOil(Integer.parseInt(startOv));
			}
			if (StringUtil.isNotBlank(startOv2)) {
				distanceSta.setStartOil1(Integer.parseInt(startOv2));
			}

			distanceSta.setEndLon(endPos.getLon());
			distanceSta.setEndLat(endPos.getLat());
			distanceSta.setEndTime(endPos.getPointDt());
			String endOv = ExDataUtil.getKeyValue(endPos.getExData(), "ov");
			String endOv2 = ExDataUtil.getKeyValue(endPos.getExData(), "ov2");
			if (StringUtil.isNotBlank(endOv)) {
				distanceSta.setEndOil(Integer.parseInt(endOv));
			}
			if (StringUtil.isNotBlank(endOv2)) {
				distanceSta.setEndOil1(Integer.parseInt(endOv2));
			}
			//里程汇总
			maxSpeed = 0;
			for(Position position:driveSpan) {
				maxSpeed = Math.max(maxSpeed, position.getSpeed());
				distanceSta.setMileage(distanceSta.getMileage()+position.getSignalMile());
			}
			distanceSta.setMaxSpeed(maxSpeed);
			//平均速度
			Integer timeInterval= DateTimeUtil.getTime(distanceSta.getStartTime(), distanceSta.getEndTime());
			Double averageSpeed = (distanceSta.getMileage()*1.0/(timeInterval*1000))*60*60;
			distanceSta.setAverageSpeed(averageSpeed.intValue());
			// 里程筛选过滤
			if(mileage !=null && distanceSta.getMileage() < (mileage*1000)){
				continue;
			}
			//行驶时长过滤
			if( driveTime!=null &&  timeInterval < (driveTime * 60) ){
				continue;
			}
			distanceStas.add(distanceSta);
		}
		return distanceStas;
	}

	public static Map<String, Object> getDriveSpanStatisticByPage(Long carId, List<List<Position>> driveSpanList, Integer mileage, Integer driveTime, Integer pageNO, Integer rowCount){
		Map<String, Object> resultMap = new HashMap<>();
		if (driveSpanList == null || driveSpanList.size() == 0) {
			resultMap.put("list", new ArrayList<>());
			resultMap.put("count", 0);
			return resultMap;
		}

		//全部返回
		if(pageNO == -1){
			resultMap.put("list", getDriveSpanStatisticAll(carId, driveSpanList));
			resultMap.put("count", driveSpanList.size());
			return resultMap;
		}

		// 筛选
//		List<List<Position>> filterDriveSpanList = filter(driveSpanList, mileage, driveTime);
		List<List<Position>> filterList = new ArrayList<>();
		for (List<Position> list : driveSpanList) {
			if (CollectionUtils.isNotEmpty(list)) {
				filterList.add(list);
			}
		}
		if (filterList.size() == 0) {
			resultMap.put("list", new ArrayList<>());
			resultMap.put("count", 0);
			return resultMap;
		}
		//排序
		bubbleSort(filterList);
		//筛选 里程和行驶史称
		List<DistanceSta> driveSpanStatisticList = getDriveSpanStatisticAllByFilter(carId, filterList,mileage,driveTime);
		int maxIndex = driveSpanStatisticList.size() - 1;
		int startIndex = rowCount * (pageNO - 1);
		int endIndex = rowCount * pageNO;
		//边界处理
		if (startIndex > maxIndex) {
			resultMap.put("list", new ArrayList<>());
			resultMap.put("count", 0);
			return resultMap;
		}

		if (endIndex > maxIndex + 1) {
			endIndex = maxIndex + 1;
		}

		List<DistanceSta> driveSpanStatisticAll = driveSpanStatisticList.subList(startIndex, endIndex);
		resultMap.put("list", driveSpanStatisticAll);
		resultMap.put("count", driveSpanStatisticList.size());
		return resultMap;
	}

	public static Map<String, Object> getDriveSpanAnalysisByPage(Long carId, List<List<Position>> driveSpanList, Integer mileage, Integer driveTime, Integer pageNO, Integer rowCount){
		Map<String, Object> resultMap = new HashMap<>();
		if (driveSpanList == null || driveSpanList.size() == 0) {
			resultMap.put("list", new ArrayList<>());
			resultMap.put("count", 0);
			return resultMap;
		}

		//全部返回
		if(pageNO == -1){
			//排序
			bubbleSort(driveSpanList);
			resultMap.put("list", getDriveSpanStatisticAll(carId, driveSpanList));
			resultMap.put("count", driveSpanList.size());
			return resultMap;
		}

		// 筛选
		List<List<Position>> filterDriveSpanList = filter(driveSpanList, mileage, driveTime);
		List<List<Position>> filterList = new ArrayList<>();
		for (List<Position> list : filterDriveSpanList) {
			if (CollectionUtils.isNotEmpty(list)) {
				filterList.add(list);
			}
		}
		if (filterList.size() == 0) {
			resultMap.put("list", new ArrayList<>());
			resultMap.put("count", 0);
			return resultMap;
		}
		//排序
		bubbleSort(filterList);

		int maxIndex = filterList.size() - 1;
		int startIndex = rowCount * (pageNO - 1);
		int endIndex = rowCount * pageNO;
		//边界处理
		if (startIndex > maxIndex) {
			resultMap.put("list", new ArrayList<>());
			resultMap.put("count", 0);
			return resultMap;
		}

		if (endIndex > maxIndex + 1) {
			endIndex = maxIndex + 1;
		}
		List<DistanceSta> driveSpanStatisticAll = getDriveSpanStatisticAll(carId, filterList.subList(startIndex, endIndex));
		resultMap.put("list", driveSpanStatisticAll);
		resultMap.put("count", filterList.size());
		return resultMap;
	}

	public static List<List<Position>> filter(List<List<Position>> lists, Integer mileage, Integer driveTime) {
		List<List<Position>> driveSpanList = new ArrayList<>();
		for (List<Position> list : lists) {
			List<Position> positions = new ArrayList<>();
			list.stream().map(position -> {
				if (mileage == null && driveTime == null) {
					positions.add(position);
				}
				int dbMileage = position.getMileage() == null ? 0 : position.getMileage();
				if (mileage != null && dbMileage > (mileage * 1000)) {
					positions.add(position);
				}
				if (driveTime != null && DateTimeUtil.getSeconds(position.getStartTime(), position.getEndTime()) > (driveTime * 60)) {
					positions.add(position);
				}
				return positions;
			}).collect(Collectors.toList());
			driveSpanList.add(positions);
		}
		return driveSpanList;
	}

	public static void bubbleSort(List<List<Position>> array){
		for(int i=0;i<array.size()-1;i++){
			boolean flg=false;
			for(int j=0;j<array.size()-1-i;j++){
				Long t1=DateTimeUtil.StringToNumber(array.get(j).get(0).getPointDt());
				Long t2=DateTimeUtil.StringToNumber(array.get(j+1).get(0).getPointDt());
				if(t1<t2){
					List<Position> tmp=array.get(j);
					array.set(j,array.get(j+1));
					array.set(j+1,tmp);
					flg=true;
				}
			}
			if(flg==false){
				break;
			}
		}
	}

	public static Integer getSpeedDetail(List<Position> positions,Long carId,Integer pageNO,Integer rowCount,List<Position>speedPoints) {
		if (positions==null||positions.size()==0) {
			return 0;
		}
		List<List<Position>> spLists = new ArrayList<>();
		List<Position> speedList = new ArrayList<>();
		//TODO 优化思路 1. 记录上一次超速的时间，
		for (int i = 0; i < positions.size(); i++) {
			Position position = positions.get(i);
			Boolean overSpeed = ACCUtil.getOverSpeed(position.getAlarm());
			if (overSpeed) {
				speedList.add(position);
			}else {
				spLists.add(speedList);
				speedList = new ArrayList<>();
			}
			
		}
		List<Position> speedDetaiList = new ArrayList<>(spLists.size());
		for(List<Position> span :spLists) {
			if (span==null || span.size()<1) {
				continue;
			}
			Position lastPoint = span.get(span.size()-1);
			Boolean endAlarm = ACCUtil.getOverSpeed(lastPoint.getAlarm());
			
			if (endAlarm) {
				Position position = new Position();
				String startTime = span.get(0).getPointDt();
				String endTime = lastPoint.getPointDt();
				Double slon = span.get(0).getLon();
				Double slat = span.get(0).getLat();

				position.setCarId(carId);
				position.setStartTime(startTime);
				position.setEndTime(endTime);
				position.setLon(lastPoint.getLon());
				position.setLat(lastPoint.getLat());
				position.setPointDt(lastPoint.getPointDt());
				position.setSpeed(lastPoint.getSpeed());
				position.setAlarm(lastPoint.getAlarm());
				position.setSlon(slon);
				position.setSlat(slat);
				position.setExData(lastPoint.getExData());
				position.setDir(lastPoint.getDir());
				position.setIsStop(lastPoint.getIsStop());
				position.setPointType(lastPoint.getPointType());
				position.setSignalMile(lastPoint.getSignalMile());
				position.setStatus(lastPoint.getStatus());
				position.setImei(lastPoint.getImei());
				speedDetaiList.add(position);
			}
		}
		if (pageNO == -1) { //适配导出报表
			for(Position position :speedDetaiList) {
				speedPoints.add(position);
			}
			return speedDetaiList.size();
		}else {
			int maxIndex = speedDetaiList.size()-1;
			int startIndex = rowCount*(pageNO-1);
			int endIndex = rowCount*pageNO;
			
			if (startIndex>maxIndex) {
				speedPoints = new ArrayList<Position>();
				return speedDetaiList.size();
			}
			if (endIndex>maxIndex+1) {
				endIndex = maxIndex+1;
			}
			speedPoints.addAll(speedDetaiList.subList(startIndex, endIndex));
			return speedDetaiList.size();
		}
		
	}

	/***
	 * 获取停留时间-小于180s则返回0
	 * @param sdf
	 * @param startMillisTime
	 * @param position
	 * @return 毫秒
	 */
	public static long getStopMillisTime(SimpleDateFormat sdf, long startMillisTime, Position position) {
		Integer stopMillisTimes = 0;
		Integer stopInterval = 180;
		Integer stopTime = position.getStopTime();
		if (stopTime <= stopInterval) {
			return stopMillisTimes;
		}
		long pointTime = DateTimeUtil.getMillisTime(sdf, position.getPointDt());
		Date stopDate = new Date(pointTime - (stopTime * 1000));
		//大于 指定的开始时间， 不需要处理
		if (stopDate.getTime() > startMillisTime) {
			return pointTime - stopDate.getTime();
		}

		long seconds = Math.abs(startMillisTime - pointTime);
		if (seconds > stopInterval * 1000) {
			return seconds;
		} else {
			return stopTime * 1000;
		}
	}



	public static Integer getStopDetailAndAccByPage(List<Position> positions, Long carId, Boolean accFlag, Integer stopInterval,
			Integer pageNO, Integer rowCount, List<StopDetail> stopDetails){
/*		if(positions==null||positions.size()==0) {
			return 0;
		}
		
		List<List<Position>> spanList = new ArrayList<>();
		List<Position> stopAndAccSpan = new ArrayList<Position>();
		Boolean accStatus = null;
		for(int i=0;i<positions.size();i++) {
			Position position = positions.get(i);
			Boolean acc = ACCUtil.getAccStatus(position.getStatus());//判断是否acc开
			if(accStatus==null||(position.getSpeed()==0&&acc.equals(accStatus))) {
				accStatus = acc;
				stopAndAccSpan.add(position);
			}else {
				spanList.add(stopAndAccSpan);
				stopAndAccSpan = new ArrayList<>();
				accStatus = null;
			}
		}
		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);

		List<StopDetail> stopDetailList = new ArrayList<>(spanList.size());
		for(List<Position> span:spanList) {
			if(span==null||span.size()<=1) {
				continue;
			}
			StopDetail stopDetail = new StopDetail();
			String startTime = span.get(0).getPointDt();
			Position lastPos =  span.get(span.size()-1);
			String endTime = lastPos.getPointDt();
			Boolean endAcc = ACCUtil.getAccStatus(lastPos.getStatus());
//			Long stopTimeLong = (DateTimeUtil.StringToDateTime(endTime).getTime()-DateTimeUtil.StringToDateTime(startTime).getTime())/1000;
			int stopTimeLong = DateTimeUtil.getTime(sdf, startTime, endTime);
			if(stopTimeLong<stopInterval) {
				continue;
			}
			if(accFlag==null||endAcc.equals(accFlag)) {
				stopDetail.setCarId(carId);
				stopDetail.setStartTime(startTime);
				stopDetail.setEndTime(endTime);
				stopDetail.setLon(lastPos.getLon());
				stopDetail.setLat(lastPos.getLat());
				stopDetail.setStopTime(stopTimeLong);
				stopDetailList.add(stopDetail);
			}
		}*/
		List<Position> stopPositions = HistoryFilterUtil.filterTrackPosition(positions, (long) stopInterval, false);
		if(CollectionUtils.isEmpty(stopPositions)){
			return 0;
		}

		List<StopDetail> stopDetailList = new ArrayList<>();
		Position prePos = null;
		for (int i=0; i<stopPositions.size(); i++) {
			Position stopPosition =  stopPositions.get(i);
			// 跳过第一个点
			if(prePos == null){
				prePos = stopPosition;
				continue;
			}
			if(stopPosition.getIsStop()){
				Position lastPos  = (i+1) == stopPositions.size() ? stopPosition : stopPositions.get(i+1);
				String endTime = lastPos.getPointDt();
				Boolean endAcc = ACCUtil.getAccStatus(lastPos.getStatus());
				if(endAcc.equals(accFlag)) {
					StopDetail stopDetail = new StopDetail();
					stopDetail.setCarId(carId);
					stopDetail.setStartTime(prePos.getPointDt());
					stopDetail.setEndTime(endTime);
					stopDetail.setLon(stopPosition.getLon());
					stopDetail.setLat(stopPosition.getLat());
					stopDetail.setStopTime(stopPosition.getRealStopTime());
					stopDetailList.add(stopDetail);
				}
			}
			prePos = stopPosition;

		}
		if(CollectionUtils.isEmpty(stopDetailList)){
			return 0;
		}
		
		if (pageNO==-1) {
			for(StopDetail stopDetail: stopDetailList) {
				stopDetails.add(stopDetail);
			}
			return stopDetailList.size();
		}else {
			int maxIndex = stopDetailList.size()-1;
			int startIndex=rowCount*(pageNO-1);
			int endIndex=rowCount*pageNO;
			//边界处理
			if(startIndex>maxIndex) {
				stopDetails = new ArrayList<>(0);
				return stopDetailList.size();
			}
			if(endIndex>maxIndex+1) {
				endIndex = maxIndex+1;
			}
			stopDetails.addAll(stopDetailList.subList(startIndex, endIndex));
			return stopDetailList.size();
		}
		
	}

	public static Integer getStopDetailByPage(List<Position> positions, Long carId, Integer stopInterval,
											  Integer pageNO, Integer rowCount, List<StopDetail> stopDetails){
		List<Position> stopPositions = HistoryFilterUtil.filterTrackPosition(positions, (long) stopInterval, false);
		if(CollectionUtils.isEmpty(stopPositions)){
			return 0;
		}

		List<StopDetail> stopDetailList = new ArrayList<>();
		Position prePos = null;
		for (int i=0; i<stopPositions.size(); i++) {
			Position stopPosition =  stopPositions.get(i);
			// 跳过第一个点
			if(prePos == null){
				prePos = stopPosition;
				continue;
			}
			if(stopPosition.getIsStop()){
				String endTime = (i+1) == stopPositions.size() ? stopPosition.getPointDt() : stopPositions.get(i+1).getPointDt();
				StopDetail stopDetail = new StopDetail();
				stopDetail.setCarId(carId);
				stopDetail.setStartTime(prePos.getPointDt());
				stopDetail.setEndTime(endTime);
				stopDetail.setLon(stopPosition.getLon());
				stopDetail.setLat(stopPosition.getLat());
				stopDetail.setStopTime(stopPosition.getRealStopTime());
				stopDetailList.add(stopDetail);
			}
			prePos = stopPosition;

		}
		if(CollectionUtils.isEmpty(stopDetailList)){
			return 0;
		}


		if (pageNO==-1) {
			for(StopDetail stopDetail: stopDetailList) {
				stopDetails.add(stopDetail);
			}
			return stopDetailList.size();
		}else {
			int maxIndex = stopDetailList.size()-1;
			int startIndex=rowCount*(pageNO-1);
			int endIndex=rowCount*pageNO;
			//边界处理
			if(startIndex>maxIndex) {
				stopDetails = new ArrayList<>(0);
				return stopDetailList.size();
			}
			if(endIndex>maxIndex+1) {
				endIndex = maxIndex+1;
			}
			stopDetails.addAll(stopDetailList.subList(startIndex, endIndex));
			return stopDetailList.size();
		}
	}

	/**2小时*/
	private static final  long DING_MAX_SECOND = 2 *  60 * 60 * 1000;

	/**
	 * 怠速统计 acc 为 on 且speed < 5  过滤盲区版本
	 * @param pageNO  -1 则返回所有
	 * @author saiuna
	 * @Date: 2021/4/22  13:59
	 */
	public static Integer getIdlingDetailByPageFilter(List<Position> positions, Long carId, Integer stopInterval,
												Integer pageNO, Integer rowCount, List<StopDetail> stopDetails){
		if(positions==null||positions.size()==0) {
			return 0;
		}
		Set<Integer> accRandomIndex = ACCUtil.getAccRandomIndex(positions.size());
		Boolean haveAcc = Boolean.TRUE;
		//判断是否有Acc
		for (int i = 0; i < accRandomIndex.size(); i++) {
			Boolean acc = ACCUtil.isHaveAcc(positions.get(i).getExData());
			if (acc) {
				haveAcc = acc;
				break;
			}
			if (i == accRandomIndex.size() - 1) {
				haveAcc = Boolean.FALSE;
			}
		}
		//无ACC
		if (!haveAcc) {
			return 0;
		}
		List<List<Position>> spanList = new ArrayList<>();
		List<Position> stopAndAccSpan = new ArrayList<>();
		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);

		//两点时间间隔（默认）超过5小时则终止
		Position prePos = positions.get(0);
		try {
			long preTime = sdf.parse(prePos.getPointDt()).getTime();
			long curTime;

			for (int i = 1; i < positions.size(); i++) {
				Position position = positions.get(i);
				//判断是否acc开
				Boolean accOn = ACCUtil.getSimpleAcc(position.getExData());
				curTime = sdf.parse(position.getPointDt()).getTime();
				if (accOn && position.getSpeed() < 5) {
					//怠速超过五小时
					if (curTime - preTime > DING_MAX_SECOND) {
						preTime = curTime;
						spanList.add(stopAndAccSpan);
						stopAndAccSpan = new ArrayList<>();
						stopAndAccSpan.add(position);
						continue;
					}
					stopAndAccSpan.add(position);
				} else if (stopAndAccSpan.size() > 0) {
					spanList.add(stopAndAccSpan);
					stopAndAccSpan = new ArrayList<>();
				}
				preTime = curTime;

			}
		} catch (ParseException e) {
			e.printStackTrace();
		}


		List<StopDetail> stopDetailList = new ArrayList<>(spanList.size());
		for(List<Position> span:spanList) {
			if(span==null||span.size()<=1) {
				continue;
			}
			String startTime = span.get(0).getPointDt();
			Position lastPos =  span.get(span.size()-1);
			String endTime = lastPos.getPointDt();
			int stopTimeLong = DateTimeUtil.getTime(sdf, startTime, endTime);
			if(stopTimeLong<stopInterval) {
				continue;
			}
			stopDetailList.add(new StopDetail(carId, startTime, endTime, stopTimeLong, lastPos.getLon(), lastPos.getLat()));
		}

		if (pageNO==-1) {
			for(StopDetail stopDetail: stopDetailList) {
				stopDetails.add(stopDetail);
			}
			return stopDetailList.size();
		}

		int maxIndex = stopDetailList.size()-1;
		int startIndex=rowCount*(pageNO-1);
		int endIndex=rowCount*pageNO;
		//边界处理
		if(startIndex>maxIndex) {
			return stopDetailList.size();
		}
		if(endIndex>maxIndex+1) {
			endIndex = maxIndex+1;
		}
		stopDetails.addAll(stopDetailList.subList(startIndex, endIndex));
		return stopDetailList.size();
	}


	/**
	 * 怠速统计 acc 为 on 且speed < 5 不过滤盲区版本
	 * @param pageNO  -1 则返回所有
	 * @author saiuna
	 * @Date: 2021/4/22  13:59
	 */
	public static Integer getIdlingDetailByPage(List<Position> positions, Long carId, Integer stopInterval,
												Integer pageNO, Integer rowCount, List<StopDetail> stopDetails){
		if(positions==null||positions.size()==0) {
			return 0;
		}
		Set<Integer> accRandomIndex = ACCUtil.getAccRandomIndex(positions.size());
		Boolean haveAcc = Boolean.TRUE;
		//判断是否有Acc
		for (int i = 0; i < accRandomIndex.size(); i++) {
			Boolean acc = ACCUtil.isHaveAcc(positions.get(i).getExData());
			if (acc) {
				haveAcc = acc;
				break;
			}
			if (i == accRandomIndex.size() - 1) {
				haveAcc = Boolean.FALSE;
			}
		}
		//无ACC
		if (!haveAcc) {
			return 0;
		}
		List<List<Position>> spanList = new ArrayList<>();
		List<Position> stopAndAccSpan = new ArrayList<>();
		for (Position position : positions) {
			Boolean accOn = ACCUtil.getSimpleAcc(position.getExData());//判断是否acc开
			if (accOn && position.getSpeed() < 5) {
				stopAndAccSpan.add(position);
			} else if (stopAndAccSpan.size() > 0) {
				spanList.add(stopAndAccSpan);
				stopAndAccSpan = new ArrayList<>();
			}
		}

		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
		List<StopDetail> stopDetailList = new ArrayList<>(spanList.size());
		for(List<Position> span:spanList) {
			if(span==null||span.size()<=1) {
				continue;
			}
			String startTime = span.get(0).getPointDt();
			Position lastPos =  span.get(span.size()-1);
			String endTime = lastPos.getPointDt();
			int stopTimeLong = DateTimeUtil.getTime(sdf, startTime, endTime);
			if(stopTimeLong<stopInterval) {
				continue;
			}
			stopDetailList.add(new StopDetail(carId, startTime, endTime, stopTimeLong, lastPos.getLon(), lastPos.getLat()));
		}

		if (pageNO==-1) {
			for(StopDetail stopDetail: stopDetailList) {
				stopDetails.add(stopDetail);
			}
			return stopDetailList.size();
		}

		int maxIndex = stopDetailList.size()-1;
		int startIndex=rowCount*(pageNO-1);
		int endIndex=rowCount*pageNO;
		//边界处理
		if(startIndex>maxIndex) {
			return stopDetailList.size();
		}
		if(endIndex>maxIndex+1) {
			endIndex = maxIndex+1;
		}
		stopDetails.addAll(stopDetailList.subList(startIndex, endIndex));
		return stopDetailList.size();
	}

	/**
	 * 使用方法getDriveSpanPosition,getDriveSpanStatisticAll,getDriveSpanStatisticByPage
	 */
	@Deprecated
	public static List<DistanceSta> getDistanceSta(Long carId,List<Position> positions){
		List<DistanceSta> distanceStas=new ArrayList<DistanceSta>();
		
		int size=positions.size();
		if(size>2){
			DistanceSta distanceSta=null;
			for(int i=0;i<size;i++){
				Position position=positions.get(i);
				/**第一个速度大于0的点*/
				if(distanceSta==null&&position.getSpeed()>0){
					distanceSta=new DistanceSta();
					distanceSta.setCarId(carId);
					distanceSta.setMileage(0);
					distanceSta.setStartLon(position.getLon());
					distanceSta.setStartLat(position.getLat());
					distanceSta.setStartTime(position.getPointDt());
				}
				
				if(distanceSta!=null){
					distanceSta.setMileage(distanceSta.getMileage()+position.getSignalMile());
				}
				
				if(distanceSta!=null&&position.getSpeed()==0){
					distanceSta.setEndLon(position.getLon());
					distanceSta.setEndLat(position.getLat());
					distanceSta.setEndTime(position.getPointDt());
					
					distanceStas.add(distanceSta);
					distanceSta=null;
				}
				
				/**最后一个速度不为0的定位点*/
				if(i==(size-1)&&distanceSta!=null){
					distanceSta.setEndLon(position.getLon());
					distanceSta.setEndLat(position.getLat());
					distanceSta.setEndTime(position.getPointDt());
					
					distanceStas.add(distanceSta);
					distanceSta=null;
				}
			}
		}
		
		return distanceStas;
	}

	/**
	 * 按天统计里程数
	 * 可按时区转换
	 * 定位数据按时间升序排列
	 */
	public static List<MileageDaySta> mileageDaySta(List<Position> positions, Integer timeZoneSecond) {
		if(positions==null||positions.size()==0) {
			return new ArrayList<>(0);
		}
		Map<String,MileageDaySta> mileageDayMap = new LinkedHashMap<>();
		for(Position position:positions) {
			if(position.getSignalMile()<=0) {
				continue;
			}
			String localPointDay = DateTimeUtil.converUtC0ToLoaclTime(position.getPointDt(), timeZoneSecond).substring(0, 10);
			MileageDaySta mileageDaySta = mileageDayMap.get(localPointDay);
			//添加第一个值
			if (mileageDaySta == null) {
				mileageDaySta = new MileageDaySta();
				mileageDaySta.setDay(localPointDay);
				mileageDaySta.setMileage(position.getSignalMile());
				mileageDayMap.put(localPointDay, mileageDaySta);
			} else {
				mileageDaySta.setMileage(mileageDaySta.getMileage()+position.getSignalMile());
			}
		}

		List<MileageDaySta> mileageDayStaList = new ArrayList<>(mileageDayMap.size());
		for(Entry<String,MileageDaySta> entry:mileageDayMap.entrySet()) {
			mileageDayStaList.add(entry.getValue());
		}
		return mileageDayStaList;
	}

	/**
	 * 按天统计里程数和停留次数
	 * 可按时区转换
	 * 定位数据按时间升序排列
	 */
	public static List<MileageDaySta> mileageAndStopCountDaySta(List<Position> positions, Integer timeZoneSecond) {
		if(positions==null||positions.size()==0) {
			return new ArrayList<>(0);
		}
		Map<String,MileageDaySta> mileageDayMap = new LinkedHashMap<>();
		List<MileageDaySta> mileageDayStaList = new ArrayList<>();
		Map<String, Integer> stopCountMap = new HashMap<>();
		String curDay;
		MileageDaySta mileageDaySta;
		Position curPos;
		for(int i=0; i<positions.size(); i++) {
			curPos = positions.get(i);
			curDay = DateTimeUtil.converUtC0ToLoaclTime(curPos.getPointDt(), timeZoneSecond).substring(0, 10);
			mileageDaySta = mileageDayMap.get(curDay);
			if (mileageDaySta == null) {
				mileageDaySta = new MileageDaySta();
				mileageDaySta.setDay(curDay);
				mileageDaySta.setMileage(curPos.getSignalMile());
				mileageDayMap.put(curDay, mileageDaySta);
				mileageDayStaList.add(mileageDaySta);
			}else {
				mileageDaySta.setMileage(mileageDaySta.getMileage() + curPos.getSignalMile());
			}

			Integer stopCount = stopCountMap.get(curDay);
			if(stopCount == null){
				stopCount = 0;
				stopCountMap.put(curDay, stopCount);
			}else if(curPos.getIsStop()){
				stopCountMap.put(curDay, ++stopCount);
			}
		}

		//设置停留次数
		int stopCount;
		for(Entry<String,MileageDaySta> entry:mileageDayMap.entrySet()) {
			stopCount = stopCountMap.get(entry.getKey());
			entry.getValue().setStopCount(stopCount);
		}
		return mileageDayStaList;
	}


	/**
	 * 1. 使用当地时间按天进行统计,定位数据按照时间升序排列
	 * 2. 统计油耗
	 * @param positions
	 * @return
	 */
	public static List<MileageDaySta> getMileageDaySta(List<Position> positions, MileageDto mileageDto) {
		if (positions == null || positions.size() == 0) {
			return new ArrayList<>(0);
		}
		//时区
		Integer timeZoneSecond = mileageDto.getTimeZoneSecond();
		//1. 若设置了百公里油耗则不在计算油量
		List<MileageDaySta> mileageAndStopCountList = mileageAndStopCountDaySta(positions, timeZoneSecond);
		if (mileageDto.getFuelConsumption() != null && mileageDto.getFuelConsumption() > 0) {
			return mileageAndStopCountList;
		}

		//2. 根据油感统计油耗
		Map<String, MileageDaySta> mileageDayMap = new LinkedHashMap<>((int)(positions.size()/0.75) + 1);
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Position initPosition = positions.get(0);
		String firstDay = DateTimeUtil.converUtC0ToLoaclTime(format, initPosition.getPointDt(), timeZoneSecond).substring(0, 10);
		String nextDay = "";

		/*
		 * 油耗计算： 两两取差值 例如： 1 和 2 取差值， 2 和 3 取差值 .....
		 * 存在因素： 期间加油了，则不能用加油后的油量与前一个之做差值运算。
		 * */
		OilDTO firstOilDTO = ExDataUtil.autoParseToBean(initPosition, OilDTO.class, false);
		OilDTO nextOilDTO;

		// 日油耗
		Map<String, Map<String, Double>> consume = new HashMap<>();
		boolean isSignalMileZero = false;

		for (int i = 0; i < positions.size(); i++) {
			Position position = positions.get(i);
			if (position.getSignalMile() <= 0) {
				isSignalMileZero = true;
				continue;
			}
			// 跳过里程为 0 直到 不为0时，需重新计算第一天的值
			if (isSignalMileZero) {
				firstDay = DateTimeUtil.converUtC0ToLoaclTime(format, position.getPointDt(), timeZoneSecond).substring(0, 10);
				firstOilDTO = ExDataUtil.autoParseToBean(position, OilDTO.class, false);
				isSignalMileZero = false;
			}

			Double firstTempOil = firstOilDTO.getOil() + firstOilDTO.getOil1();

			MileageDaySta mileageDaySta = mileageDayMap.get(firstDay);
			//添加第一个值 初始里程归0
			if (mileageDaySta == null) {
				mileageDaySta = new MileageDaySta();
				mileageDaySta.setDay(firstDay);
				//初始油耗
				mileageDaySta.setFuelConsumptionSum(0D);
				//存放当天的第一个油量值
				Map<String, Double> initOilMap = new HashMap<>();
				initOilMap.put("first", firstTempOil);
				consume.put(firstDay, initOilMap);
				mileageDayMap.put(firstDay, mileageDaySta);
			}

			if (i + 1 < positions.size()) {
				Position tempPosition = positions.get(i + 1);
				nextDay = DateTimeUtil.converUtC0ToLoaclTime(format, tempPosition.getPointDt(), timeZoneSecond).substring(0, 10);
				nextOilDTO = ExDataUtil.autoParseToBean(tempPosition, OilDTO.class, false);

				if (firstDay.equals(nextDay)) {
//					Double firstTempOil = firstOilDTO.getOil() + firstOilDTO.getOil1();
					Double nextTempOil = nextOilDTO.getOil() + nextOilDTO.getOil1();

					// 大于0 则未加油， 也可能硬件统计有误差...
					Double diff = firstTempOil - nextTempOil;

					// 波动大于10为默认加油 且速度为0 时，视为加油 (没有空中加油的情况) ---
					Map<String, Double> t = consume.get(firstDay);
					if (diff <= OILING && tempPosition.getSpeed() == 0) {
						//加油
						t.put("first", t.get("first") + diff);
					} else if (diff < CONSUME) {
						//60s 内油耗过高 判定异常  有可能在叹空调~RV~~ god know  备注： 5%的误差
						//记录车子 最后一次油量值
						t.put("last", nextTempOil);
					}
				}
				firstOilDTO = nextOilDTO;
				firstDay = nextDay;
			}
		}

		// 里程统计、停留点统计
		Map<String, MileageDaySta> map = mileageAndStopCountList.stream().collect(Collectors.toMap(MileageDaySta::getDay, v->v));

		for (String day : map.keySet()) {
			// 补充里程为0的数据
			if (mileageDayMap.get(day) == null) {
				mileageDayMap.put(day, map.get(day));
			} else {
				mileageDayMap.get(day).setMileage(map.get(day).getMileage());
				mileageDayMap.get(day).setStopCount(map.get(day).getStopCount());
			}
		}

		List<MileageDaySta> mileageDayStaList = new ArrayList<>(mileageDayMap.size());
		for (Entry<String, MileageDaySta> entry : mileageDayMap.entrySet()) {
			MileageDaySta mileageDaySta = entry.getValue();
			if (consume.containsKey(mileageDaySta.getDay())) {
				Map<String, Double> vo = consume.get(mileageDaySta.getDay());
				if (vo != null) {
					Double first = vo.get("first") == null ? 0D : vo.get("first");
					Double last = vo.get("last") == null ? 0D : vo.get("last");
					Double sum = (first - last) > 0 ? (first - last) : -1;
					mileageDaySta.setFuelConsumptionSum(sum);
				}
			}
			mileageDayStaList.add(mileageDaySta);
		}
		return mileageDayStaList;
	}

	/**
	 * 行程是否结束
	 * */
	private static boolean isTripeOver(Position curPos, long curTime, long preTime, long lastRunTime,
									   List<Position> driveSpan, long intervalTime){
		// 时间超过行程间隔
		if(curTime - preTime > DRIVE_SPAN_MILLIS_SECOND){
			return true;
		}

		// 运动
		if(!Objects.equals(curPos.getSpeed(), 0)){
			return false;
		}

		// 该区间一直是静止点位
		if(CollectionUtils.isEmpty(driveSpan)){
			return true;
		}

		// 有运动点位，运动变静止超过阈值，判定行程结束
		return curTime - lastRunTime > intervalTime;
	}

	private static boolean isTripeOverDistance(PositionDistance curPos, long curTime, long preTime, long lastRunTime,
									   List<PositionDistance> driveSpan, long intervalTime){
		// 时间超过行程间隔
		if(curTime - preTime > DRIVE_SPAN_MILLIS_SECOND){
			return true;
		}

		// 运动
		if(!Objects.equals(curPos.getSpeed(), 0)){
			return false;
		}

		// 该区间一直是静止点位
		if(CollectionUtils.isEmpty(driveSpan)){
			return true;
		}

		// 有运动点位，运动变静止超过阈值，判定行程结束
		return curTime - lastRunTime > intervalTime;
	}
}
