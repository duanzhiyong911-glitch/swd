package com.swd.ljdw.user.controller;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemotePunchRecordService;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordListDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordVo;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.constant.PunchRecordConstant;
import com.swd.ljdw.user.constant.translate.PunchRecordStateTranslation;
import com.swd.ljdw.user.constant.translate.PunchRecordTableHeaders;
import com.swd.ljdw.user.constant.translate.PunchRecordWorkTranslation;
import com.swd.ljdw.user.entity.dto.PunchRecordDelReqDto;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.pojo.PunchRecord;
import com.swd.ljdw.user.entity.pojo.PunchTimeRule;
import com.swd.ljdw.user.entity.pojo.query.PunchRecordReq;
import com.swd.ljdw.user.entity.pojo.vo.PunchTimeRuleVo;
import com.swd.ljdw.user.entity.pojo.vo.WorkTimeVo;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.BeanUtil;
import com.swd.ljdw.user.util.ListUtils;
import com.swd.ljdw.user.util.NumberUtils;
import com.swd.ljdw.user.util.StringUtil;
import com.swd.ljdw.user.util.validator.ValidatorUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


/**
 *
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
@Slf4j
@Api(tags = "打卡统计")
@RestController
@RequestMapping(RemotePunchRecordService.PATH)
public class PunchRecordController extends AbstractController implements RemotePunchRecordService {

    @Autowired
    private PunchRecordService punchRecordService;
    @Autowired
    private CarService carService;

    @Autowired
    private AuthService authService;

    @Autowired
    private PunchTimeRuleService punchTimeRuleService;
    
    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private UserService userServie;

    @Autowired
    private LanguageTransService languageTransService;
    
    @Autowired
    private RemoteCarFunctionService carFunctionService;

    
//
//    /**打卡设备类型*/
//    private static final int PUNCH_TYPE_S309 = 94;


    /**
     * 列表
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "列表")
    @ApiImplicitParam(name = "req", value = "打卡统计", dataType = "PunchRecordReq", dataTypeClass = PunchRecordReq.class)
    @GetMapping("/list")
    public JsonResult<List<PunchRecord>> list(PunchRecordReq req){
        TokenUser user = getTokenUser();
        if(!UserUtils.singleDevice(user) && (req.getEntId()==null || req.getEntId()==0)){
            req.setEntId(user.getEntId());
        }
        if (UserUtils.singleDevice(user)){
            req.setCarId(user.getUserId());
        }
        Map<String, Object> params = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        Boolean subFlag = req.getSubFlag() == null ? Boolean.FALSE : req.getSubFlag();
        Long groupId = req.getGroupId() == null ? null : req.getGroupId().longValue();
        //获取打卡设备（94 S309 ）
        if (req.getCarId() == null) {
            List<com.swd.ljdw.api.pojo.location.third.CarDto> carDtoList = carFunctionService.listCarByVersionByMachineTypes(SaasFunctionIdConstant.SAAS_FUNCTION_PUNCH_RECORD,
                    req.getEntId(),
                    subFlag ? 1 : 0,
                    groupId,
                    true,
                    CarConstant.PUNCH_TYPES,
                    null,
                    null,
                    null
            ).getData();
            if (CollectionUtils.isEmpty(carDtoList)) {
                throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
            }
            List<String> imeis = carDtoList.stream().map(com.swd.ljdw.api.pojo.location.third.CarDto::getImei).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(imeis)) {
                return JsonResponseUtil.succ(Collections.emptyList(), 0, req);
            }
            // 超过则只能指定用户查询
            if (imeis.size() > 1980) {
                imeis = imeis.subList(0, 1980);
            }
            params.put("imeis", imeis);
        } else {
            authService.checkDeviceAuth(user, req.getCarId());
            CarDto carDto = checkCarFunction(req, user);
            if (carDto == null) {
                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
            }
            if (!CarConstant.PUNCH_TYPES.contains(carDto.getMachineType())) {
                throw new BaseException(ErrorTranslateCode.MODEL_NOT_SUPPORT_FUNCTION);
            }
            params.put("imei", carDto.getImei());
        }
        Integer count = punchRecordService.getListCount(params);
        if (count == 0) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0, req);
        }
        params.put("offset", Objects.isNull(req.getPageIndex())?0:req.getOffset());
        params.put("pageSize", Objects.isNull(req.getPageSize())?20:req.getPageSize());
        if (StringUtils.isNotBlank(req.getStartTime()) && StringUtils.isNotBlank(req.getEndTime())){
            params.put("startTime", req.getStartTime());
            params.put("endTime", req.getEndTime());
        }
        //暂时先把设备所属部门名称去掉，太麻烦，后面有时间再优化
        List<PunchRecord> list = punchRecordService.getList(params, req.getAddressFlag(), req.getMapType(), subFlag, "", user);
        return JsonResponseUtil.succ(list, count, req);
    }


    /**
     * 列表 导出
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "列表 导出")
    @ApiImplicitParam(name = "req", value = "打卡统计参数", dataType = "PunchRecordReq", dataTypeClass = PunchRecordReq.class)
    @RequestMapping(value = "/listExport", method = {RequestMethod.GET, RequestMethod.POST})
    @CommonRepeatRequestChecker
    public void listExport(@RequestBody PunchRecordReq req, HttpServletResponse response){
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        String lang = user.getLang();
        if(req.getEntId()==null || req.getEntId()==0){
            req.setEntId(user.getEntId());
        }

        long start = System.currentTimeMillis();
        Map<String, Object> params = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        List<String[]> result = new ArrayList<>();

        Map<Integer, String> translate1 = languageTransService.translate(TranslationTypeEnum.EXPORT, PunchRecordTableHeaders.TRANS_CODE_LIST, lang);
        //基础参数
        String[] titles = {translate1.get(PunchRecordTableHeaders.DEVICE_NAME.getTransCode()),
                translate1.get(PunchRecordTableHeaders.DEPARTMENT.getTransCode()),
                translate1.get(PunchRecordTableHeaders.DATE.getTransCode()),
                translate1.get(PunchRecordTableHeaders.TYPE.getTransCode()),
                translate1.get(PunchRecordTableHeaders.PUNCH_TIME.getTransCode()),
                translate1.get(PunchRecordTableHeaders.STATE.getTransCode()),
                translate1.get(PunchRecordTableHeaders.PUNCH_LOCATION.getTransCode())};
        result.add(titles);
        Boolean subFlag = req.getSubFlag() == null ? Boolean.FALSE : Boolean.TRUE;
        Integer groupId = req.getGroupId();
        //获取打卡设备（94 S309 ）
        if (req.getCarId() == null) {
            List<com.swd.ljdw.api.pojo.location.third.CarDto> carDtoList = carFunctionService.listCarByVersionByMachineTypes(SaasFunctionIdConstant.SAAS_FUNCTION_PUNCH_RECORD,
                    req.getEntId(),
                    subFlag ? 1 : 0,
                    groupId == null ? -1 : groupId.longValue(),
                    true,
                    CarConstant.PUNCH_TYPES,
                    null,
                    null,
                    null
            ).getData();
            if (carDtoList.isEmpty()) {
                throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
            }
            List<String> imeis = carDtoList.stream().map(com.swd.ljdw.api.pojo.location.third.CarDto::getImei).collect(Collectors.toList());
            if (imeis.isEmpty()) {
                ExportExcelUtils.exportExcel(response,  "打卡统计_", result, true);
                return;
            }
            //超过则只能指定用户查询
            if (imeis.size() > 1980) {
                imeis = imeis.subList(0, 1980);
            }
            params.put("imeis", imeis);
        } else {
            CarDto byCarDtoId = checkCarFunction(req, user);
            if (byCarDtoId == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            params.put("imei", byCarDtoId.getImei());
        }
        List<PunchRecord> list = new ArrayList<>();
        Integer count = punchRecordService.getListCount(params);
        if (count > 0) {
            params.put("pageSize", count);
            params.put("offset", 0);
            list.addAll(punchRecordService.getList(params, Boolean.FALSE, req.getMapType(), subFlag, "", user));
        }
        ArrayList<Integer> arr = new ArrayList<>();
        arr.addAll(PunchRecordWorkTranslation.TRANS_CODE_LIST);
        arr.addAll(PunchRecordStateTranslation.TRANS_CODE_LIST);

        Map<Integer, String> translate = languageTransService.translate(PunchRecordWorkTranslation.TRANS_TYPE.getType(),
                arr, user.getLang());

        for (PunchRecord record : list) {
            String time = DateTimeUtil.convertUtc0ToLocalTime(record.getPunchTime(), user.getTimeZone(), user.getTimeScale());
            Integer workTypeTransCode = PunchRecordWorkTranslation.CODE_TRANS_CODE_MAP.get(record.getType());
            String workType = translate.get(workTypeTransCode);
            Integer stateTransCode = PunchRecordStateTranslation.CODE_TRANS_CODE_MAP.get(record.getState());
            String state = translate.get(stateTransCode);
            String[] paramArray = {record.getMachineName(), record.getName(), time.substring(0,10), workType, time,
                    state, record.getAddress() };
            result.add(paramArray);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        log.info("打卡统计3组装数据---时间={} -- {}, 耗时 = {} ",req.getStartTime(), req.getEndTime(), (System.currentTimeMillis() - start)/1000);
        ExportExcelUtils.exportExcel(response,  "打卡统计_", result, true);
    }
    
    private CarDto checkCarFunction(@RequestBody PunchRecordReq req, TokenUser user) {
        if (!carFunctionService.checkCarVersion(req.getCarId(), SaasFunctionIdConstant.SAAS_FUNCTION_PUNCH_RECORD)) {
            InformationCard informationCard = enterpriseService.getServiceInformation(
                    user.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            );
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        return carService.getByCarId(req.getCarId());
    }
    
    
    /**
     * 获取但设备的设置
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "获取设备的设置")
    @ApiImplicitParam(name = "imei", value = "设备IMEI号", dataType = "String", dataTypeClass = String.class)
    @GetMapping("/ruleInfo")
    public JsonResult getRuleInfo(String imei){
        TokenUser user = getTokenUser();
        if (StringUtil.isBlank(imei)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        if (!NumberUtils.isNumericzidai(imei)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR, user.getLang(), imei);
        }
        return JsonResponseUtil.succ(punchTimeRuleService.getByImei(imei));
    }

    /**
     * 车辆绑定设置
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "车辆绑定设置")
    @ApiImplicitParam(name = "timeRuleVo", value = "打卡时间规则Vo对象", dataType = "PunchTimeRuleVo", dataTypeClass = PunchTimeRuleVo.class)
    @OperationLog(module = BusinessType.PUNCH, action = OperationType.UPDATE)
    @PostMapping(value = "/bindRule")
    public JsonResult bindRule(@RequestBody PunchTimeRuleVo timeRuleVo){
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        if (CollUtil.isEmpty(timeRuleVo.getPunchTimeRules()) || CollUtil.isEmpty(timeRuleVo.getCarIds())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        checkTimeRule(timeRuleVo.getPunchTimeRules());
        List<Long> carIds = ListUtils.getUniqueCollection(timeRuleVo.getCarIds());
        /**判断对车辆是否有权限*/
        for(Long carId: carIds){
            authService.checkDeviceAuth(user, carId);
        }
        timeRuleVo.setCarIds(carIds);
        return punchTimeRuleService.bindRule(timeRuleVo);
    }

    /**
     * <pre>
     * 校验时间格式
     *       (1)开始时间不能大于结束时间
     *       (2)时间格式必须正确 HH:mm:00
     *       (3)上班时间段不能超过5条
     * <pre/>
     * @Date: 2021/4/6  12:51
     * @return true if isValida
     * @param punchTimes
     */
    private void checkTimeRule(List<PunchTimeRule> punchTimes) {
        if (CollUtil.isEmpty(punchTimes)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (punchTimes.size() > 5) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        for (PunchTimeRule timeVo : punchTimes) {
            ValidatorUtils.validParmsOfTime(timeVo.getStartTime(), timeVo.getEndTime(), 8);
            boolean isBefore = DateTimeUtil.compare_date(sdf, timeVo.getStartTime(), timeVo.getEndTime());
            if (!isBefore) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        }
    }


    /**
     * 工作时长
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "工作时长")
    @ApiImplicitParam(name = "req", value = "打卡统计参数", dataType = "PunchRecordReq", dataTypeClass = PunchRecordReq.class)
    @GetMapping("/workTimes")
//   @RequiresPermissions("punch:record:list")
    public JsonResult getWorkTimes(PunchRecordReq req){
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        //优化点，可在maintain每次接收到下班卡的时候统计
        if (StringUtil.isBlank(req.getImei())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        CarDto carDto = carService.getByImei(req.getImei());
        if (carDto == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 非打卡设备
        if (!CarConstant.PUNCH_TYPES.contains(carDto.getMachineType())) {
            return JsonResponseUtil.succ(Collections.emptyList());
        }
        if (!user.getUserType().equals(UserConstant.USER_TYPE_CAR)) {
            authService.checkDeviceAuth(user, carDto.getCarId());
//            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carDto.getCarId());
        }
        List<WorkTimeVo> workTimes = punchRecordService.getWorkTimes(req.getImei(), req.getStartTime(), req.getEndTime(), user.getTimeZone());
        return JsonResponseUtil.succ(workTimes);
    }

    /**
     * 工作时长
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    /* 按车辆统计导出 */
    @ApiOperation(value = "工作时长")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imei", value = "设备IMEI", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "state", value = "状态", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @RequestMapping(value = "/workTimesExport", method = {RequestMethod.GET,RequestMethod.POST})
    public void workTimesExport(@RequestBody PunchRecordReq req, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        //优化点，可在maintain每次接收到下班卡的时候统计
        if (StringUtil.isBlank(req.getImei())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        CarDto carDto = carService.getByImei(req.getImei());
        if (carDto == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (!userServie.isAdmin(user.getUserId())) {
            authService.checkDeviceAuth(user, carDto.getCarId());
        }
        List<WorkTimeVo> workTimes;
        //非打卡设备
        if (CarConstant.PUNCH_TYPES.contains(carDto.getMachineType().intValue())) {
            workTimes = punchRecordService.getWorkTimes(req.getImei(), req.getStartTime(), req.getEndTime(), user.getTimeZone());
        } else {
            workTimes = Collections.emptyList();
        }
        List<String[]> result = new ArrayList<>();
        //基础参数
        String[] titles = {"日期", "工作时长"};
        result.add(titles);
        String tableHeader = "设备名称: @machineName|0,4";;
        tableHeader = tableHeader.replace("@machineName", carDto.getMachineName());
        for (WorkTimeVo workTimeVo : workTimes) {
            String[] paramArray = {workTimeVo.getWorkDay(), languageTransService.getDateTimeString(workTimeVo.getWorkTime().intValue(), "en")};
            result.add(paramArray);
        }
//        ExportExcelUtils.exportExcelByList(response, tableHeader, DateTimeUtil.getNowTimeyyyyMMdd(), result);
        ExportExcelUtils.exportExcel(response,  carDto.getMachineName() + "_workTime", tableHeader, result, true);
    }






    /**
     * 信息
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "获取信息")
    @ApiImplicitParam(name = "recordId", value = "打卡记录ID", dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/info")
//   @RequiresPermissions("punch:record:info")
    public JsonResult info(@RequestParam("recordId") Long recordId){
		PunchRecord entity = punchRecordService.selectById(recordId);

        return JsonResponseUtil.succ(entity);
    }

    /**
     * 保存
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @Override
    @ApiOperation(value = "保存打卡记录")
    @ApiImplicitParam(name = "punchRecord", value = "打卡记录", dataType = "PunchRecord", dataTypeClass = PunchRecord.class)
    @PostMapping("/save")
//    @RequiresPermissions("punchrecord:save")
    public JsonResult save(@RequestBody RemotePunchRecordDto punchRecord){
		punchRecordService.insert(punchRecord);

        return JsonResponseUtil.succ();
    }

    /**
     * 修改
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @Override
    @ApiOperation(value = "修改打卡记录")
    @ApiImplicitParam(name = "punchRecord", value = "打卡记录", dataType = "PunchRecord", dataTypeClass = PunchRecord.class)
    @PutMapping("/update")
//   @RequiresPermissions("punchrecord:update")
    public JsonResult update(@RequestBody RemotePunchRecordDto punchRecord){
		punchRecordService.update(punchRecord);

        return JsonResponseUtil.succ();
    }

    /**
     * 删除
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @ApiOperation(value = "删除打卡记录")
    @ApiImplicitParam(name = "recordIds", value = "打卡记录ID数组", dataType = "PunchRecordDelReqDto", dataTypeClass = PunchRecordDelReqDto.class)
    @DeleteMapping("/delete")
//   @RequiresPermissions("punchrecord:delete")
    public JsonResult delete(@RequestBody PunchRecordDelReqDto dto){
		punchRecordService.removeByIds(Arrays.asList(dto.getRecordIds()));

        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping("/getLatestRecord")
    public JsonResult<RemotePunchRecordVo> getLatestRecord(@RequestParam("imei") String imei) {
        return JsonResponseUtil.succ(punchRecordService.getLatestRecord(imei));
    }

    @Override
    @GetMapping("/getListByImei")
    public JsonResult<List<RemotePunchRecordVo>> getListByImei(@RequestParam("imei") String imei,
                                                               @RequestParam("startTime") String startTime,
                                                               @RequestParam("endTime") String endTime,
                                                               @RequestParam("timeZoneSecond") Integer timeZoneSecond) {
        List<PunchRecord> list = punchRecordService.getListByImei(imei, startTime, endTime, timeZoneSecond);
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemotePunchRecordVo.class));
    }

    @Override
    @PostMapping("/getListByImeiList")
    public JsonResult<List<RemotePunchRecordVo>> getListByImeiList(@RequestBody RemotePunchRecordListDto remotePunchRecordListDto) {
        List<PunchRecord> list = punchRecordService.getListByImeiList(remotePunchRecordListDto.getImeiList(),
                remotePunchRecordListDto.getStartTime(),
                remotePunchRecordListDto.getEndTime(),
                remotePunchRecordListDto.getTimeZoneSecond());
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemotePunchRecordVo.class));
    }

}
