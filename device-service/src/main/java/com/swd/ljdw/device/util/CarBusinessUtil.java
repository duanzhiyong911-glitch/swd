package com.swd.ljdw.device.util;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.ExportTypeEnum;
import com.swd.ljdw.commons.constant.ParameterConstant;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.constant.*;
import com.swd.ljdw.device.constant.translate.CarStatusTranslate;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.pojo.carTask.AssembleExcleVo;
import com.swd.ljdw.device.entity.pojo.carTask.IotCardsVo;
import com.swd.ljdw.device.entity.pojo.carTask.QueryCardsDto;
import com.swd.ljdw.base.core.exception.BaseException;
import org.apache.commons.collections.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 车辆业务 工具类
 *
 * @author: saiuna
 * @Date: 2020/10/28  10:48
 */
public class CarBusinessUtil {
    /**
     * <pre>
     *  0: 正常
     *  1: 空号
     *  2: 到期停机
     *  3: 超额停机停网络GPRS
     *  4: 未开套餐
     *  5: 待开机
     *  6: 待开gprs </pre>
     */
    private static Map<Integer, String> iccidStateMap = new HashMap<>(9);

    private static String IOT_LOGIN_NAME = "ljdw";

    static {
        iccidStateMap.put(0, "正常");
        iccidStateMap.put(1, "空号");
        iccidStateMap.put(2, "到期停机");
        iccidStateMap.put(3, "超额停机");
        iccidStateMap.put(4, "未开套餐");
        iccidStateMap.put(5, "待复机");
        iccidStateMap.put(6, "待开GPRS");
    }

    /**
     * 获取业务导出字段- 基础字段
     *
     * @return
     */
    public static List<String> getTaskBaseInfoParams() {
        //所属账号、用户备注、
        String[] paramsIdx = {"machineName", "imei", "machineTypeName", "entName", "carNO", "simNO", "iccid", "iccidStateName", "saleTime", "activeTime", "platformTime", "serviceTime",  "carRemark", "driverTel"};
        return Arrays.asList(paramsIdx);
    }

    public static List<String> getTaskBaseInfoTitle(List<Long> baseParamIds) {
        if (CollectionUtils.isEmpty(baseParamIds)) {
            return Collections.emptyList();
        }
        List<String> titles = new ArrayList<>(baseParamIds.size());
        //常用可以定义成map
        for (Long paramId : baseParamIds) {
            switch (paramId.toString()) {
                case "0":
                    titles.add("设备名称");
                    break;
                case "1":
                    titles.add("imei");
                    break;
                case "2":
                    titles.add("设备类型");
                    break;
                case "3":
                    titles.add("所属账号");
                    break;
                case "4":
                    titles.add("车牌号");
                    break;
                case "5":
                    titles.add("SIM卡号码");
                    break;
                case "6":
                    titles.add("ICCID");
                    break;
                case "7":
                    titles.add("SIM卡状态");
                    break;
                case "8":
                    titles.add("销售时间");
                    break;
                case "9":
                    titles.add("激活时间");
                    break;
                case "10":
                    titles.add("到期时间");
                    break;
//                case "11":
//                    titles.add("保持状态时间");
//                    break;
                case "12":
                    titles.add("设备备注");
                    break;
//                case "13":
//                    titles.add("联系人电话");
//                    break;
                default:
                    break;
            }
        }
        return titles;
    }

    /***
     * 获取状态字段
     * @return
     */
    public static List<String> getTaskCarStateParams() {
        //最近一次定位时间, 最近信号时间, 电量信息， 状态（0离线， 1 在线（若静止（2）， 则静止多长时间）），状态值（根据状态判断），
        String[] paramsIdx = {"groupName", "lastPointTime", "lastSignalTime", "power", "volatile", "state", "stateValue", "cardExpiryTime",
                "uploadTime","locationState","locateMode","signalStrength","speedKmh","alarmType","accStatus","todaySMileageKm","longitude","latitude","location","Temperature"};
        return Arrays.asList(paramsIdx);
    }

    public static List<String> getTaskStateTitle(List<Long> stateParamIds) {
        if (CollectionUtils.isEmpty(stateParamIds)) {
            return Collections.emptyList();
        }
        List<String> titles = new ArrayList<>(stateParamIds.size());

        for (Long paramId : stateParamIds) {
            switch (paramId.toString()) {
                case "0":
                    titles.add("分组名称");
                    break;
                case "1":
                    titles.add("最近定位时间");
                    break;
                case "2":
                    titles.add("最近信号时间");
                    break;
                case "3":
                    titles.add("电量信息");
                    break;
                case "4":
                    titles.add("电压信息");
                    break;
                case "5":
                    titles.add("设备状态");
                    break;
                case "6":
                    titles.add("保持状态时间");
                    break;
                case "7":
                    titles.add("卡到期时间");
                    break;
//                case "8":
//                    titles.add("卡状态-时间"); //紧跟卡状态
//                    break;
                default:
                    break;
            }
        }
        return titles;
    }

    /***
     *
     * @param state
     * @return return "--" if state is null or not exists
     */
    public static String getIccidStateName(Integer state) {
        if (state == null) {
            return "--";
        }
        return iccidStateMap.getOrDefault(state, "--");
    }

    /**
     * 设备列表导出参数翻译
     */
    public static Map<String, String> getParamsTrans(CarDto car, Map<Integer, String> translate) {
        Map<String, String> params = new HashMap<>();
        int active = 0;
        int online = 0;
        if (car.getCarStatus() != null) {
            online = car.getCarStatus().getOnline() == null ? 0 : car.getCarStatus().getOnline();
            active = 1;
        }
        String status = translate.get(CarStatusTranslate.UN_USE.getTransCode());
        if (active == 1) {
            if (car.getServiceState() == 1 || car.getServiceState() == 2) {
                status = translate.get(CarStatusTranslate.EXPIRED.getTransCode());
            } else if (online == 1) {
                status = translate.get(CarStatusTranslate.ONLINE.getTransCode());
            } else {
                status = translate.get(CarStatusTranslate.OFFLINE.getTransCode());
            }
        }
        params.put(ParameterConstant.STATUS, status);
        return params;
    }

    /***
     * 获取车联网的数据
     * @param cardNosOrIccIds
     * @return
     */
    public static List<IotCardsVo> getIotIccidData(List<String> cardNosOrIccIds, String IOT_LINK_URL) {
        QueryCardsDto queryCardsDto = new QueryCardsDto(cardNosOrIccIds, IOT_LOGIN_NAME);
        if(StringUtil.isBlank(IOT_LINK_URL)){
            throw new BaseException(SourceErrorType.SERVICE);
        }
        String responMsg = HttpClientUtil.doHttpPost(JSONObject.toJSONString(queryCardsDto), IOT_LINK_URL, IOT_LINK_URL);
        if (StringUtil.isBlank(responMsg)) {
            return Collections.emptyList();
        }
        JsonResult result = JSONObject.parseObject(responMsg, JsonResult.class);
        if (ResponseCode.SUCC.equals(result.getRet())) {
            List<IotCardsVo> cardsVos = JSONObject.parseArray(result.getData().toString(), IotCardsVo.class);
            return cardsVos;
        } else {
            LogUtil.warn("请求iot 车辆往失败， 参数 = {}", Arrays.toString(cardNosOrIccIds.toArray()));
            return Collections.emptyList();
        }
    }

    public static void main(String[] args) {
        List<String> baseInfoParams = getTaskBaseInfoParams();
    }

    public static List<String> getTaskRealTimeTitle(List<Long> stateParamIds) {
        if (CollectionUtils.isEmpty(stateParamIds)) {
            return Collections.emptyList();
        }
        return stateParamIds.stream().map(String::valueOf)
                .map(ExportRealTimeParamEnum.stateParamMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public static List<String> getTaskBaseInfoTitleV2(List<Long> baseParamIds) {
        if (CollectionUtils.isEmpty(baseParamIds)) {
            return Collections.emptyList();
        }
        return baseParamIds.stream().map(Object::toString)
                .map(ExportBaseParamEnum.baseParamMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public static Collection<String> getTaskStateTitleV3(List<Long> stateParamIds, Integer exportDataType, AssembleExcleVo assembleExcleVo) {
        if (CollectionUtils.isEmpty(stateParamIds)) {
            return Collections.emptyList();
        }
        List<String> titles = new ArrayList<>();
        if (exportDataType.equals(ExportTypeEnum.Base_Export.getType())) {
            // 状态字段
            titles = stateParamIds.stream().map(Object::toString)
                    .map(ExportStateParamEnum.stateParamMap::get)
                    .filter(Objects::nonNull)
                    .peek(value -> {
                        if (ExportStateParamEnum.GROUP_NAME.getTranscode().equals(value)) {
                            assembleExcleVo.setGroupName(true);
                        } else if (ExportStateParamEnum.VEHICLE_STATE.getTranscode().equals(value)) {
                            assembleExcleVo.setCarState(true);
                        }
                    })
                    .collect(Collectors.toList());
        } else if (exportDataType.equals(ExportTypeEnum.STA_Export.getType())) {
            // 统计字段
            titles = stateParamIds.stream().map(Object::toString)
                    .map(ExportStaParamEnum.stateParamMap::get)
                    .filter(Objects::nonNull)
                    .peek(value -> {
                        if (ExportStaParamEnum.TOTAL_MILEAGE.getTranscode().equals(value)
                                || ExportStaParamEnum.TOTAL_OVERSPEED.getTranscode().equals(value)
                                || ExportStaParamEnum.TOTAL_STOP.getTranscode().equals(value)
                        ) {
                            assembleExcleVo.setStaOverview(true);
                        } else if (ExportStaParamEnum.SHARP_TURN.getTranscode().equals(value)
                                || ExportStaParamEnum.RAPID_ACCELERATION.getTranscode().equals(value)
                                || ExportStaParamEnum.RAPID_DECELERATION.getTranscode().equals(value)
                        ) {
                            assembleExcleVo.setStaDriving(true);
                        } else {
                            assembleExcleVo.setStaFuel(true);
                        }
                    })
                    .collect(Collectors.toList());
        }
        return titles;
    }
}
