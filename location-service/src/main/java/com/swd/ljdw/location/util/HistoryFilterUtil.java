package com.swd.ljdw.location.util;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.base.core.util.ApplicationContextUtils;
import com.swd.ljdw.commons.constant.CarConstant;
import com.swd.ljdw.commons.constant.PointTypeConstant;
import com.swd.ljdw.commons.constant.PointTypeGroupConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.location.config.BaiDuSwitchConfig;
import com.swd.ljdw.location.entity.dto.position.PositionStatistic;
import com.swd.ljdw.location.entity.po.BaiDuPosition;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.service.BaiDuPositionService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.fleet.impl.BaiduApiWebUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.swd.ljdw.location.service.fleet.impl.HistoryFilterWebUtil.BAIDU_MILEAGE_CYCLE;
import static com.swd.ljdw.location.service.fleet.impl.HistoryFilterWebUtil.BAIDU_MILEAGE_TIME;

/**
 * 历史轨迹过滤工具类
 * @author Leon
 * 2018年12月19日 下午5:20:24
 */
@Slf4j
public class HistoryFilterUtil {

	
	/**
	 * 新方法filterPosition
	 */
	@Deprecated
	public static List<Position> filterHistory(List<Position> historys){
		List<Position> positions=new ArrayList<Position>();
		/**定位点小于2个返回*/
		if(historys.size()<2){
			return historys;
		}
		
		Position sp=historys.get(0);
		positions.add(sp);
		int size=historys.size();
		for(int i=1;i<size;i++){
			Position p=historys.get(i);
			
			/**两个点之间的距离*/
			Double distince=MapUtils.GetDistance(p.getLon(), p.getLat(), sp.getLon(), sp.getLat());
			Integer time=DateTimeUtil.getTime(p.getPointDt(), sp.getPointDt());
			
			Boolean mark=false;
			/**判断速度是否大于0*/
			if(p.getSpeed()>0){
				/**判断30s内移动的距离是否大于1245米,时速150km\h*/
				if(distince>1245&&time<=30){
					mark=true;
				}else{
					/**速度大于1小于等于5，且前后两个点的速度为0的去掉*/
					if(1<=p.getSpeed()&&p.getSpeed()<=5){
						if(i<(size-1)&&historys.get(i-1).getSpeed()==0&&historys.get(i+1).getSpeed()==0){
							mark=true;
						}
					}
				}
			}else{
				/**判断静止移动的距离是否大于10米*/
				if(distince>10){
					mark=true;
				}
			}
			
			if(!mark){
				positions.add(p);
			}
			
			sp=p;
		}
		
		return positions;
	}

	/**
	 * 根据点位类型过滤点位
	 */
	public static List<Position> filterPositionByPointType(List<Position> positions, Integer pointType){
		pointType = pointType == null ? 0 : pointType;
		List<Position> result = new ArrayList<>();
		List<Integer> validPointTypes = new ArrayList<>();
		validPointTypes.add(PointTypeConstant.POINT_TYPE_GPS);
		validPointTypes.add(PointTypeConstant.POINT_TYPE_EBIDOU);
		if (pointType.equals(PointTypeGroupConstant.POINT_TYPE_GROUP_GPS_AND_CELL)) {
			// GPS+LBS定位组合
			validPointTypes.add(PointTypeConstant.POINT_TYPE_CELL);
		} else if (pointType.equals(PointTypeGroupConstant.POINT_TYPE_GROUP_GPS_AND_CELL_AND_WIFI)) {
			// GPS+LBS+WIFI定位组合
			validPointTypes.add(PointTypeConstant.POINT_TYPE_CELL);
			validPointTypes.add(PointTypeConstant.POINT_TYPE_WIFI);
		} else if (pointType.equals(PointTypeGroupConstant.POINT_TYPE_GROUP_GPS_AND_WIFI)) {
			// GPS+WIFI定位组合
			validPointTypes.add(PointTypeConstant.POINT_TYPE_WIFI);
		}
		for (Position position : positions) {
			if (validPointTypes.contains(position.getPointType())) {
				result.add(position);
			}
		}
		return result;
	}

	/**
	 * 根据点位类型（多选）过滤点位
	 */
	public static List<Position> filterPositionByPointTypes(List<Position> positions, List<Integer> pointTypes) {
		List<Position> result = new ArrayList<>();
		List<Integer> validPointTypes = new ArrayList<>();
		validPointTypes.add(PointTypeConstant.POINT_TYPE_EBIDOU);
		validPointTypes.addAll(pointTypes);

		for (Position position : positions) {
			if (validPointTypes.contains(position.getPointType())) {
				result.add(position);
			}
		}
		return result;
	}

	/**
	 * 里程（回放和统计）过滤规则：
	 * @param filter 不传默认为true
	 *            	 	true: 过滤漂移点位
	 * 	  	         	false: 以timeInterval过滤点位
	 * @param machineType 设备
	 *            	三年待机设备不过滤（忽略filter）
	 *            	闹钟模式下的设备不过滤（忽略filter）
	 * @param positions 点位
	 * @param stopInterval 静止时长，默认3mins
	 * @param containStopPoint 是否包含静止点，里程回放不包含，油量统计需包含
	 * */
	public static List<Position> filterPosition(Boolean filter, Integer machineType, List<Position> positions, Long stopInterval, boolean containStopPoint) {
		stopInterval = stopInterval == null ? 180L : stopInterval;
		// 不传默认过滤
		filter = filter == null || filter;
		// 是否是三年待机设备,三年待机设备默认不过滤
		if (machineType != null && CarConstant.treeYearMachineTypeMap.containsKey(machineType)) {
			filter = null;
		}
		// stopInterval:-1 闹钟模式下的设备不过滤
		if (stopInterval == -1) {
			filter = null;
		}
		//是否过滤LBS点
		if (Objects.equals(true, filter)) {
			positions = filterPosition(positions);
		}else{
			positions = filterPositionSignalMile(positions);
		}
		List<Position> trackPositions = filter != null ? filterTrackPosition(positions, stopInterval, containStopPoint) : positions;
		//2023-03-27 第一个点的里程都设置为0，防止后续报错。2023-04 第一个点单次里程设置为0
		if(CollUtil.isNotEmpty(trackPositions)){
			trackPositions.get(0).setMileage(0);
			trackPositions.get(0).setSignalMile(0);
		}
		return trackPositions;
	}
	
	/**
	 * 通过平均速度过滤异常定位数据,同imei按时间升序排列数据
	 * @param positions
	 * @return
	 */
	public static List<Position> filterPosition(List<Position> positions){
		BaiDuPositionService baiDuPositionService = ApplicationContextUtils.getBean(BaiDuPositionService.class);
		RedisService redisService = ApplicationContextUtils.getBean(RedisService.class);
		BaiDuSwitchConfig baiDuSwitchConfig = ApplicationContextUtils.getBean(BaiDuSwitchConfig.class);
		if(positions==null||positions.size()==0) {
			return new ArrayList<>(0);
		}
		List<Position> normalPositions = new ArrayList<>(positions.size());
		boolean abnormalFlag = false;
		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
		//正常上传时间
		Integer caculateTime = BaiduApiWebUtils.caculateTime(positions);
		boolean sign = true;
		// 配置迁移 mileageSwitch
		Boolean mileageSwitch = baiDuSwitchConfig.getMileageSwitch();
		for(Position position:positions) {
			//正常list无数据，定位点加入正常list,continue
			if(normalPositions.size() == 0) {
				//初始点异常情况：1、漂移后恢复的点;2、之前的数据都是异常，全部被删除掉了
//				position.setSignalMile(0);
//				position.setStopTime(0);
				normalPositions.add(position);
				continue;
			}
			Position prePosition = normalPositions.get(normalPositions.size()-1);
			if(position.getSignalMile()<0) {
				position.setAttachFlag(true);//补传的数据
			}
			
			//如果前一次是异常数据，定位距离需要重新计算
			boolean posAttachFlag = position.getAttachFlag()==null?false:true;
			boolean prePosAttachFlag = prePosition.getAttachFlag()==null?false:true;
//			if(abnormalFlag||posAttachFlag||prePosAttachFlag) {
//				Double signalMile=MapUtils.GetDistance(prePosition.getLon(), prePosition.getLat(), position.getLon(), position.getLat());
//				Integer timeInterval=DateTimeUtil.getTime(sdf, prePosition.getPointDt(), position.getPointDt());
//				position.setStopTime(timeInterval);
//				position.setSignalMile(signalMile.intValue());
//				abnormalFlag=false;
//			}
			Long preTime = DateTimeUtil.StringToNumber(prePosition.getPointDt()) / 1000;
			Long currentTime = DateTimeUtil.StringToNumber(position.getPointDt()) / 1000;
			Long time = currentTime - preTime;
			Integer value = Integer.valueOf(time.toString());
			Integer mileage = null;
			boolean flag = false;
			StringBuilder stringBuilder = new StringBuilder();
			stringBuilder.append(position.getImei()).append("_").append(preTime).append("_").append(currentTime);
			Boolean aTrue = isTrue(prePosition.getLon(), prePosition.getLat(), position.getLon(), position.getLat());
			if (mileageSwitch && value > caculateTime * BAIDU_MILEAGE_CYCLE && value > BAIDU_MILEAGE_TIME && sign && aTrue){
				try{
					//先在库里查一遍
					BaiDuPosition baiDuPosition = baiDuPositionService.select(stringBuilder.toString());
					if (baiDuPosition != null && baiDuPosition.getMileage() != null){
						mileage = baiDuPosition.getMileage();
					}
//					else{
//						//超过这个时间就去百度计算道路距离  限制9万次
//						String baiDuMileageCount = redisService.get(RedisConstant.BAIDU_MILEAGE_COUNT);
//						//优化代码 如果超过限制的话  就不再去百度计算
//						if (baiDuMileageCount != null && Integer.valueOf(baiDuMileageCount) > BAIDU_MILEAGE_SIZE){
//							sign = false;
//						}
//						if (sign){
//							mileage = BaiduApiWebUtils.caculateMileage(prePosition, position);
//							flag = true;
//						}
//					}
				}catch (Exception e){
					log.info("里程百度计算出现问题");
					e.printStackTrace();
				}
			}
			if (mileage != null){
				//将此里程入库
				if (flag){
					createMileage(position.getImei(),mileage,preTime,currentTime,baiDuPositionService);
					redisService.increOne(RedisConstant.BAIDU_MILEAGE_COUNT);
				}
				position.setSignalMile(mileage);
			}else {
				if(abnormalFlag||posAttachFlag||prePosAttachFlag) {
					Double signalMile=MapUtils.GetDistance(prePosition.getLon(), prePosition.getLat(), position.getLon(), position.getLat());
					Integer timeInterval=DateTimeUtil.getTime(sdf, prePosition.getPointDt(), position.getPointDt());
					position.setStopTime(timeInterval);
					position.setSignalMile(signalMile.intValue());
					abnormalFlag=false;
				}
			}

			//速度异常，删除list最后一个位置,deleteFlag=true,continue
			//平均时速超过200km/h，认为是异常数据。减少计算量，signalMile>1000再计算,单位m
			if(position.getSignalMile()>1000) {
				Integer timeInterval=DateTimeUtil.getTime(sdf, prePosition.getPointDt(), position.getPointDt());
				double speed = (position.getSignalMile()*1.0/(timeInterval*1000))*60*60;
				if(speed>150) {
					normalPositions.remove(normalPositions.size()-1);
					abnormalFlag=true;
					continue;
				}
			}
			
			//速度正常，加入正常list，abnormalFlag=false,continue
			//减少计算量，signalMile<=1000不计算平均速度
			normalPositions.add(position);
			abnormalFlag=false;
			
		}
		return normalPositions;
	}

	private static void createMileage(String imei,Integer mileage,Long preTime,Long currentTime, BaiDuPositionService baiDuPositionService){
		//将此里程入库
		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append(imei).append("_").append(preTime).append("_").append(currentTime);
		String utcNowTime = DateTimeUtil.getUTCNowTime();
		BaiDuPosition baiDuPosition = BaiDuPosition.builder()
				.imeiStartEndTime(stringBuilder.toString())
				.startTime(utcNowTime)
				.updateTime(utcNowTime)
				.mileage(mileage).build();
		try {
			baiDuPositionService.insert(baiDuPosition);
		}catch (Exception e){}
	}

	public static Boolean isTrue(Double lng1, Double lat1, Double lng2, Double lat2) {
		try {
			if (lng1.equals(lng2) && lat1.equals(lat2)){
				return false;
			}
		}catch (Exception e){
			return false;
		}
		return true;
	}

	/**
	 * 过滤异常定位数据 [不过滤点位，单纯计算signalMile和stopTime]
	 * @param positions
	 * @return
	 */
	public static List<Position> filterPositionSignalMile(List<Position> positions){
		if(positions==null||positions.size()==0) {
			return new ArrayList<>(0);
		}

		List<Position> normalPositions = new ArrayList<>(positions.size());
		boolean abnormalFlag = false;
		SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
		for(Position position:positions) {
			//正常list无数据，定位点加入正常list,continue
			if(normalPositions.size() == 0) {
				//初始点异常情况：1、漂移后恢复的点;2、之前的数据都是异常，全部被删除掉了
//				position.setSignalMile(0);
//				position.setStopTime(0);
				normalPositions.add(position);
				continue;
			}
			Position prePosition = normalPositions.get(normalPositions.size()-1);
			if(position.getSignalMile()<0) {
				position.setAttachFlag(true);//补传的数据
			}

			//如果前一次是异常数据，定位距离需要重新计算
			boolean posAttachFlag = position.getAttachFlag()==null?false:true;
			boolean prePosAttachFlag = prePosition.getAttachFlag()==null?false:true;
			if(abnormalFlag||posAttachFlag||prePosAttachFlag) {
				Double signalMile=MapUtils.GetDistance(prePosition.getLon(), prePosition.getLat(), position.getLon(), position.getLat());
				Integer timeInterval=DateTimeUtil.getTime(sdf, prePosition.getPointDt(), position.getPointDt());
				position.setStopTime(timeInterval);
				position.setSignalMile(signalMile.intValue());
			}

			//速度正常，加入正常list，abnormalFlag=false,continue
			//减少计算量，signalMile<=1000不计算平均速度
			normalPositions.add(position);
			abnormalFlag=false;

		}
		return normalPositions;
	}

	/**
	 *
	 * @param positions
	 * @param stopInterval 停留时间，如果=0，保留所有点位
	 * @param posStatistic
	 * @param containStopPoint 包含静止点
	 * 该方法默认保留所有运动点；对于静止点（speed=0），只有满足 停留时间 ≥ stopInterval 且下一点不是静止点”时才保留，否则会被丢弃
	 * @return
	 */
	private static List<Position> handleTrackPosition(List<Position> positions, Long stopInterval, PositionStatistic posStatistic, boolean containStopPoint){
		int size = positions.size();

		List<Position> trackPositions = new ArrayList<>(size);
		if(CollUtil.isEmpty(positions)){
			return trackPositions;
		}
		//停留点网页端未传值，里程累加网页端未使用;APP端有使用停留，里程统计
		Integer mileage = 0;
		Long totalMileage = posStatistic.getTotalMileage();
		Long totalDriveTime = posStatistic.getTotalDriveTime();

		// 注意：stopTime不是静止时长！！！
		Integer realStopTime;  // 真正的静止时长
		Position preRealPoint = positions.get(0); //静止的前一个运动点,默认第一个点，避免前面一段点位都为静止点位
		Integer  isStopCount=0;
		Integer  signalMile=0;
		for (int i = 0; i <size; i++) {

			Position position = positions.get(i);
			//list无数据，定位点加入list,continue
			if(trackPositions.size() == 0) {
//				position.setSignalMile(0);
//				position.setMileage(0);
//				position.setStopTime(0);
				trackPositions.add(position);
				continue;
			}
			Position prePosition = trackPositions.get(trackPositions.size()-1); //获取的是ArrayList的实际长度
			//网关处理逻辑，当前定位点速度为0，认为车辆为静止状态
			boolean isStop = checkIsStop(position);
			if(stopInterval != null && stopInterval==0){
				isStop=false;
			}
			if (isStop) {
				if(isStopCount==0){//判断第一个停留点累加
					signalMile=position.getSignalMile();
				}
				//统计计算，停车点的前一个不能也是停车点，
				// 也即一段静止区间取最后一个为停车点即可
				Position lastPosition = null;
				if((i+1) < size){
					lastPosition = positions.get((i+1));
				}
				// 停留时间计算规则：A（speed=10）、B（speed=0）、C(speed=0)、D(speed=10),停车点为AD
				String lastPointDt = lastPosition != null ? lastPosition.getPointDt() : position.getPointDt();
				realStopTime = DateTimeUtil.getTime(preRealPoint.getPointDt(), lastPointDt);
				boolean filterStopInterval = stopInterval != null
						&& realStopTime >= stopInterval
						&& (lastPosition == null || !checkIsStop(lastPosition));
				if (filterStopInterval) {
					mileage = mileage + signalMile;
					position.setMileage(mileage);
					position.setIsStop(true);
					position.setRealStopTime(realStopTime);
					position.setSignalMile(signalMile);//取第一个停留点里程
					//APP端需要兼容
					position.setStopTime(realStopTime);
					trackPositions.add(position);
				}else if(containStopPoint){
					//油量统计无需过滤静止点
					position.setIsStop(true);
					trackPositions.add(position);
				}
				isStopCount++;
				continue;
			}else {
				isStopCount=0;
				preRealPoint = position;
			}
			/*if(staticPrePosFlg&&staticPosFlag&&staticSignalMileFlag&& (i != positions.size()-1)) {
					continue;
			}*/
			mileage = mileage + position.getSignalMile();
			position.setMileage(mileage);

			trackPositions.add(position);
			if(totalMileage!=null) {
				totalMileage = totalMileage + position.getSignalMile();
				posStatistic.setTotalMileage(totalMileage);
			}
			if(totalDriveTime!=null&&prePosition.getSpeed()>0) {
				totalDriveTime = totalDriveTime + position.getStopTime();
				posStatistic.setTotalDriveTime(totalDriveTime);
			}
		}

		return trackPositions;
	}

	/**
	 * 计算总驾驶时长（秒）- 处理静止区间
	 */
	public static Long calculateTotalDriveTime(List<Position> positions) {
		if (CollUtil.isEmpty(positions)) {
			return 0L;
		}

		Long totalDriveTime = 0L;
		boolean isDriving = positions.get(0).getSpeed() > 0; // 初始状态

		for (int i = 1; i < positions.size(); i++) {
			Position current = positions.get(i);
			Position previous = positions.get(i-1);

			// 计算时间间隔（秒）
			long timeDiff = DateTimeUtil.getTime(previous.getPointDt(), current.getPointDt());

			// 当前点是否在行驶
			boolean currentDriving = current.getSpeed() > 0;

			// 如果当前点在行驶，累加时间
			if (currentDriving) {
				totalDriveTime += timeDiff;
			}

			isDriving = currentDriving;
		}

		return totalDriveTime;
	}
	
	public static List<Position> filterTrackPosition(List<Position> positions, PositionStatistic posStatistic, boolean containStopPoint){
		if(positions==null||positions.size()==0) {
			return new ArrayList<>(0);
		}
		return handleTrackPosition(positions, null, posStatistic, containStopPoint);
	}
	
	public static List<Position> filterTrackPosition(List<Position> positions, Long stopInterval, boolean containStopPoint){
		if(positions==null||positions.size()==0) {
			return new ArrayList<>(0);
		}
		return handleTrackPosition(positions, stopInterval, new PositionStatistic(), containStopPoint);
	}

	public static boolean checkIsStop(Position position){
		boolean staticPosFlag = position.getSpeed().intValue()==0;
		return staticPosFlag || position.getStopTime() == 0;
	}


	/***
	 * 时间间隔
	 * @param positions
	 * @param interval
	 * @return
	 */
	public static List<Position> timeIntervalFilterFast(List<Position> positions, Long interval) {
		if (CollUtil.isEmpty(positions) || interval == null || interval.equals(0L)) {
			return positions;
		}
		//查询数据开始结束时间
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		long startTimeQuery = 0;
		long endTimeQuery = 0;
		try {
			startTimeQuery = sdf.parse((positions.get(0).getPointDt())).getTime() / 1000;
			endTimeQuery = sdf.parse(positions.get(positions.size() - 1).getPointDt()).getTime() / 1000;

			long initialCapacity = (endTimeQuery - startTimeQuery) / interval + 2;
			List<Long> timeSpans = new ArrayList<>((int) initialCapacity);
			for (long i = startTimeQuery; i < endTimeQuery; i = i + interval) {
				timeSpans.add(i);
			}
			//按时间间隔进行数据的过滤
			List<Position> filterPositions = new ArrayList<>((int) initialCapacity);
			int i = 0;
			int dataIndex = 0;
			for (; i < timeSpans.size() - 1; i++) {
				long spanStart = timeSpans.get(i);
				long spanEnd = timeSpans.get(i + 1);
				for (int j = dataIndex; j < positions.size(); j++) {
					long dataTime = sdf.parse(positions.get(j).getPointDt()).getTime() / 1000;
					if (dataTime >= spanStart && dataTime < spanEnd) {
						filterPositions.add(positions.get(j));
						dataIndex++;
						break;
					}
					if (dataTime >= spanEnd) {
						// 无需校验接下来的数据时间
						dataIndex = j;
						break;
					}
				}
			}
			return filterPositions;
		} catch (ParseException e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}

	public static void main(String[] args) {
//		// develop 测试，internal 国内 ，abroad 国外，
//		String env ="develop";
//		String realTableAndDbByImei = PosShardingUtil.getRealTableAndDbByImei("354778341429952",env);
//		System.out.println(realTableAndDbByImei);

//
//		boolean as = !(1 == 1);
//		System.out.println(as);

//		long startTimeQuery = 0;
//		long endTimeQuery = 0;
//
//		String time = "2021-03-15 17:07:30";
//
//
//		//查询数据开始结束时间
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//
//		DateTimeFormatter tdf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//
//		long first = System.currentTimeMillis();
//		int size = 1000;
//		try {
//			for (int i = 0; i < size; i++) {
//				startTimeQuery = sdf.parse(time).getTime();
//			}
//		} catch (Exception e) {
//		}
//		System.out.println(System.currentTimeMillis() - first);
//		first = System.currentTimeMillis();
//
//		for (int i = 0; i < size; i++) {
//			startTimeQuery =  LocalDateTime.parse(time, tdf).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
//		}
//
//		System.out.println(System.currentTimeMillis() - first);
//		System.out.println(startTimeQuery);
//
//		Map<Integer, String> sa = new HashMap<>();
//
//		sa.put(2, "SAd");
//		String sd = null;
//		System.out.println(sa.get(sd));
//		Integer mi = 956;
//		System.out.println(1565/1000);
	}
}
