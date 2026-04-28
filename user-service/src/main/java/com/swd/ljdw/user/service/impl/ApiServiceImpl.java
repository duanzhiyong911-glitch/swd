package com.swd.ljdw.user.service.impl;

//import com.swd.ljdw.user.entity.pojo.S711LApi.*;
//import com.swd.ljdw.user.entity.pojo.S722LApi.S722LCarDTO;
//import com.swd.ljdw.user.entity.pojo.S722LApi.S722LCarInfoVO;
//import com.swd.ljdw.user.entity.pojo.S722LApi.S722LPositionExDataView;
//import com.swd.ljdw.user.entity.pojo.gxTelecom.GXTelecomCarStatusDTO;
//import com.swd.ljdw.user.entity.pojo.gxTelecom.GXTelecomCarStatusVO;
//import com.swd.ljdw.user.entity.pojo.openApi.zison.ZiSonCarDTO;
//import com.swd.ljdw.user.entity.pojo.openApi.zison.ZiSonCarVO;
import com.swd.ljdw.user.service.*;
        import org.springframework.stereotype.Service;

/**
 * @Description 对外api
 * @Author ZCone
 * @Since 2022/9/19 17:05
 */
@Service
public class ApiServiceImpl implements ApiService {
    // todo 待定服务
//    @Autowired
//    private CarService carService;
//    @Autowired
//    private RedisService redisService;
//    @Autowired
//    private CalibrateService calibrateService;
//    @Autowired
//    private CarAlarmService carAlarmService;
//    @Autowired
//    private ThreadPoolExecutor carStatusThreadPool;
//    @Autowired
//    private PositionService positionService;
//    @Autowired
//    private PositionTotalArchiveService positionTotalArchiveService;
//    @Autowired
//    private ThreadPoolExecutor positionThreadPool;
//
//    /** 最大查询数量 */
//    private static final Integer MAX_QUERY_COUNT = 1000;
//    /** 分割数量 */
//    private static final Integer DIVIDE_COUNT = 50;
//
//    @Override
//    public List<S711LMileageVo> getCarMileages(S711LMileageDto dto) {
//        List<Long> carIds = dto.getCarIds();
//        List<String> imeis = dto.getImeis();
//
//        List<String> dbImeis = new ArrayList<>();
//        List<S711LMileageVo> list = new ArrayList<>();
//        /**哈希id*/
//        List<String> hashIds = new ArrayList<>();
//
//        if (!CollectionUtils.isEmpty(carIds)) {
//            // 限制单次查询1000条
//            if (carIds.size() > MAX_QUERY_COUNT) {
//                throw new BaseException(UserErrorType.QUERY_IS_LIMITED_1000);
//            }
//            dbImeis.addAll(carService.getImeisByCarIds(carIds));
//        }
//        if (!CollectionUtils.isEmpty(imeis)) {
//            // 限制单次查询1000条
//            if (imeis.size() > MAX_QUERY_COUNT) {
//                throw new BaseException(UserErrorType.QUERY_IS_LIMITED_1000);
//            }
//            dbImeis.addAll(carService.checkImeisByImeis(imeis));
//        }
//
//        for (String imei : dbImeis) {
//            hashIds.add(RedisUtil.getTerHashId(imei));
//        }
//
//        List<String> fieldList = new ArrayList<>();
//        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
//        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
//        fieldList.add(RedisConstant.REDIS_TER_CAR_VIN);
//
//        Map<String, Map<String, String>> result = new HashMap<>();
//        int batchSize = 100;
//        int totalSize = hashIds.size();
//        int batch = (int) Math.ceil(totalSize * 1D / batchSize);
//        for (int i = 0; i < batch; i++) {
//            int startIndex = i * batchSize;
//            int endIndex = (i + 1) * batchSize;
//            if (endIndex > (totalSize - 1)) {
//                endIndex = totalSize - 1;
//            }
//            result.putAll(redisService.getByHashIdsSlave(hashIds.subList(startIndex, endIndex + 1), fieldList));
//        }
//
//        if (result.size() == 0) {
//            return list;
//        }
//
//        for (String imei : dbImeis) {
//            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
//            if (dataMap == null) {
//                log.warn("redis无车辆信息数据imei=" + imei);
//                continue;
//            }
//            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
//            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
//            String carVin = dataMap.get(RedisConstant.REDIS_TER_CAR_VIN);
//
//            Position position = null;
//            boolean positiontStringBlank = StringUtil.isBlank(positionString) || positionString.equalsIgnoreCase("null");
//            boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || heartTimeString.equalsIgnoreCase("null");
//            // 未激活设备
//            if (positiontStringBlank && heartTimeStringBlank) {
//                continue;
//            }
//            // 有定位，无心跳，异常数据
//            if (!positiontStringBlank && heartTimeStringBlank) {
//                log.warn("redis有定位，无心跳，异常数据，imei=" + imei);
//                continue;
//            }
//            // 有定位,有心跳
//            if (!positiontStringBlank && !heartTimeStringBlank) {
//                position = JSONObject.parseObject(positionString, Position.class);
//            }
//            if (position == null) {
//                log.warn("redis查询定位数据异常，imei=" + imei);
//                continue;
//            }
//
//            S711LMileageVo vo = new S711LMileageVo();
//            vo.setImei(imei);
//            vo.setVin(carVin);
//
//            JSONObject jsonObject = new JSONObject();
//            PositionExDataView positionExDataView = ExDataUtil.autoParseToBean(jsonObject, position, PositionExDataView.class, false);
//            if (positionExDataView != null) {
//                // 仪表里程
//                String meterMileage = positionExDataView.getMeterMileage();
//                // 速度里程
//                String speedMileage = positionExDataView.getSpeedMileage();
//                vo.setMeterMileage(meterMileage == null ? "0" : meterMileage);
//                vo.setSpeedMileage(speedMileage == null ? "0" : speedMileage);
//            }
//
//            Car car = carService.getByImei(imei);
//            vo.setActiveTime(car.getActiveTime());
//            Integer alarmCount = carAlarmService.getPowerOffAndDismantleCount(car.getUserId(), car.getCarId());
//            vo.setAlarmCount(alarmCount);
//
//            list.add(vo);
//        }
//        return list;
//    }
//
//    @Override
//    public List<S711LMileageTestVo> getCarMileagesTest(S711LMileageDto dto) {
//        List<Long> carIds = dto.getCarIds();
//        List<String> imeis = dto.getImeis();
//
//        List<String> dbImeis = new ArrayList<>();
//        List<S711LMileageTestVo> list = new ArrayList<>();
//        /**哈希id*/
//        List<String> hashIds = new ArrayList<>();
//
//        if (!CollectionUtils.isEmpty(carIds)) {
//            // 限制单次查询1000条
//            if (carIds.size() > MAX_QUERY_COUNT) {
//                throw new BaseException(UserErrorType.QUERY_IS_LIMITED_1000);
//            }
//            dbImeis.addAll(carService.getImeisByCarIds(carIds));
//        }
//        if (!CollectionUtils.isEmpty(imeis)) {
//            // 限制单次查询1000条
//            if (imeis.size() > MAX_QUERY_COUNT) {
//                throw new BaseException(UserErrorType.QUERY_IS_LIMITED_1000);
//            }
//            dbImeis.addAll(carService.checkImeisByImeis(imeis));
//        }
//
//        for (String imei : dbImeis) {
//            hashIds.add(RedisUtil.getTerHashId(imei));
//        }
//
//        List<String> fieldList = new ArrayList<>();
//        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
//        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
//        fieldList.add(RedisConstant.REDIS_TER_CAR_VIN);
//
//        Map<String, Map<String, String>> result = new HashMap<>();
//        int batchSize = 100;
//        int totalSize = hashIds.size();
//        int batch = (int) Math.ceil(totalSize * 1D / batchSize);
//        for (int i = 0; i < batch; i++) {
//            int startIndex = i * batchSize;
//            int endIndex = (i + 1) * batchSize;
//            if (endIndex > (totalSize - 1)) {
//                endIndex = totalSize - 1;
//            }
//            result.putAll(redisService.getByHashIdsSlave(hashIds.subList(startIndex, endIndex + 1), fieldList));
//        }
//
//        if (result.size() == 0) {
//            return list;
//        }
//
//        for (String imei : dbImeis) {
//            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
//            if (dataMap == null) {
//                log.warn("redis无车辆信息数据imei=" + imei);
//                continue;
//            }
//            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
//            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
//            String carVin = dataMap.get(RedisConstant.REDIS_TER_CAR_VIN);
//
//            Position position = null;
//            boolean positiontStringBlank = StringUtil.isBlank(positionString) || positionString.equalsIgnoreCase("null");
//            boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || heartTimeString.equalsIgnoreCase("null");
//            // 未激活设备
//            if (positiontStringBlank && heartTimeStringBlank) {
//                continue;
//            }
//            // 有定位，无心跳，异常数据
//            if (!positiontStringBlank && heartTimeStringBlank) {
//                log.warn("redis有定位，无心跳，异常数据，imei=" + imei);
//                continue;
//            }
//            // 有定位,有心跳
//            if (!positiontStringBlank && !heartTimeStringBlank) {
//                position = JSONObject.parseObject(positionString, Position.class);
//            }
//            if (position == null) {
//                log.warn("redis查询定位数据异常，imei=" + imei);
//                continue;
//            }
//
//            S711LMileageTestVo vo = new S711LMileageTestVo();
//            vo.setImei(imei);
//            vo.setVin(carVin);
//            vo.setTotalMileage("0");
//            vo.setTotalMileageType(0);
//            vo.setAccumulatedMileage("0");
//            vo.setAccumulatedMileageType(0);
//
//            JSONObject jsonObject = new JSONObject();
//            PositionExDataView positionExDataView = ExDataUtil.autoParseToBean(jsonObject, position, PositionExDataView.class, false);
//            if (positionExDataView != null) {
//                // 设置总里程和总里程类型
//                if (StringUtil.isNotBlank(positionExDataView.getMeterMileage())) {
//                    vo.setTotalMileage(positionExDataView.getMeterMileage());
//                    vo.setTotalMileageType(1);
//                } else if (StringUtil.isNotBlank(positionExDataView.getSpeedMileage())) {
//                    vo.setTotalMileage(positionExDataView.getSpeedMileage());
//                    vo.setTotalMileageType(2);
//                } else if (StringUtil.isNotBlank(positionExDataView.getGpsMileage())) {
//                    vo.setTotalMileage(positionExDataView.getGpsMileage());
//                    vo.setTotalMileageType(3);
//                }
//                // 设置累计里程和累计里程类型
//                if (StringUtil.isNotBlank(positionExDataView.getMeterAccumulatedMileage())) {
//                    vo.setAccumulatedMileage(positionExDataView.getMeterAccumulatedMileage());
//                    vo.setAccumulatedMileageType(1);
//                } else if (StringUtil.isNotBlank(positionExDataView.getSpeedAccumulatedMileage())) {
//                    vo.setAccumulatedMileage(positionExDataView.getSpeedAccumulatedMileage());
//                    vo.setAccumulatedMileageType(2);
//                } else if (StringUtil.isNotBlank(positionExDataView.getGpsAccumulatedMileage())) {
//                    vo.setAccumulatedMileage(positionExDataView.getGpsAccumulatedMileage());
//                    vo.setAccumulatedMileageType(3);
//                }
//            }
//
//            list.add(vo);
//        }
//        return list;
//    }
//
//    @Override
//    public Map<String, Object> getCarAlarmRecord(S711LAlarmDto dto) {
//        Long carId = dto.getCarId();
//        String imei = dto.getImei();
//        Integer mapType = dto.getMapType() == null ? MapConstant.MAP_BAIDU : dto.getMapType();
//        Map<String, Object> result = new HashMap<>();
//        result.put("list", Collections.emptyList());
//        result.put("count", 0);
//
//        if (StringUtil.isNotBlank(imei)) {
//            carId = carService.getCarIdByImei(imei);
//        }
//        dto.setCarId(carId);
//        AlarmDetailReq req = BeanUtil.copyToEntity(dto, AlarmDetailReq.class);
//        // 只获取断电/拆机报警
//        req.setAlarmTypes("2,10,11,13");
//        Integer count = carAlarmService.countByCarIdPage(req);
//        if (count > 0) {
//            List<CarAlarm> carAlarms = carAlarmService.getByCarIdPage(req);
//            //经纬度校准
//            calibrateService.calCarAlarm(carAlarms, mapType);
//            List<S711LAlarmVo> list = BeanUtil.copyToList(carAlarms, S711LAlarmVo.class);
//            result.put("list", list);
//            result.put("count", count);
//        }
//        return result;
//    }
//
//    @Override
//    public List<S722LCarInfoVO> getCarInfoByS722L(S722LCarDTO dto) {
//
//        List<String> imeis = dto.getImeis();
//
//        List<String> dbImeis = new ArrayList<>();
//        List<S722LCarInfoVO> list = new ArrayList<>();
//        /**哈希id*/
//        List<String> hashIds = new ArrayList<>();
//
//        if (!CollectionUtils.isEmpty(imeis)) {
//            // 限制单次查询1000条
//            if (imeis.size() > MAX_QUERY_COUNT) {
//                throw new BaseException(UserErrorType.QUERY_IS_LIMITED_1000);
//            }
//            dbImeis.addAll(carService.checkImeisByImeis(imeis));
//        }
//
//        for (String imei : dbImeis) {
//            hashIds.add(RedisUtil.getTerHashId(imei));
//        }
//
//        List<String> fieldList = new ArrayList<>();
//        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
//        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
//        fieldList.add(RedisConstant.REDIS_TER_CAR_VIN);
//        fieldList.add(RedisConstant.REDIS_TER_ALARM);
//
//        Map<String, Map<String, String>> result = new HashMap<>();
//        int batchSize = 100;
//        int totalSize = hashIds.size();
//        int batch = (int) Math.ceil(totalSize * 1D / batchSize);
//        for (int i = 0; i < batch; i++) {
//            int startIndex = i * batchSize;
//            int endIndex = (i + 1) * batchSize;
//            if (endIndex > (totalSize - 1)) {
//                endIndex = totalSize - 1;
//            }
//            result.putAll(redisService.getByHashIdsSlave(hashIds.subList(startIndex, endIndex + 1), fieldList));
//        }
//
//        if (result.size() == 0) {
//            return list;
//        }
//
//        for (String imei : dbImeis) {
//            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
//            if (dataMap == null) {
//                log.warn("redis无车辆信息数据imei=" + imei);
//                continue;
//            }
//            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
//            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
//            String alarm = dataMap.get(RedisConstant.REDIS_TER_ALARM);
//            String carVin = dataMap.get(RedisConstant.REDIS_TER_CAR_VIN);
//
//            S722LCarInfoVO vo = new S722LCarInfoVO();
//
//
////            Position position = null;
//            boolean positionStringBlank = StringUtil.isBlank(positionString) || positionString.equalsIgnoreCase("null");
//            boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || heartTimeString.equalsIgnoreCase("null");
//            // 未激活设备
//            if (positionStringBlank && heartTimeStringBlank) {
//                continue;
//            }
//            // 有定位，无心跳，异常数据
//            if (!positionStringBlank && heartTimeStringBlank) {
//                log.warn("redis有定位，无心跳，异常数据，imei=" + imei);
//                continue;
//            }
//            // 有定位,有心跳
//            if (!positionStringBlank) {
//                vo = JSONObject.parseObject(positionString, S722LCarInfoVO.class);
//            }
//            if (vo == null) {
//                log.warn("redis查询定位数据异常，imei=" + imei);
//                continue;
//            }
//
//            /**校准*/
//            calibrateService.calPosition(vo, dto.getMapType() == null ? 0 : dto.getMapType());
//
//            vo.setVin(carVin);
//            vo.setPower("0");
//            vo.setAlarm(alarm == null ? "" : alarm);
//
//            JSONObject jsonObject = new JSONObject();
//            S722LPositionExDataView positionExDataView = ExDataUtil.autoParseToBean(jsonObject, vo, S722LPositionExDataView.class, false);
//            if (positionExDataView != null) {
//                // 设置总里程和总里程类型
//                if (StringUtil.isNotBlank(positionExDataView.getPower())) {
//                    vo.setPower(positionExDataView.getPower());
//                }
//                vo.setVoltage(positionExDataView.getVoltage() == null ? "" : positionExDataView.getVoltage());
//
//            }
//
//            list.add(vo);
//        }
//        return list;
//    }
//
//    /**
//     * 广西电信对外api-大批量获取车辆状态
//     */
//    @Override
//    public List<GXTelecomCarStatusVO> getCarStatusByGXTelecom(GXTelecomCarStatusDTO carStatusDTO) throws ExecutionException, InterruptedException {
//        List<String> imeis = carStatusDTO.getImeis();
//        Integer mapType = carStatusDTO.getMapType() == null ? MapConstant.MAP_BAIDU : carStatusDTO.getMapType();
//
//        List<GXTelecomCarStatusVO> carStatusVos = new ArrayList<>();
//        List<List<String>> lists = ListUtils.subList(imeis, MAX_QUERY_COUNT);
//        for (List<String> sub : lists) {
//            List<GXTelecomCarStatusVO> subResult = carStatusThreadPool.submit(() ->
//                    asyncGetRedisCarStatus(sub, mapType)
//            ).get();
//            carStatusVos.addAll(subResult);
//        }
//
//        return carStatusVos;
//    }
//
//    private List<GXTelecomCarStatusVO> asyncGetRedisCarStatus(List<String> imeis, Integer mapType) {
//        List<GXTelecomCarStatusVO> carStatusVos = new ArrayList<>();
//        List<String> hashIds = new ArrayList<>();
//        for (String imei : imeis) {
//            hashIds.add(RedisUtil.getTerHashId(imei));
//        }
//        List<String> fieldList = new ArrayList<>();
//        fieldList.add(RedisConstant.REDIS_TER_ID);
//        fieldList.add(RedisConstant.REDIS_TER_LAST_POS);
//        fieldList.add(RedisConstant.REDIS_TER_LAST_PKGDT);
//        fieldList.add(RedisConstant.REDIS_TER_TYPE);
//        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
//
//        Map<String, Map<String, String>> result = new HashMap<>(redisService.getByHashIdsSlave(hashIds, fieldList));
//        if (CollectionUtils.isEmpty(result)) {
//            return carStatusVos;
//        }
//
//        for (String imei : imeis) {
//            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
//            if (dataMap == null) {
//                continue;
//            }
//            String idString = dataMap.get(RedisConstant.REDIS_TER_ID);
//            String positionString = dataMap.get(RedisConstant.REDIS_TER_LAST_POS);
//            String heartTimeString = dataMap.get(RedisConstant.REDIS_TER_LAST_PKGDT);
//            String typeString = dataMap.get(RedisConstant.REDIS_TER_TYPE);
//            String onlineString = dataMap.get(RedisConstant.REDIS_TER_ONLINE);
//
//            Position position = null;
//            boolean positionStringBlank = StringUtil.isBlank(positionString) || "null".equalsIgnoreCase(positionString);
//            boolean heartTimeStringBlank = StringUtil.isBlank(heartTimeString) || "null".equalsIgnoreCase(heartTimeString);
//            //未激活设备
//            if (positionStringBlank && heartTimeStringBlank) {
//                continue;
//            }
//            //无定位数据，有心跳，构造定位数据
//            if (positionStringBlank) {
//                //没有定位数据，但有激活时间，构造默认定位数据
//                position = new Position();
//                position.setLon(0.0D);
//                position.setLat(0.0D);
//                position.setSpeed(0);
//                position.setDir(0);
//                position.setPointDt(heartTimeString);
//            }
//            //有定位，无心跳，异常数据
//            if (!positionStringBlank && heartTimeStringBlank) {
//                log.warn("redis有定位，无心跳，异常数据，imei=" + imei);
//                continue;
//            }
//            //有定位,有心跳
//            if (!positionStringBlank) {
//                position = JSONObject.parseObject(positionString, Position.class);
//            }
//            if (position == null) {
//                log.warn("redis查询定位数据异常，imei=" + imei);
//                continue;
//            }
//
//            /**校准*/
//            calibrateService.calPosition(position, mapType);
//
//            GXTelecomCarStatusVO carStatusVO = new GXTelecomCarStatusVO();
//            /**状态数据*/
//            carStatusVO.setCarId(Long.parseLong(idString));
//            carStatusVO.setImei(imei);
//            carStatusVO.setOnline(0);
//            carStatusVO.setPointTime(Long.parseLong(position.getPointDt()));
//            carStatusVO.setHeartTime(Long.parseLong(heartTimeString));
//            /**默认是有线*/
//            boolean wireless = false;
//            if (typeString != null) {
//                String[] field = typeString.split(",");
//                if (field.length == 2) {
//                    wireless = Integer.parseInt(field[1]) == 1;
//                }
//            }
//
//            /**无线设备就是30分钟，有线设备就是10分钟*/
//            if (wireless) {
//                carStatusVO.setOnline((Math.abs(System.currentTimeMillis() - carStatusVO.getHeartTime())) < 1800000 ? 1 : 0);
//            } else {
//                carStatusVO.setOnline((Math.abs(System.currentTimeMillis() - carStatusVO.getHeartTime())) < 600000 ? 1 : 0);
//            }
//            if (StringUtil.isNotBlank(onlineString)) {
//                carStatusVO.setOnline(Integer.valueOf(onlineString));
//            } else {
//                log.warn("redis车辆无在线状态，imei=" + imei + "心跳时间=" + DateTimeUtil.DateTimeToString(new Date(Long.parseLong(heartTimeString))));
//            }
//
//            carStatusVO.setLon(position.getLon());
//            carStatusVO.setLat(position.getLat());
//            carStatusVO.setLonc(position.getLonc());
//            carStatusVO.setLatc(position.getLatc());
//            carStatusVO.setSpeed(position.getSpeed());
//            carStatusVO.setDir(position.getDir());
//
//            carStatusVos.add(carStatusVO);
//        }
//        return carStatusVos;
//    }
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public List<ZiSonCarVO> getMileageStaByZiSon(ZiSonCarDTO ziSonCarDTO, User tokenUser) throws ExecutionException, InterruptedException {
//        List<ZiSonCarVO> ziSonCarVos = new ArrayList<>();
//        List<List<String>> lists = ListUtils.subList(ziSonCarDTO.getImeis(), DIVIDE_COUNT);
//        for (List<String> sub : lists) {
//            List<ZiSonCarVO> subVos = positionThreadPool.submit(() ->
//                    calcTotalMileages(sub, tokenUser)
//            ).get();
//            ziSonCarVos.addAll(subVos);
//        }
//        return ziSonCarVos;
//    }
//
//    private List<ZiSonCarVO> calcTotalMileages(List<String> imeis, User tokenUser) {
//        List<ZiSonCarVO> ziSonCarVos = new ArrayList<>();
//        List<Car> cars = carService.getByImeis(imeis);
//        if (CollectionUtils.isEmpty(cars)) {
//            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//        }
//        for (Car car : cars) {
//            Long carId = car.getCarId();
//            ZiSonCarVO ziSonCarVo = new ZiSonCarVO();
//            ziSonCarVo.setImei(car.getImei());
//            // 今日里程
//            int todayMileages = positionService.getTodayMileage(carId, tokenUser.getUserType(), tokenUser.getUserId(), tokenUser.getTimeZoneSecond());
//            ziSonCarVo.setTodayMileages(todayMileages);
//            // 总里程
//            PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
//            int totalMileages = positionTotalArchive == null ? todayMileages : (todayMileages + positionTotalArchive.getMileages());
//            ziSonCarVo.setTotalMileages(totalMileages);
//            ziSonCarVos.add(ziSonCarVo);
//        }
//        return ziSonCarVos;
//    }
}
