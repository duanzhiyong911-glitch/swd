package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.api.pojo.alarm.InOutFenceIntervalDto;
import com.swd.ljdw.api.pojo.alarm.RemoteCarFenceIdDto;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.constant.GeoConstant;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.feign.CarFenceAlarmService;
import com.swd.ljdw.general.feign.CarFenceService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.util.StringUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description 导出处理类-出入围栏统计
 * @author ch
 * @since 2023/7/8 14:17
 */
@Component
public class InOutFenceStaHandler implements ExportHandler {

    private final static Integer EXPORT_MAX = 1000;

    @Autowired
    private CarFenceService carFenceService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private CarFenceAlarmService carFenceAlarmService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.INOUT_FENCE_STA;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        // 处理筛选时间
        String starTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        // 获取表头
        String tableHeaders = excelHeaderBuilderService.getStatisticTableHeaders(user, starTime, endTime);
        // 组装结果集
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(tableHeaders);
        exportHandleResult.setDataList(handleExportData(exportTask, exportTaskCar, user));
        return exportHandleResult;
    }

    /**
     * 数据组装
     * @param exportTask
     * @param exportTaskCar
     * @param user
     * @return
     */
    private List<List<String>> handleExportData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user){
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang();
        Map<Integer, String> translate = languageTransService.translate(GeoConstant.TRANS_TYPE, GeoConstant.TRANS_CODE_LIST, lang);

        List<CarFenceStatisticVo> carFenceStatisticVos = statistic(exportTask, exportTaskCar, user);

        List<String> items;
        String fenceTypeTrans;
        for (CarFenceStatisticVo statisticVo : carFenceStatisticVos) {
            items = new ArrayList<>();
            items.add(String.valueOf(statisticVo.getXh()));
            items.add(statisticVo.getFenceName());

            fenceTypeTrans = translate.get(GeoConstant.getTransCodeByType(statisticVo.getFenceType()));
            items.add(fenceTypeTrans);

            items.add(statisticVo.getInFenceCarCount() + "");
            items.add(statisticVo.getOutFenceCarCount() + "");
            items.add(statisticVo.getInOutCarNum() + "");
            String dateTimeString = languageTransService.getDateTimeString(statisticVo.getAverageDurationTime() * 60, lang);
            items.add(dateTimeString);
            result.add(items);
        }

        return result;
    }


    public List<CarFenceStatisticVo> statistic(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user) {

        // 处理筛选时间
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());

        List<CarFenceStatisticVo> result = new ArrayList<>();

//        // 1.根据前端条件过滤围栏
//        List<CarFence> carFences = new ArrayList<>();
//

        //2. 分组分页查询围栏id
        Long userId = user.getUserId();
        RemoteCarFenceIdDto dto = new RemoteCarFenceIdDto();
        dto.setFkId(userId);
        dto.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        dto.setStartTime(startTime);
        dto.setEndTime(endTime);
//        if (CollectionUtils.isNotEmpty(carFences)) {
//            String carFenceIds = carFences.stream().map(v -> String.valueOf(v.getCarFenceId())).collect(Collectors.joining(","));
//            dto.setCarFenceIds(carFenceIds);
//        }
//        long total = carFenceAlarmDao.countCarFenceIdByPage(params);
//        if (total == 0) {
//            return result;
//        }
        List<Long> carFenceIds = carFenceAlarmService.findCarFenceIdByPage(dto);

        // 3. 根据围栏id查询所有告警数据
        InOutFenceIntervalDto dto2 = new InOutFenceIntervalDto();
        dto2.setFkId(userId);
        dto2.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        dto2.setStartTime(startTime);
        dto2.setEndTime(endTime);
        String carFenceIdsStr = carFenceIds.stream().map(Object::toString).collect(Collectors.joining(","));
        dto2.setCarFenceIds(carFenceIdsStr);

        List<CarInOutFenceAlarm> inOutFenceAlarms = carFenceAlarmService.findInterval(dto2);

        // 4. 统计告警信息
        result = statistic(Collections.emptyList(), carFenceIds, inOutFenceAlarms, startTime);
        return result;
    }


    private List<CarFenceStatisticVo> statistic(List<CarFence> carFences, List<Long> carFenceIds,
                                                List<CarInOutFenceAlarm> inOutFenceAlarms, String startTime) {
        if (CollectionUtils.isEmpty(carFences)) {
            carFences = carFenceService.getByIds(carFenceIds);
        }
        Map<Long, CarFence> carFenceMap = carFences.stream().collect(Collectors.toMap(CarFence::getCarFenceId, v -> v));

        Map<Long, List<CarInOutFenceAlarm>> inoutFenceMap = new HashMap<>();
        List<CarInOutFenceAlarm> temp;
        for (CarInOutFenceAlarm inOutFenceAlarm : inOutFenceAlarms) {
            temp = inoutFenceMap.get(inOutFenceAlarm.getCarFenceId());
            if (temp == null) {
                temp = new ArrayList<>();
                inoutFenceMap.put(inOutFenceAlarm.getCarFenceId(), temp);
            }
            temp.add(inOutFenceAlarm);
        }

        List<CarFenceStatisticVo> result = new ArrayList<>();

        List<CarInOutFenceAlarm> temp2;
        CarFenceStatisticVo vo;
        /**入围栏车次数*/
        int inFenceCarCount;
        /**出围栏车次数*/
        int outFenceCarCount;
        /**出入围栏车辆*/
        Set<String> inOutCarSet;
        /**总计停留时长*/
        int durationTimeTotal;
        int xh = 1;
        for (Long carFenceId : carFenceIds) {
            temp2 = inoutFenceMap.get(carFenceId);
            // 初始化相关属性
            vo = new CarFenceStatisticVo();
            inFenceCarCount = 0;
            outFenceCarCount = 0;
            inOutCarSet = new HashSet<>();
            durationTimeTotal = 0;
            vo.setXh(xh++);
            // 填充围栏属性
            vo.setFenceName(carFenceMap.get(carFenceId).getName());
            vo.setFenceType(carFenceMap.get(carFenceId).getType());
            // 填充计数属性
            for (CarInOutFenceAlarm inOutFenceAlarm : temp2) {
                // -1 代表进出围栏有一个为空
                if(!inOutFenceAlarm.getDuration().equals(-1)){
                    inFenceCarCount++;
                    outFenceCarCount++;
                }else if(StringUtil.isNotBlank(inOutFenceAlarm.getInTime())){
                    inFenceCarCount++;
                }else {
                    outFenceCarCount++;
                }
                inOutCarSet.add(inOutFenceAlarm.getImei());
                // 计算停留时长
                durationTimeTotal += calcDurationTime(inOutFenceAlarm, startTime);
            }
            // 填充停留时长(分钟)
            vo.setAverageDurationTime(durationTimeTotal / temp2.size() / 60);
            vo.setInFenceCarCount(inFenceCarCount);
            vo.setOutFenceCarCount(outFenceCarCount);
            vo.setInOutCarNum(inOutCarSet.size());
            result.add(vo);

        }
        return result;
    }

    /**
     * 临界值计算停留时间
     */
    private int calcDurationTime(CarInOutFenceAlarm carInOutFenceAlarm, String startTime) {
        if (carInOutFenceAlarm.getDuration() != -1) {
            return carInOutFenceAlarm.getDuration();
        } else if (StringUtil.isEmpty(carInOutFenceAlarm.getOutTime())) {
            // 只有进入时间，无离开时间，默认离开时间=当前时间
            return DateTimeUtil.getTime(carInOutFenceAlarm.getInTime(), DateTimeUtil.getUTCNowTime());
        } else if (StringUtil.isEmpty(carInOutFenceAlarm.getInTime())) {
            // 只有离开时间，无进入时间，默认进入时间=startTime
            return DateTimeUtil.getTime(startTime, carInOutFenceAlarm.getOutTime());
        }
        return 0;
    }
}
