package com.swd.ljdw.location.elasticjob.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.location.third.UserDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.entity.dto.position.PoisitionArchiveDto;
import com.swd.ljdw.location.entity.po.PositionArchive;
import com.swd.ljdw.location.feign.dto.MqMsg;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.feign.service.DepartmentService;
import com.swd.ljdw.location.feign.service.EnterpriseService;
import com.swd.ljdw.location.feign.service.UserService;
import com.swd.ljdw.location.service.PositionArchiveService;
import com.swd.ljdw.location.service.PositionJobService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.mq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
@Slf4j
public class PositionJobHandler {
    @Autowired
    private RedisService redisService;
    @Autowired
    private UserService userService;
    @Autowired
    private CarService carService;

    @Autowired
    private DepartmentService departmentService;
    
    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private PositionJobService positionJobService;

    @Autowired
    private MQProducer mqProducer;

    @Autowired
    private PositionArchiveService positionArchiveService;


    /**
     * 指定时间对所有用户设备进行归档
     * @author: saiuna
     * @Date: 2021/1/11  14:01
     */
    public void calcPositionOverViewByCheckIsArchive(String time) {
        //简单的监控是否执行中
        String startTime = DateTimeUtil.getNowTime();
        redisService.add(RedisConstant.CALC_POSITON, "running," + startTime);
        int count = 0;
        for (int i = 1; i > 0; i++) {
            List<RemoteEnterprise> enterpriseList = new ArrayList<>(BatchLimitConstant.MAX_COUNT_200 + 1);
            enterpriseList.addAll(userService.getEntList(i, BatchLimitConstant.MAX_COUNT_200));
            if (CollectionUtils.isEmpty(enterpriseList)) {
                break;
            }
            count += enterpriseList.size();
            handleCalcPositionOverViewByCheckIsArchive(enterpriseList, time);
            redisService.add(RedisConstant.CALC_POSITON, CharSequenceUtil.format( "running{}{}nowTime={}", count,  startTime, DateTimeUtil.getNowTime()));
        }
        redisService.add(RedisConstant.CALC_POSITON, CharSequenceUtil.format("success{}{}{}", count, startTime, DateTimeUtil.getNowTime()));
    }


    /**
     * 获取用户下的所有激活设备
     * */
    private void handleCalcPositionOverViewByCheckIsArchive(List<RemoteEnterprise> enterpriseList, String time) {
        if (CollectionUtils.isEmpty(enterpriseList)) {
            return;
        }

        for (RemoteEnterprise enterprise : enterpriseList) {
            Long entId = enterprise.getEntId();
            Integer entDeviceCount = carService.getActiveCountByEntId(entId);
            if (entDeviceCount < BatchLimitConstant.MAX_COUNT_1000) {
                int pageIndex = 1;
                int pageSize = entDeviceCount;
                List<CarDto> car = carService.getActiveByEntId(entId,pageIndex,pageSize);
                queryCalcPositionByCheckIsArchive(car, time);
            } else {
                //分批处理
                int times = entDeviceCount/BatchLimitConstant.MAX_COUNT_1000 + 1;
                for (int i = 1; i <= times; i++) {
                    int pageIndex = i;
                    int pageSize = entDeviceCount;
                    List<CarDto> car = carService.getActiveByEntId(entId,pageIndex,pageSize);
                    queryCalcPositionByCheckIsArchive(car, time);
                }
            }
        }
    }



    /**
     * 封装设备发送到指定队列，有消费者开始归档里程
     */
    public void queryCalcPositionByCheckIsArchive(List<CarDto> carImeiDtos, String time) {
        if (carImeiDtos == null || carImeiDtos.size() == 0) {
            return;
        }

        String nowTime = DateTimeUtil.getUTCNowTime();
        String yesterday;
        if (CharSequenceUtil.isNotBlank(time)) {
            yesterday = time;
        } else {
            yesterday = DateTimeUtil.addDays(nowTime, -1);
        }

        yesterday = yesterday.substring(0, 10);
        String startTime = yesterday + " 00:00:00";
        Map<String, Object> params = new HashMap<>(8);
        params.put("startTime", startTime);
        params.put("endTime", yesterday + " 23:59:59");
        params.put("appendTime", yesterday + " ");

        int count = 0;
        List<List<CarDto>> partition = Lists.partition(carImeiDtos, BatchLimitConstant.MAX_COUNT_500);
        for (List<CarDto> carDtoList : partition) {

            // 批量检查设备在指定时间是否归档
            List<String> imeis = carDtoList.stream()
                    .map(CarDto::getImei).collect(Collectors.toList());
            List<String> archivedDevices = positionArchiveService.getByImeisAndTime(startTime, imeis);

            List<String> list = new ArrayList<>();
            List<PoisitionArchiveDto> archiveDtos = Lists.newArrayList();
            for (CarDto car : carDtoList) {
                String imei = car.getImei();
                if (CharSequenceUtil.isBlank(imei) || archivedDevices.contains(imei)) {
                    continue;
                }
                PoisitionArchiveDto archiveDto = new PoisitionArchiveDto(params,imei, car.getCarId(), yesterday);
                archiveDtos.add(archiveDto);
                list.add(imei);
            }

            if (CollectionUtils.isEmpty(archiveDtos)){
                continue;
            }

            MqMsg<List<PoisitionArchiveDto>> mqMsg = new MqMsg<>();
            mqMsg.setMsgId(MqMsgIdConstant.ID_HANDLE_CAR_ARCHIVE_DATA);
            mqMsg.setData(archiveDtos);
            log.info("需要归档设备:{}",JSON.toJSONString(list));

            mqProducer.send(RocketMQConstant.TOPIC_POSITION_ARCHIVE, JSON.toJSONString(mqMsg));
            //休眠5 s， 让子弹飞
            long sleep = 500;
            if (++count % 20 == 0) {
                log.info("单此归档数据MQ生产数量为{}, 已生产{} 条， 休眠{}毫秒", carImeiDtos.size(), count, sleep);
                try {
                    TimeUnit.MILLISECONDS.sleep(sleep);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    /**
     * 指定时间对所有用户设备进行归档
     * @author: saiuna
     * @Date: 2021/1/11  14:01
     */
    public void calcPositionOverViewByDay(String time) {
        //简单的监控是否执行中
        String startTime = DateTimeUtil.getNowTime();
        redisService.add(RedisConstant.CALC_POSITON, "running," + startTime);
        int count = 0;
        for (int i = 1; i > 0; i++) {
            List<RemoteEnterprise> enterpriseList = new ArrayList<>(BatchLimitConstant.MAX_COUNT_200 + 1);
            enterpriseList.addAll(userService.getEntList(i, BatchLimitConstant.MAX_COUNT_200));
            if (CollectionUtils.isEmpty(enterpriseList)) {
                break;
            }
            count += enterpriseList.size();
            handleCalcPositionOverView(enterpriseList, time);
            redisService.add(RedisConstant.CALC_POSITON, CharSequenceUtil.format( "running{}{}nowTime={}", count,  startTime, DateTimeUtil.getNowTime()));
        }

        redisService.add(RedisConstant.CALC_POSITON, CharSequenceUtil.format("success{}{}{}", count, startTime, DateTimeUtil.getNowTime()));
    }

    /**
     * 每天8.01执行一遍-运算两天前的轨迹数据
     * @author: saiuna
     * @Date: 2021/1/11  14:01
     */
    public void calcPositionOverViewByDay() {
        calcPositionOverViewByDay(null);
    }

    /**
     * 获取用户下的所有激活设备
     * */
    private void handleCalcPositionOverView(List<RemoteEnterprise> enterpriseList, String time) {
        if (CollectionUtils.isEmpty(enterpriseList)) {
            return;
        }

        for (RemoteEnterprise enterprise : enterpriseList) {
            Long entId = enterprise.getEntId();
            Integer entDeviceCount = carService.getActiveCountByEntId(entId);
            if (entDeviceCount < BatchLimitConstant.MAX_COUNT_1000) {
                int pageIndex = 1;
                int pageSize = entDeviceCount;
                List<CarDto> car = carService.getActiveByEntId(entId,pageIndex,pageSize);
                queryCalcPosition(car, time);
            } else {
                //分批处理
                int times = entDeviceCount/BatchLimitConstant.MAX_COUNT_1000 + 1;
                for (int i = 1; i <= times; i++) {
                    int pageIndex = i;
                    int pageSize = entDeviceCount;
                    List<CarDto> car = carService.getActiveByEntId(entId,pageIndex,pageSize);
                    queryCalcPosition(car, time);
                }
            }
        }
    }


    /**
     * 封装设备发送到指定队列，有消费者开始归档里程
     */
    public void queryCalcPosition(List<CarDto> carImeiDtos, String time) {
        if (carImeiDtos == null || carImeiDtos.size() == 0) {
            return;
        }

        String nowTime = DateTimeUtil.getUTCNowTime();
        String yesterday;
        if (CharSequenceUtil.isNotBlank(time)) {
            yesterday = time;
        } else {
            yesterday = DateTimeUtil.addDays(nowTime, -1);
        }

        yesterday = yesterday.substring(0, 10);
        Map<String, Object> params = new HashMap<>(8);
        params.put("startTime", yesterday + " 00:00:00");
        params.put("endTime", yesterday + " 23:59:59");
        params.put("appendTime", yesterday + " ");

        int count = 0;
        List<List<CarDto>> partition = Lists.partition(carImeiDtos, BatchLimitConstant.MAX_COUNT_500);
        for (List<CarDto> carDtoList : partition) {
            List<PoisitionArchiveDto> archiveDtos = Lists.newArrayList();
            for (CarDto car : carDtoList) {
                String imei = car.getImei();
                if (CharSequenceUtil.isBlank(imei)) {
                    continue;
                }
                PoisitionArchiveDto archiveDto = new PoisitionArchiveDto(params,imei, car.getCarId(), yesterday);
                archiveDtos.add(archiveDto);
            }
            MqMsg<List<PoisitionArchiveDto>> mqMsg = new MqMsg<>();
            mqMsg.setMsgId(MqMsgIdConstant.ID_HANDLE_CAR_ARCHIVE_DATA);
            mqMsg.setData(archiveDtos);
            //mQProducer.sendDataToPositionArchiveQueue(MqConstant.POSITION_ARCHIVE_OVERVIEW_ROUTING_KEY, JSONArray.toJSONString(mqMsg));
            mqProducer.send(RocketMQConstant.TOPIC_POSITION_ARCHIVE, JSON.toJSONString(mqMsg));
            //休眠5 s， 让子弹飞
            long sleep = 500;
            if (++count % 20 == 0) {
                log.info("单此归档数据MQ生产数量为{}, 已生产{} 条， 休眠{}毫秒", carImeiDtos.size(), count, sleep);
                try {
                    TimeUnit.MILLISECONDS.sleep(sleep);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

        }
//        for (CarDto car : carImeiDtos) {
//            String imei = car.getImei();
//            if (CharSequenceUtil.isBlank(imei)) {
//                continue;
//            }
//            PoisitionArchiveDto archiveDto = new PoisitionArchiveDto(params,imei, car.getCarId(), yesterday);
//            MqMsg<PoisitionArchiveDto> mqMsg = new MqMsg<>();
//            mqMsg.setMsgId(MqMsgIdConstant.ID_HANDLE_CAR_ARCHIVE_DATA);
//            mqMsg.setData(archiveDto);
//            //mQProducer.sendDataToPositionArchiveQueue(MqConstant.POSITION_ARCHIVE_OVERVIEW_ROUTING_KEY, JSONArray.toJSONString(mqMsg));
//            mqProducer.send(RocketMQConstant.TOPIC_POSITION_ARCHIVE, JSON.toJSONString(mqMsg));
//            //休眠5 s， 让子弹飞
//            long sleep = 500;
//            if (++count % 20 == 0) {
//                log.info("单此归档数据MQ生产数量为{}, 已生产{} 条， 休眠{}毫秒", carImeiDtos.size(), count, sleep);
//                try {
//                    TimeUnit.MILLISECONDS.sleep(sleep);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//            }
//        }
    }

    /**
     * 里程归档（修复数据使用）
     */
    public void fixCalcPositionArchiveByDay(String time) {
        // 简单的监控是否执行中
        String startTime = DateTimeUtil.getNowTime();
        redisService.add(RedisConstant.CALC_POSITON, "fix_running," + startTime);
        int count = 0;
        try {
            for (int i = 1; i > 0; i++) {
                List<UserDto> list = userService.getList(i, BatchLimitConstant.MAX_COUNT_200);
                if (list.size() == 0) {
                    break;
                }
                List<Long> userIds =list.stream().map(UserDto::getUserId).collect(Collectors.toList());
                count += userIds.size();
                fixCalcPositionOverView(userIds, time);
                redisService.add(RedisConstant.CALC_POSITON, CharSequenceUtil.format( "fix_running{}{}nowTime={}", count, startTime,DateTimeUtil.getNowTime()));
            }
        } catch (Exception e) {
            log.error("里程归档（修复数据使用）异常,count=" + count + ",time=" + DateTimeUtil.getNowTime() +  ",error：", e);
        }
        redisService.add(RedisConstant.CALC_POSITON, CharSequenceUtil.format("success{}{}{}", count, startTime, DateTimeUtil.getNowTime()));
    }

    /**
     * 获取用户下的所有激活设备
     */
    private void fixCalcPositionOverView(List<Long> userIds, String time) {
        if (CollectionUtils.isEmpty(userIds) || userIds.size() == 0) {
            return;
        }
        for (Long userId : userIds) {
            Integer userCount = carService.getActiveCountByUserId(userId);
            if (userCount < BatchLimitConstant.MAX_COUNT_200) {
                int pageIndex = 1;
                int pageSize = userCount;
                List<CarDto> car = carService.getActiveByUserId(userId,pageIndex,pageSize);
                fixCalcPositionArchive(car, time);
            } else {
                //分批处理
                int times = userCount/BatchLimitConstant.MAX_COUNT_200 + 1;
                for (int i = 1; i <= times; i++) {
                    int pageIndex = i;
                    int pageSize = userCount;
                    List<CarDto> car = carService.getActiveByUserId(userId,pageIndex,pageSize);
                    fixCalcPositionArchive(car, time);
                }
            }
        }
    }

    /** 修复里程归档数据使用 */
    private void fixCalcPositionArchive(List<CarDto> carImeiDtos, String time) {
        if (carImeiDtos == null || carImeiDtos.size() == 0) {
            return;
        }

        String day = time.substring(0, 10);
        Map<String, Object> params = new HashMap<>(8);
        params.put("startTime", day + " 00:00:00");
        params.put("endTime", day + " 23:59:59");
        params.put("appendTime", day + " ");

        int count = 0;
        for (CarDto car : carImeiDtos) {
            String imei = car.getImei();
            if (CharSequenceUtil.isBlank(imei)) {
                continue;
            }
            PoisitionArchiveDto archiveDto = new PoisitionArchiveDto(params,imei, car.getCarId(), day);
            MqMsg<PoisitionArchiveDto> mqMsg = new MqMsg<>();
            mqMsg.setMsgId(MqMsgIdConstant.ID_FIX_CAR_ARCHIVE_DATA);
            mqMsg.setData(archiveDto);
            //mQProducer.sendDataToPositionArchiveQueue(MqConstant.POSITION_ARCHIVE_OVERVIEW_ROUTING_KEY, JSONArray.toJSONString(mqMsg));
            mqProducer.send(RocketMQConstant.TOPIC_POSITION_ARCHIVE, JSON.toJSONString(mqMsg));
            //休眠5 s， 让子弹飞
            long sleep = 500;
            if (++count % 20 == 0) {
                log.info("单此归档数据MQ生产数量为{}, 已生产{} 条， 休眠{}毫秒", carImeiDtos.size(), count, sleep);
                try {
                    TimeUnit.MILLISECONDS.sleep(sleep);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    //================================================================================================================================================
    /**
     * 以下全为手动归档，与定时任务无关
     * */

    /**
     * 手动批量更新（单个设备）指定日期的归档数据
     */
    public void handleCalcPositionArchiveByImeiAndTime(String imei, String times) {
        CarDto car = carService.getByImei(imei);
        if (car == null) {
            log.info("车辆不存在，imei={}，处理日期{}和imei的归档数据失败", imei, times);
            return;
        }
        CarDto carImeiDto = new CarDto();
        carImeiDto.setImei(car.getImei());
        carImeiDto.setCarId(car.getCarId());
        List<CarDto> list = new ArrayList<>();
        list.add(carImeiDto);
        String[] timeList = times.split(",");
        for (String time : timeList) {
            queryCalcPosition(list, time);
        }
    }

    public void handleArchiveByTimeAndImei(String utcNowTime, String imei) {
        if (CharSequenceUtil.isBlank(utcNowTime)) {
            return;
        }
        if (CharSequenceUtil.isNotBlank(imei)) {
            CarDto byImei = carService.getByImei(imei);
            if (byImei == null) {
                log.info("车辆不存在 imei = {}，  处理日期 {}和imei的归档数据失败", imei, utcNowTime);
                return;
            }
            List<CarDto> carImeiDtos = new ArrayList<>();
            CarDto imeiDto = new CarDto();
            imeiDto.setCarId(byImei.getCarId());
            imeiDto.setImei(imei);
            carImeiDtos.add(imeiDto);
            this.queryCalcPosition(carImeiDtos, utcNowTime);
            return;
        }
        this.calcPositionOverViewByDay();
    }

    public void calcDrivingAnalysisArchive(String time) {
        String nowTime = DateTimeUtil.getUTCNowTime();
        String yesterday;
        if (CharSequenceUtil.isNotBlank(time)) {
            yesterday = time;
        } else {
            yesterday = DateTimeUtil.addDays(nowTime, -1);
        }
        yesterday = yesterday.substring(0, 10);
        String startTime = yesterday + " 00:00:00";
        String endTime = yesterday + " 23:59:59";
        redisService.add(RedisConstant.CALC_DRIVING_ANALYSIS_TOTAL, "running," + startTime);
        int count = 0;
        for (int i = 1; i > 0; i++) {
            //优化： 只获取userId 或直接从redis批量获取user~
            List<RemoteEnterprise> enterpriseListVos = new ArrayList<>(BatchLimitConstant.MAX_COUNT_200 + 1);
            List<RemoteEnterprise> enterpriseList = enterpriseService.getEntList(i, BatchLimitConstant.MAX_COUNT_200);
//            userVos.addAll(userService.getList(i, BatchLimitConstant.MAX_COUNT_200));
            enterpriseListVos.addAll(enterpriseList);
            if (enterpriseListVos.isEmpty()) {
                break;
            }
            count += enterpriseListVos.size();
            handleCalcDrivingAnalysis(enterpriseListVos, startTime,endTime);
            redisService.add(RedisConstant.CALC_DRIVING_ANALYSIS_TOTAL, CharSequenceUtil.format( "running{}{}nowTime={}", count, startTime,DateTimeUtil.getNowTime()));
            if (enterpriseListVos.size() <  BatchLimitConstant.MAX_COUNT_200){
                break;
            }
        }

        redisService.add(RedisConstant.CALC_DRIVING_ANALYSIS_TOTAL,CharSequenceUtil.format("success{}{}{}", count, startTime, DateTimeUtil.getNowTime()));
    }

    /**
     * 获取用户下的所有激活设备
     * */
    private void  handleCalcDrivingAnalysis(List<RemoteEnterprise> enterpriseDtos, String startTime, String endTime) {
        if (enterpriseDtos == null || enterpriseDtos.size() == 0) {
            return;
        }
        for (RemoteEnterprise enterpriseDto : enterpriseDtos) {
            Long entId = enterpriseDto.getEntId();
            Integer deptCount = carService.getActiveCountByEntId(entId);
            if (deptCount < BatchLimitConstant.MAX_COUNT_200) {
                int pageIndex = 1;
                int pageSize = deptCount;
                List<CarDto> car = carService.getActiveByEntId(entId,pageIndex,pageSize);
                if(CollUtil.isNotEmpty(car)){
                    for (CarDto item : car) {
                        positionJobService.drivingAnalysisArchiveHandler(item, startTime,endTime);
                    }
                }
            } else {
                //分批处理
                int times = deptCount/BatchLimitConstant.MAX_COUNT_200 + 1;
                for (int i = 1; i <= times; i++) {
                    int pageIndex = i;
                    int pageSize = deptCount;
                    List<CarDto> car = carService.getActiveByEntId(entId,pageIndex,pageSize);
                    if(CollUtil.isNotEmpty(car)){
                        for (CarDto item : car) {
                            positionJobService.drivingAnalysisArchiveHandler(item, startTime,endTime);
                        }
                    }
                }
            }
        }
    }

}
