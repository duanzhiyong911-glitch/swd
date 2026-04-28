package com.swd.ljdw.device.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.ControlTypeConstant;
import com.swd.ljdw.device.constant.RemoteControlConstant;
import com.swd.ljdw.device.constant.VoiceConstant;
import com.swd.ljdw.device.entity.dto.*;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.TerControlCmdTable;
import com.swd.ljdw.device.entity.pojo.Terminal;
import com.swd.ljdw.device.entity.pojo.carTask.TCarWorkTimer;
import com.swd.ljdw.device.entity.pojo.carTask.TCarWorkTimerStatus;
import com.swd.ljdw.device.entity.pojo.gateway.TerControl;
import com.swd.ljdw.device.entity.pojo.vo.CarWorkTimerVo;
import com.swd.ljdw.device.entity.pojo.vo.WorkBatchVerifyVo;
import com.swd.ljdw.device.entity.pojo.vo.WorkVerifyListVo;
import com.swd.ljdw.device.entity.pojo.vo.WorkVo;
import com.swd.ljdw.device.enums.ResultMsgEnum;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.mapper.core.TCarWorkTimerDao;
import com.swd.ljdw.device.mapper.core.TCarWorkTimerStatusDao;
import com.swd.ljdw.device.mapper.core.TerControlCmdDao;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.ExDataUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CarWorkTimerServiceImpl implements CarWorkTimerService {

    @Autowired
    private TCarWorkTimerDao tCarWorkTimerDao;
    @Autowired
    private CarService carService;
    @Autowired
    private CarFuntionService carFuntionService;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private TCarWorkTimerStatusDao carWorkTimerStatusDao;
    @Autowired
    private TerControlCmdDao terControlCmdDao;
    @Autowired
    private RedisService redisService;
    @Autowired
    private AuthService authService;
    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private OrderLogService orderLogService;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private EnterpriseService enterpriseService;

    private static final DateTimeFormatter DATEFORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIMEFORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * 根据设备唯一标识获取设备定时任务信息
     *
     * @param imei      设备唯一标识
     * @param userToken
     * @return 定时任务信息
     */
    @Override
    public CarWorkTimerVo getWorkTimerByImei(String imei, TokenUser userToken) {
        log.info("传入设备 imei:" + imei);
        // 基础校验
        CarDto car = checkImei(imei, userToken);
        
        if (car == null) {
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    userToken.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }

        // 获取设备定时任务信息
        TCarWorkTimer tCarWorkTimer = tCarWorkTimerDao.getByImei(imei);
        CarWorkTimerVo carWorkTimerVo;
        // 校验设备定时任务是否存在
        if (ObjectUtil.isEmpty(tCarWorkTimer)) {
            // 如果不存在，则封装默认数据返回
            log.info("设备定时任务不存在，封装默认数据返回");
            carWorkTimerVo = new CarWorkTimerVo(
                    imei,
                    car.getMachineName(),
                    0,/* 默认为开启 */
                    2,/* 默认为固定日期 */
                    Collections.singletonList("1"),
                    LocalDate.now().format(DATEFORMATTER),
                    LocalDate.now().format(DATEFORMATTER),
                    LocalTime.now().format(TIMEFORMATTER),
                    LocalTime.now().format(TIMEFORMATTER)
            );
            log.info("封装后的默认数据为：" + carWorkTimerVo);
        } else {
            // 如果存在，则封装数据返回
            log.info("设备定时任务存在，封装数据返回");
            carWorkTimerVo = BeanUtil.toBean(tCarWorkTimer, CarWorkTimerVo.class);
            carWorkTimerVo.setStartDate(ObjectUtil.isEmpty(tCarWorkTimer.getStartDate()) ? null : tCarWorkTimer.getStartDate().format(DATEFORMATTER));
            carWorkTimerVo.setEndDate(ObjectUtil.isEmpty(tCarWorkTimer.getEndDate()) ? null : tCarWorkTimer.getEndDate().format(DATEFORMATTER));
            carWorkTimerVo.setStartTime(ObjectUtil.isEmpty(tCarWorkTimer.getStartTime()) ? null : tCarWorkTimer.getStartTime().format(TIMEFORMATTER));
            carWorkTimerVo.setEndTime(ObjectUtil.isEmpty(tCarWorkTimer.getEndTime()) ? null : tCarWorkTimer.getEndTime().format(TIMEFORMATTER));
            carWorkTimerVo.setWorkType(Arrays.asList(tCarWorkTimer.getWorkType().split(",")));
            log.info("封装后的数据为：" + carWorkTimerVo);
        }
        return carWorkTimerVo;
    }

    /**
     * 批量判断传入的设备是否合规
     *
     * @param workBatchVerifyDto 需要校验任务的参数
     * @param userToken
     * @return 符合规则的设备
     */
    @Override
    public List<WorkBatchVerifyVo> checkWorkBatchVerify(WorkBatchVerifyDto workBatchVerifyDto, TokenUser userToken) {
        // 基础校验
        String imei = workBatchVerifyDto.getImei();
        List<String> imeis = workBatchVerifyDto.getImeis();
        List<String> workTypes = workBatchVerifyDto.getWorkType();
        List<WorkBatchVerifyVo> workList = new ArrayList<>();
        CarDto car;

        // 标记imeis是否是空集合
        boolean isEmptyColl = CollUtil.isEmpty(imeis);
        if (!isEmptyColl) {
            isEmptyColl = true;
            // 验证imeis是否是空字符串集合
            for (String s : imeis) {
                if (StringUtil.isNotBlank(s)) {
                    // 只要找到一个IMEI非空字符串，则标记为非空集合
                    isEmptyColl = false;
                }
            }
        }

        // 校验未传imei的情况
        if (StringUtil.isBlank(imei) && isEmptyColl) {
            throw new BaseException("10071", "1593", "请添加设备", null);
        }

        // 按照imei个数分批量和单个情况考虑，如果imei为空且imeis有一个元素，或imei不为空且imeis为空，则都属于单个imei的情况
        if ((StringUtil.isNotEmpty(imei) && isEmptyColl) ||
                (StringUtil.isEmpty(imei) && imeis.size() == 1)) {
            // 单个imei
            if (!CollUtil.isEmpty(imeis)) {
                imei = imeis.get(0);
            }
            car = checkImei(imei, userToken);
            if (car == null) {
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        userToken.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }

            // 根据workType检查条件
            if (CollUtil.contains(workTypes, "1")) {
                // 检查断油电类型
                checkStopOilType(car, userToken);
            }

//            String userName_single = userService.getByUserId(car.getUserId()).getUserName();
            String userName_single = "";
            List<String> imeiList = Lists.newArrayList();
            imeiList.add(imei);
            List<CarDto> carDtoList = carService.getByImeis(imeiList);
            if (CollectionUtils.isNotEmpty(carDtoList)){
                EnterpriseDto enterprise = enterpriseService.getEnterpriseById(carDtoList.get(0).getEntId());
                userName_single = Objects.nonNull(enterprise)?enterprise.getEntName():"";
            }
            workList.add(new WorkBatchVerifyVo(car.getMachineName(), imei, userName_single));
            return workList;
        } else {
            // 批量imei
            if (!StringUtil.isBlank(imei)) {
                imeis.add(imei);
            }
            if (ObjectUtil.isEmpty(imeis)) {
                throw new BaseException("10143", "31006", "IMEI不能为空", null);
            }
            // 设备imei去重
            imeis = imeis.stream().distinct().collect(Collectors.toList());
            List<CarDto> carDtoList = carService.getByImeis(imeis);
            Map<String/**imei*/, String/**entName*/> imeiEntName = Maps.newHashMap();
            if (CollectionUtils.isNotEmpty(carDtoList)){
                List<Long> entIds = carDtoList.stream().map(CarDto::getEntId).collect(Collectors.toList());
                List<RemoteEnterpriseDto> enterprises = enterpriseService.getEnterpriseByEntIdList(entIds);
                for (CarDto dto : carDtoList) {
                    RemoteEnterpriseDto remoteEnterpriseDto = enterprises.stream().filter(ent -> dto.getEntId().equals(ent.getEntId())).findFirst().orElse(null);
                    imeiEntName.put(dto.getImei(), Objects.nonNull(remoteEnterpriseDto)?remoteEnterpriseDto.getEntName():"");
                }
            }
            for (String imeiTemp : imeis) {
                // 校验设备是否符合要求
                try {
                    car = checkImei(imeiTemp, userToken);
                    if (car == null) {
                        continue;
                    }
                    // 根据workType检查条件
                    if (CollUtil.contains(workTypes, "1")) {
                        // 检查断油电类型
                        checkStopOilType(car, userToken);
                    }
                } catch (BaseException e) {
                    continue;
                }
                // 将检验通过的数据，封装返回
//                String userName_temp = userService.getByUserId(car.getUserId()).getUserName();
                String userName_temp = imeiEntName.get(imeiTemp);
                workList.add(new WorkBatchVerifyVo(car.getMachineName(), imeiTemp, userName_temp));
            }
        }
        return workList;
    }

    /**
     * 批量保存或更新定时任务信息
     *
     * @param carWorkTimerDto 定时任务信息
     * @param userToken
     * @return 批量更新结果
     */
    @Override
    @Transactional
    public WorkVerifyListVo saveOrUpdateWorkBatch(CarWorkTimerDto carWorkTimerDto, TokenUser userToken) {
        // 校验workType是否存在，以及多选情况下，workType不可为“0”
        List<String> workType = carWorkTimerDto.getWorkType();
        if (CollUtil.isEmpty(workType) || (workType.size() > 1 && workType.contains("0"))) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        // 校验是否回传开始和结束时间
        if (StringUtil.isBlank(carWorkTimerDto.getStartTime(), carWorkTimerDto.getEndTime()) ||
        ObjectUtil.equals(carWorkTimerDto.getStartTime(), carWorkTimerDto.getEndTime())) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        // 校验设备是否可以操作
        List<String> imeis = carWorkTimerDto.getImeis();
        if (ObjectUtil.isEmpty(imeis)) {
            imeis = new ArrayList<>();
        }
        List<WorkBatchVerifyVo> workBatchVerifyVoList = checkWorkBatchVerify(
                new WorkBatchVerifyDto(imeis,
                        workType,
                        carWorkTimerDto.getImei()),
                userToken);
        // 获取可操作设备的imeiMap集合
        Map<String, String> imeiMap = workBatchVerifyVoList.stream()
                .collect(Collectors.toMap(WorkBatchVerifyVo::getImei, WorkBatchVerifyVo::getEquipmentName));
        if (CollUtil.isEmpty(imeiMap)) {
            throw new BaseException("10073", "-10027", "无可执行的IMEI号", null);
        }
        List<String> imeiList = imeiMap.keySet().stream().collect(Collectors.toList());
        List<Long> carIds = carService.getByImeis(imeiList).stream().map(CarDto::getCarId).collect(Collectors.toList());
        RemoteValidCarVersionReqDto remoteValidCarVersionReqDto = new RemoteValidCarVersionReqDto();
        remoteValidCarVersionReqDto.setCarIds(carIds);
        remoteValidCarVersionReqDto.setFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_TIMER_SETTING);
        List<Long> carFunctionIdList = carFuntionService.filterCarVersion(remoteValidCarVersionReqDto);
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(carFunctionIdList)) {
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    userToken.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        Map<String, String> newImeiMap = Maps.newHashMap();
        List<String> carFinctionImeiList = carService.getByCarIds(carFunctionIdList).stream().map(CarDto::getImei).collect(Collectors.toList());
        for (String imeiKey : imeiMap.keySet()) {
            String value = imeiMap.get(imeiKey);
            if (carFinctionImeiList.contains(imeiKey)){
                newImeiMap.put(imeiKey, value);
            }
        }
        Map<String, String> finalImeiMap = newImeiMap;
        // 封装数据库参数
        TCarWorkTimer carWorkTimerTemp = BeanUtil.toBean(carWorkTimerDto, TCarWorkTimer.class);
        carWorkTimerTemp.setCreateTime(LocalDateTime.now());
        carWorkTimerTemp.setEndDate(StringUtil.isNotBlank(carWorkTimerDto.getEndDate()) ? LocalDate.parse(carWorkTimerDto.getEndDate(), DATEFORMATTER) : null);
        carWorkTimerTemp.setEndTime(LocalTime.parse(carWorkTimerDto.getEndTime(), TIMEFORMATTER));
        carWorkTimerTemp.setStartDate(StringUtil.isNotBlank(carWorkTimerDto.getStartDate()) ? LocalDate.parse(carWorkTimerDto.getStartDate(), DATEFORMATTER) : null);
        carWorkTimerTemp.setStartTime(LocalTime.parse(carWorkTimerDto.getStartTime(), TIMEFORMATTER));
        carWorkTimerTemp.setUpdateTime(LocalDateTime.now());
        carWorkTimerTemp.setFkId(userToken.getUserId());
        carWorkTimerTemp.setFkIdType(FkIdType.fromUserType(userToken.getUserType()));
        carWorkTimerTemp.setUserId(userToken.getUserId());
        carWorkTimerTemp.setWorkType(String.join(",", workType));
        TCarWorkTimerStatus carWorkTimerStatus = new TCarWorkTimerStatus();
        // 创建返回参数
        List<WorkVo> workVoList = new ArrayList<>();
        final Integer[] total = {0};
        // 执行新增或更新命令
        finalImeiMap.forEach((k, v) -> {
            carWorkTimerTemp.setImei(k);
            carWorkTimerTemp.setEquipmentName(v);
            carWorkTimerStatus.setImei(k);
            carWorkTimerStatus.setWorkType(carWorkTimerTemp.getWorkType());
            carWorkTimerStatus.setPOilStatus(workType.contains("1") ? 0 : -1);
            int count; // 记录成功次数
            if (ObjectUtil.isEmpty(tCarWorkTimerDao.getByImei(k))) {
                // 如果不存在定时任务，则执行新增
                carWorkTimerTemp.setCreateTime(LocalDateTime.now());
                count = tCarWorkTimerDao.insert(carWorkTimerTemp);
                carWorkTimerStatusDao.insert(carWorkTimerStatus);
            } else {
                // 如果存在定时任务，则执行更新
                count = tCarWorkTimerDao.update(carWorkTimerTemp);
                carWorkTimerStatusDao.update(carWorkTimerStatus);
            }
            if (count > 0) {
                // 操作成功
                workVoList.add(new WorkVo(k, ResultMsgEnum.SUCCESSFUL_OPERATION, true, userToken.getLang()));
                total[0] += count;
            }
        });

        // 封装未完成的imei结果
        // imeis.add(carWorkTimerDto.getImei());
        imeis.forEach(imei -> {
            if (!finalImeiMap.containsKey(imei)) {
                workVoList.add(new WorkVo(imei, ResultMsgEnum.UNSURPORTED_MACHINE_TYPE, false, userToken.getLang()));
            }
        });
        Boolean flag = total[0] > 0;

        return new WorkVerifyListVo(
                workVoList,
                flag,
                flag ? ResultMsgEnum.SUCCESSFUL_OPERATION : ResultMsgEnum.FAILED_OPERATION,
                total[0],
                userToken.getLang());
    }

    /**
     * TODO 循环查库，很重的操作，需要优化
     * 校验设备是否正确，且是否属于用户可操作范围
     *
     * @param imei      设备唯一标识
     * @param user 当前用户
     * @return 若合规，则返回设备信息
     */
    public CarDto checkImei(String imei, TokenUser user) {
        // 校验imei是否为15位的数字
        if (!StringUtil.isNumeric(imei) || imei.length() != 15) {
            throw new BaseException("10040", "10040", "IMEI号必须为15位数字", null);
        }

        // 根据imei获取设备信息
        CarDto car = carService.getByImei(imei);
        // 校验设备信息是否存在
        if (ObjectUtil.isEmpty(car)) {
            throw new BaseException("10075", "30042", "IMEI不存在", null);
        }
        // 校验设备是否已经上线（在Redis储存）
        String id = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ID);
        if (StringUtil.isBlank(id)) {
            throw new BaseException("10075", "30042", "IMEI不存在", null);
        }
        
        // 校验版本
        List<RemoteValidCarVersionRespDto> invalidCars = carFuntionService.validCarVersion(
                new RemoteValidCarVersionReqDto(Collections.singletonList(car.getCarId()), SaasFunctionIdConstant.SAAS_FUNCTION_TIMER_SETTING));
        if (!invalidCars.isEmpty()) {
            return null;
        }
        
        // 校验设备权限
        authService.checkDeviceAuth(user, car.getCarId());

        /*
        // 获得登录账号及其下级账号的用户列表
        List<User> byIndexParentLink = userService.getByIndexParentLink(user.getUserId());
        Map<Long, User> userHashMap = new HashMap<>();
        byIndexParentLink.forEach(b -> userHashMap.put(b.getUserId(), b));

        // 校验输入的IMEI在登录账号或其下级账号下？
        User userTemp = userHashMap.get(car.getUserId());
        if (userTemp == null) {
            // IMEI不存在
            throw new BaseException(EErrorType.IMEI_NOT_EXIST, user.getLang());
        }
        */

        return car;
    }

    /**
     * 校验是否为支持断油电的设备
     *
     * @param car 设备信息
     */
    public void checkStopOilType(CarDto car, TokenUser user) {
        Integer machineTypeId = car.getMachineType();
        MachineType machineType = machineTypeService.getByMachineTypeId(machineTypeId);
        // 校验设备类型是否存在
        if (ObjectUtil.isEmpty(machineType)) {
            throw new BaseException("10076", "10045", "设备类型不存在", null);
        }

        // 校验设备类型是否支持断油电
        TerControlCmdTable terControlCmdTable = terControlCmdDao.getByMachineTypeId(machineTypeId.longValue());
        if (ObjectUtil.isEmpty(terControlCmdTable)) {
            throw new BaseException("10077", "30039", "不支持此设备型号", null);
        }
    }

    public void carWorkTimerAdapt() {
        log.info("定时任务033-开始执行设备定时发送任务指令");
        // 获取执行时间段内的任务
        LocalTime nowTime = LocalTime.now();
        LocalDate today = LocalDate.now();
        // ture 表示进入执行时间段，需要发送断油电指令
        // false表示执行时间段外，需要发送恢复油电指令

        // 进入执行任务时间的imei
        List<TCarWorkTimer> carWorkInnerTimeList = tCarWorkTimerDao.selectEnableWork(true, today, nowTime);
        // 过执行任务时间后的imei
        List<TCarWorkTimer> carWorkOuterTimeList = tCarWorkTimerDao.selectEnableWork(false, today, nowTime);
        if (CollUtil.isEmpty(carWorkInnerTimeList) && CollUtil.isEmpty(carWorkOuterTimeList)) {
            log.info("定时任务033-没有需要执行的任务");
            return;
        }
        // 发送任务消息，targetStatus true：执行断油电，false：恢复断油电
        sendWorkMsgHandler(carWorkInnerTimeList, true);
        sendWorkMsgHandler(carWorkOuterTimeList, false);
    }

    /**
     * 校验任务执行状态，未执行则发送MQ消息
     *
     * @param carWorkTimerList
     * @param targetStatus
     */
    private void sendWorkMsgHandler(List<TCarWorkTimer> carWorkTimerList, boolean targetStatus) {
        if (CollectionUtils.isEmpty(carWorkTimerList)){
            return;
        }
        List<String> keys = carWorkTimerList.stream().map(work -> RedisConstant.TERMINAL_IMEI_HEAD + work.getImei()).collect(Collectors.toList());
        Map<String, Map<String, String>> resultMap = redisService.getByHashIds(keys);
        if (MapUtils.isEmpty(resultMap)){
            return;
        }
        // 验证设备是否在线，不在线的剔除
        for (int i = carWorkTimerList.size() - 1; i >= 0; i--) {
            Map<String, String> stringStringMap = resultMap.get(RedisConstant.TERMINAL_IMEI_HEAD + carWorkTimerList.get(i).getImei());
            String online = stringStringMap.get(RedisConstant.REDIS_TER_ONLINE);
            String posStr = stringStringMap.get(RedisConstant.REDIS_TER_LAST_POS);


            if (online == null || !online.equals("1")) {
                carWorkTimerList.remove(i);
            } else {
                Position position = JSONObject.parseObject(posStr, Position.class);
                // exData中油电状态字段oes：0.断油电 1.恢复油电
                String oilElecStatus = ExDataUtil.getKeyValue(position.getExData(), "oes");
                boolean isStopOil = StringUtil.isNotBlank(oilElecStatus) && oilElecStatus.equals("0");
                // 断油电 && 是断油电状态
                if (targetStatus && isStopOil) {
                    carWorkTimerList.remove(i);
                    // 恢复油电 && 是接通油电状态
                } else if (!targetStatus && !isStopOil) {
                    carWorkTimerList.remove(i);
                }
            }
        }
        if (CollUtil.isEmpty(carWorkTimerList)) {
            return;
        }
        // 打印需要的日志
        carWorkTimerList.forEach(carWorkTimer -> {
            log.info("定时任务033-确定需要执行的定时任务imei为: {} ,执行的任务code为: {} ,执行的目标状态为: {} \n",
                    carWorkTimer.getImei(), carWorkTimer.getWorkType(), targetStatus ? "断油电" : "恢复油电");
            carWorkTimer.setTargetStatus(targetStatus);
            try {
                onMessageTCarWorkTimer(carWorkTimer);
            } catch (Exception e) {
                log.error("定时任务033-连接RabbitMQ异常,carWorkTimer:{}", JSON.toJSONString(carWorkTimer), e);
            }
        });
    }

    public void onMessageTCarWorkTimer(TCarWorkTimer carWorkTimer) {
        if (!ObjUtil.isAllNotEmpty(carWorkTimer.getImei(), carWorkTimer.getWorkType())) {
            log.error("定时任务033-设备定时任务消息有误,imei或workType不存在");
            return;
        }
        // 验证幂等性
        String online = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + carWorkTimer.getImei(), RedisConstant.REDIS_TER_ONLINE);
        boolean stopOilStatus = carWorkTimer.getTargetStatus();
        if (online == null || !online.equals("1")) {
            log.error("定时任务033-设备定时任务消息接收到,但设备已离线,不执行任务");
            return;
        }
        String posStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + carWorkTimer.getImei(), RedisConstant.REDIS_TER_LAST_POS);
        Position position = JSONObject.parseObject(posStr, Position.class);
        // exData中油电状态字段oes：0.断油电 1.恢复油电
        String oilElecStatus = ExDataUtil.getKeyValue(position.getExData(), "oes");
        boolean isStopOil = StringUtil.isNotBlank(oilElecStatus) && oilElecStatus.equals("0");
        if (stopOilStatus && isStopOil) {
            log.error("定时任务033-设备定时任务消息接收到,但设备已断油电,不执行任务,imei = {}", carWorkTimer.getImei());
            return;
        } else if (!stopOilStatus && !isStopOil) {
            log.error("定时任务033-设备定时任务消息接收到,但设备已恢复油电,不执行任务,imei = {}", carWorkTimer.getImei());
            return;
        }
        // 根据workType发送对应指令
        List<String> workType = Arrays.asList(carWorkTimer.getWorkType().split(","));
        if (ObjUtil.isNotEmpty(workType) && workType.contains("1")) {
            String startTimeString = DateTimeUtil.localTime2String(carWorkTimer.getStartTime(), DateTimeUtil.HMS_TIME_FORMATTER);
            String endTimeString = DateTimeUtil.localTime2String(carWorkTimer.getEndTime(), DateTimeUtil.HMS_TIME_FORMATTER);
            encapsulateOilCmd(carWorkTimer.getImei(), stopOilStatus, startTimeString, endTimeString);
        }
        log.info("定时任务033-设备 {} 发送 workType[{}] 指令成功", carWorkTimer.getImei(), carWorkTimer.getWorkType());
    }

    /**
     * 封装断油电指令并发送
     * @param imei 设备唯一id
     * @param stopOilStatus true.断油电 false.恢复油电
     */
    private void encapsulateOilCmd(String imei, Boolean stopOilStatus, String startTime, String endTime) {
        Terminal ter = terminalCacheService.getTypeByImei(imei);
        if (ter == null) {
            log.error("定时任务033-设备 {} 不存在", imei);
            throw new RuntimeException("设备不存在");
        }
        TerControlCmdTable terControlCmd = terControlCmdDao.getByMachineTypeId(ter.getMachineTypeId().longValue());
        String oilOrder = stopOilStatus ? terControlCmd.getStopOilCmd() : terControlCmd.getSupplyOilCmd();
        if (ObjUtil.isEmpty(oilOrder)) {
            log.error("定时任务033-设备 {} {}油电指令不存在", imei, stopOilStatus ? "断" : "恢复");
            return;
        }
        List<String> orderValue = Lists.newArrayList();
        orderValue.add(oilOrder);
        CarDto carDto = carService.getByImei(imei);
        OrderLogDto lastLog = orderLogService.getLastLog(carDto.getCarId(), orderValue);
        String nowTimeDate = DateTimeUtil.getNowTimeFormatter(DateTimeUtil.YMD_FORMAT);
        String startTimeDate = nowTimeDate+" "+startTime;
        String endTimeDate = nowTimeDate+" "+endTime;
        if (Objects.nonNull(lastLog) && DateTimeUtil.isBetweenTime(DateTimeUtil.UTCToCST(lastLog.getRespTime(), DateTimeUtil.GENERAL_FORMAT, DateTimeUtil.GENERAL_FORMAT), startTimeDate, endTimeDate)){
            log.error("定时任务033-设备 {} {}油电指令已经执行成功，不再下发", imei, stopOilStatus ? "断" : "恢复");
            return;
        }
        TCarWorkTimer carWorkTimer = tCarWorkTimerDao.getByImei(imei);
        // 封装指令对象
        String serNO = StringUtil.getUUID();
        RemoteControl remoteControl = new RemoteControl();
        remoteControl.setSerNO(serNO);
        remoteControl.setImei(imei);
        remoteControl.setCarId(Long.parseLong(redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ID)));
        remoteControl.setControlType(ControlTypeConstant.CONTROL_TYPE_CONTROL);
        remoteControl.setParamName(oilOrder);
        remoteControl.setParamKv("{\"on\":0}");
        remoteControl.setFkId(carWorkTimer.getFkId());
        remoteControl.setFkIdType(carWorkTimer.getFkIdType());
        //发送mq并缓存
        sendCmdToProtocol(remoteControl);
        //持久化指令日志
        persistOrderLog(remoteControl, carWorkTimer.getFkId(), FkIdType.fromUserType(carWorkTimer.getFkIdType()));
        log.info("定时任务033-设备定时断油电,imei={},serNO={},oilOrder={}", imei, serNO, oilOrder);

    }

    /**
     * 发送mq并缓存
     * @param remoteControl 远程控制
     */
    private void sendCmdToProtocol(RemoteControl remoteControl) {
        String serNO = remoteControl.getSerNO();
        String imei = remoteControl.getImei();
        String queueKey = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_GATE_QUEUE);
        if (StringUtil.isBlank(queueKey)) {
            log.warn("定时任务033-没有找到设备所在网关队列名称,imei={}", imei);
            return;
        }
        TerControl terControl = new TerControl();
        terControl.setControlType(remoteControl.getControlType());
        terControl.setImei(remoteControl.getImei());
        terControl.setControlName(remoteControl.getParamName());
        MqMsg mqMsg = new MqMsg(
                MqMsgIdConstant.MQ_MSG_ID_CONTROL_TER,
                serNO,
                MqConstant.EXCHANGE_UP_ORDER,
                MqConstant.ROUTING_KEY_SWD_LJDW_WEB_CLIENT_01,
                terControl,
                RemoteControlConstant.STATE_CONTROL_SEND_NO
        );
        //发送消息到队列
        mQProducer.sendDataToQueue(queueKey, JSONObject.toJSONString(mqMsg));
        //缓存
        redisService.set(RedisConstant.REMOTE_CONTROL, serNO, JSONObject.toJSONString(remoteControl));
        mqMsg.setState(RemoteControlConstant.STATE_CONTROL_SEND_NO);
        redisService.set(RedisConstant.REMOTE_CONTROL_MQMSG, serNO, JSONObject.toJSONString(mqMsg));
    }

    /**
     * 持久化指令日志
     * @param remoteControl 远程控制
     */
    private void persistOrderLog(RemoteControl remoteControl, Long fkId, Integer fkIdType) {
        String imei = remoteControl.getImei();
        CarDto car = carService.getByImei(imei);
        OrderLogDto orderLog = new OrderLogDto();
        orderLog.setSerNO(remoteControl.getSerNO());
        orderLog.setFkIdType(fkIdType);
        orderLog.setFkId(fkId);
        orderLog.setCarId(remoteControl.getCarId());
        orderLog.setImei(imei);
        orderLog.setMachineName(car.getMachineName());
        orderLog.setCarNO(car.getCarNO());
        orderLog.setOrderType(String.valueOf(remoteControl.getControlType()));
        orderLog.setOrderValue(remoteControl.getParamName());
        //在线指令
        orderLog.setSendType(0);
        //未下发
        orderLog.setState(RemoteControlConstant.STATE_CONTROL_SEND_NO);
        orderLog.setSendTime(DateTimeUtil.getUTCNowTime());
        @SuppressWarnings("unchecked")
        Map<Object,Object> map = JSONObject.parseObject(remoteControl.getParamKv(), Map.class);
        orderLog.setParamKeyValue(StringUtil.map2String(map));
        orderLog.setVoiceType(VoiceConstant.VoiceTypeEnum.DEFAULT.getCode());
        orderLogService.insert(orderLog);
    }


}
