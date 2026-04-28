package com.swd.ljdw.multimedia.controller;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.multimedia.RemoteVoiceMessageService;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageReqDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.constant.VoiceConstant;
import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.entity.dto.req.VoiceMessageReqDto;
import com.swd.ljdw.multimedia.entity.dto.req.VoiceReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.VoiceOverviewResDto;
import com.swd.ljdw.multimedia.entity.po.VoiceMessagePo;
import com.swd.ljdw.multimedia.entity.po.VoicePo;
import com.swd.ljdw.multimedia.service.AuthService;
import com.swd.ljdw.multimedia.service.VoiceMessageRelevancyService;
import com.swd.ljdw.multimedia.service.VoiceMessageService;
import com.swd.ljdw.multimedia.service.VoiceService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.util.ListUtils;
import com.swd.ljdw.multimedia.util.QueryUtil;
import com.swd.ljdw.multimedia.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 录音指令记录
 *
 * @author: saiuna
 * @Date: 2020/11/18  18:05
 */
@Api(tags = "录音指令记录")
@RestController
@RequestMapping(RemoteVoiceMessageService.PATH)
public class VoiceMessageController extends AbstractController implements RemoteVoiceMessageService {

    private static final Logger log = LoggerFactory.getLogger(VoiceMessageController.class);
    @Autowired
    private VoiceService voiceService;
    @Autowired
    private VoiceMessageService voiceMessageService;

    @Autowired
    private VoiceMessageRelevancyService voiceMessageRelevancyService;

    @Autowired
    private CarService carService;

    @Autowired
    private AuthService authService;

    /**
     * 录音消息概览（未读消息数量和最新的消息）
     * @author: saiuna
     * @Date: 2020/11/24  9:37
     */
    @GetMapping("/overview")
    @ApiResponse(responseCode = "200",
            description = "data中的key是设备id（响应示例中的additionalProperties1）",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject("{\n" +
                                            "    \"ret\": 1,\n" +
                                            "    \"data\": {\n" +
                                            "        \"1796090923432542210\": {\n" +
                                            "            \"message\": {\n" +
                                            "                \"id\": 14585,\n" +
                                            "                \"fkId\": 1,\n" +
                                            "                \"carId\": 1796090923432542210,\n" +
                                            "                \"fkIdType\": 3,\n" +
                                            "                \"machineName\": \"W15L-E-638728\",\n" +
                                            "                \"msg\": \"Manual Recording\",\n" +
                                            "                \"msgType\": 4,\n" +
                                            "                \"sender\": 1,\n" +
                                            "                \"serNO\": \"df77f552-7886-45ad-952f-4b26e0af4411\",\n" +
                                            "                \"state\": 3,\n" +
                                            "                \"readFlag\": 0,\n" +
                                            "                \"createTime\": \"2024-06-13 06:56:59\",\n" +
                                            "                \"updateTime\": \"2024-06-13 06:57:53\",\n" +
                                            "                \"imei\": \"351969561900409\",\n" +
                                            "                \"voiceType\": 0\n" +
                                            "            },\n" +
                                            "            \"unReadCount\": 2\n" +
                                            "        }\n" +
                                            "    },\n" +
                                            "    \"success\": true\n" +
                                            "}"))
    )
    public JsonResult<Map<String, VoiceOverviewResDto>> overview() {
        TokenUser user = getTokenUser();
        Map<String, VoiceOverviewResDto> res = new HashMap<>();

        //获取分组的数据及未读数量
        List<VoiceMessagePo> messages = voiceMessageService.getGroupLastMessageWith(user);
        if(CollectionUtils.isEmpty(messages)){
            return JsonResponseUtil.succ(res);
        }

        List<List<VoiceMessagePo>> voiceMsgLists = ListUtils.subList(messages, 1000);
        VoiceMessageOverviewDto overview = new VoiceMessageOverviewDto();
        Set<Long> carIds;
        Set<String> imeis;
        Map<Long, String> carIdImeiMap = new HashMap<>();
        for (List<VoiceMessagePo> voiceMsgList : voiceMsgLists) {
            carIds = new HashSet<>();
            imeis = new HashSet<>();
            // 第一次遍历封装参数
            for (VoiceMessagePo voiceMessage : voiceMsgList) {
                carIds.add(voiceMessage.getCarId());
                imeis.add(voiceMessage.getImei());
                carIdImeiMap.put(voiceMessage.getCarId(), voiceMessage.getImei());
            }
            overview.setCarIds(new ArrayList<>(carIds));
            overview.setImeis(new ArrayList<>(imeis));
            List<VoiceCountDto> voiceCounts = voiceMessageService.getVoiceFileAndMessageUnReadCount(overview, carIdImeiMap);
            Map<String/* imei */, VoiceCountDto> voiceCountMap = voiceCounts.stream().collect(Collectors.toMap(VoiceCountDto::getImei, Function.identity(), (v1, v2) -> v1));

            // 第二次遍历设置总数
            for (VoiceMessagePo msg : voiceMsgList) {
                VoiceOverviewResDto voiceOverviewResDto = new VoiceOverviewResDto();
                voiceOverviewResDto.setMessage(msg);
                voiceOverviewResDto.setUnReadCount(voiceCountMap.get(msg.getImei()).getCount());
                res.put(msg.getCarId().toString(), voiceOverviewResDto);
            }

            carIdImeiMap.clear();
        }

        return JsonResponseUtil.succ(res);
    }


    /**
     * 全部已读
     * @author saiuna
     * @date 2022-7-27 15:19:19
     */
    @ApiOperation("录音消息全部已读")
    @GetMapping("/updateReadAll")
    @RequiresPermissions("activity:read")
    public JsonResult<Integer> updateReadAll(){
        TokenUser user = getTokenUser();
        Integer result=voiceMessageService.updateReadAll(user);
        if (result>=1){
            return JsonResponseUtil.succ(ResponseCode.SUCC);
        }else {
            return JsonResponseUtil.succ(ResponseCode.FAIL);
        }
    }
    /**
     * 录音列表删除
     */
    @ApiOperation(value = "删除录音消息", notes = "根据IMEI号删除录音消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imeis", value = "录音消息的IMEI号，多个用逗号隔开 123154,124549,1254….", required = true, dataType = "String", paramType = "form")
    })
    @PostMapping("/deleteByImei")
    @RequiresPermissions("activity:delete")
    public JsonResult<Integer> deleteByImei(@RequestParam String imeis) {
        TokenUser user = getTokenUser();
        if (StringUtil.isBlank(imeis)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        List<String> imeiArray = Arrays.asList(imeis.split(","));
        VoiceMessageRelevancyDto voiceMessageRelevancyDto =new VoiceMessageRelevancyDto();
        voiceMessageRelevancyDto.setImeiArray(imeiArray);
        voiceMessageRelevancyDto.setFkId(user.getUserId());
        voiceMessageRelevancyDto.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        Integer result=voiceMessageRelevancyService.deleteVoiceMessageRelevancy(voiceMessageRelevancyDto);
        if (result>=1){
            return JsonResponseUtil.succ(ResponseCode.SUCC);
        } else {
            return JsonResponseUtil.succ(ResponseCode.FAIL);
        }
    }

    @ApiOperation("获取录音记录的最初一条消息的时间")
    @ApiImplicitParam(name = "carId", value = "车辆id", required = true, dataType = "Long")
    @GetMapping("/first")
    public JsonResult<String> queryFirstTime(Long carId) {
        TokenUser user = getTokenUser();
        if (carId == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        String firstTime = voiceMessageService.getFirstTime(carId);
        firstTime = StringUtil.isNotBlank(firstTime) ? firstTime : DateTimeUtil.getUTCNowTime();
        return JsonResponseUtil.succ(firstTime);
    }


    /**
     * 查询设备（carId）近两个月哪些天存在录音数据（此日期是相对于用户时区的）
     * @param carId 设备id
     * @date 2022/01/17
     * @author Liuyadai
     */
    @GetMapping("/exist")
    @ApiImplicitParam(name = "carId", value = "设备id", required = true, dataType = "Long")
    public JsonResult<List<VoiceMsgExistVo>> queryExistVoiceDate(Long carId) {
        TokenUser user = getTokenUser();
        // carId判空
        if (Objects.isNull(carId)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        // 未传时区信息
        if (user.getTimeZone() == null) {
            return JsonResponseUtil.fail(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        // 权限判断
        authService.checkDeviceAuth(user, carId);

        // 获取用户的当前时间
        long userZoneMillisTime = DateTimeUtil.getMillisTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"), DateTimeUtil.getUTCNowTime()) + user.getTimeZone() * 1000;
        String userZoneTime = DateTimeUtil.DateTimeToString(new Date(userZoneMillisTime));
        // 获取近两个月的所有日期
        List<String> monthDaysList;
        try {
            // 获取dateTime所在月份的所有日期，格式为yyyy-MM-dd
            monthDaysList = DateTimeUtil.getMonthDaysByDateTime(userZoneTime);
            // 获取一个月前的UTC时间
            Calendar c = Calendar.getInstance();
            c.setTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(userZoneTime));
            c.add(Calendar.MONTH, -1);
            Date previousMonthTime = c.getTime();
            // 获取上一个月的所有日期
            monthDaysList.addAll(DateTimeUtil.getMonthDaysByDateTime(previousMonthTime));
            // 获取上上个月的所有日期
            c.add(Calendar.MONTH, -1);
            monthDaysList.addAll(DateTimeUtil.getMonthDaysByDateTime(c.getTime()));
        } catch (ParseException e) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
        }

        // 遍历所有日期，筛选出存在录音的日期
        List<VoiceMsgExistVo> existList = Collections.synchronizedList(new ArrayList<>());
        //Executors创建线程池new固定的10个线程
        ExecutorService taskExecutor  = Executors.newCachedThreadPool();
        final CountDownLatch latch = new CountDownLatch(monthDaysList.size());//用于判断所有的线程是否结束
        for (String perDay : monthDaysList) {
            // 将时间转化为用户当前登录的时区
            long startMillisecond = DateTimeUtil.getMillisTime(new SimpleDateFormat("yyyy-MM-dd"), perDay) - user.getTimeZone() * 1000;
            long endMillisecond = startMillisecond + 24 * 60 * 60 * 1000 - 1000;
            String startTime = DateTimeUtil.DateTimeToString(new Date(startMillisecond));
            String endTime = DateTimeUtil.DateTimeToString(new Date(endMillisecond));
            // 多线程执行
            Runnable run = () -> {
                try {
                    // 判断是否存在录音，时间区间左闭右闭，如果存在，返回当天存在的第一条录音指令
                    VoiceMessagePo voiceMessage = voiceMessageService.checkExistVoice(carId, startTime, endTime);
                    if (voiceMessage != null) {
                        // 获取voiceMessageId对应的下发指令的id
                        Long orderVoiceMessageId = voiceMessageService.getOrderVoiceMessageId(voiceMessage.getSerNO());
                        VoiceMsgExistVo voiceMsgExistVo = new VoiceMsgExistVo(perDay, orderVoiceMessageId);
                        existList.add(voiceMsgExistVo);
                    }
                }finally {
                    latch.countDown(); //每次调用CountDown()，计数减1
                }
            };
            taskExecutor.execute(run);//开启线程执行池中的任务
        }
        try {
            //等待所有线程执行完毕
            latch.await();//主程序执行到await()函数会阻塞等待线程的执行，直到计数为0
        } catch (InterruptedException e) {
            log.error("thread interrupted", e);
        }
        taskExecutor.shutdown();//关闭线程池

        return JsonResponseUtil.succ(existList);
    }

    /**
     * 分页查询历史录音指令数据
     * 入参：
     *      1. carId必须存在；
     *      2. queryDirection为0时，查询voiceMessageId以前的pageSize条数据
     *      3. queryDirection为1时，查询voiceMessageId以后的pageSize条数据
     *      4. queryDirection为2时，特殊情况——查询voiceMessageId以后的pageSize条数据（包含当前voiceMessageId）
     *      5. voiceMessageId和queryDirection皆为null时，查询最新的pageSize条数据
     *      6. 每页数量默认20条，前端可通过传入pageSize字段来修改
     * @param voiceMessageDto 入参
     * @date 2022/02/10
     * @author LiuYadai
     * @return 历史录音指令列表
     */
    @ApiOperation("分页查询历史录音消息数据")
    @PostMapping("/history/list")
    public JsonResult<List<VoiceMsgDto>> queryListByTimeOrId(@RequestBody com.swd.ljdw.multimedia.entity.dto.VoiceMessageDto voiceMessageDto) {
        TokenUser user = getTokenUser();
        /* 参数校验 */
        if (Objects.isNull(voiceMessageDto)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        Long carId = voiceMessageDto.getCarId();
        // 校验carId
        if (Objects.isNull(carId)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        // 录音指令id和查询方向queryDirection
        // voiceMessageId和queryDirection必须同时存在或者同时不存在
        if (Objects.isNull(voiceMessageDto.getVoiceMessageId()) ^ Objects.isNull(voiceMessageDto.getQueryDirection())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_CONFLICT);
        }

        /* 权限判断 */
        authService.checkDeviceAuth(user, carId);

        /* 查询历史录音指令 */
        List<VoiceMessagePo> voiceMessageList = voiceMessageService.getListByVoiceMessageDto(voiceMessageDto);

        if (CollectionUtils.isEmpty(voiceMessageList)) {
            return JsonResponseUtil.succ();
        }

        /* 处理voiceMessageList，将其装换为voiceMsgVoList */
        List<VoiceMsgDto> voiceMsgVoList = voiceMessageService.packageVoiceMsgVoListByVoiceMsgList(voiceMessageList);

        return JsonResponseUtil.succ(voiceMsgVoList);
    }

    @ApiOperation(value = "获取录音消息记录", notes = "根据车辆编号获取录音消息记录")
    @ApiImplicitParam(name = "params", value = "params")
    @GetMapping("/list")
    public JsonResult queryList(@RequestParam Map<String, Object> params) {
        User user = getUser();
        String carId = (String) params.get(QueryConstant.CAR_ID);
        if (StringUtil.isBlank(carId)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        params = QueryUtil.getPage(params, null, false);

        /** 权限判断 */
        authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, Long.parseLong(carId));

        List<VoiceMessagePo> messages = voiceMessageService.getListByMap(params);
        List<VoiceMsgDto> voiceMsgVoList = new ArrayList<>(messages.size() + 1);

        for (VoiceMessagePo msg : messages) {

            Integer msgType = msg.getMsgType();
            if (msgType == VoiceConstant.ExpireMsgTypeEnum.EXECUTE_ANSWER.getCode()) {
                continue;
            }

            VoiceMsgDto voiceMsgVo = new VoiceMsgDto();
            BeanUtils.copyProperties(msg, voiceMsgVo);

            //first: order content Or fail
            if (msgType == VoiceConstant.ExpireMsgTypeEnum.ORDERY_CONTENT.getCode() || voiceMsgVo.getState() == VoiceConstant.StateEnum.FAIL.getCode()) {
                voiceMsgVoList.add(voiceMsgVo);
                continue;
            }

            //second:  voice file msg
            if (msgType == VoiceConstant.ExpireMsgTypeEnum.VOICE_FILE.getCode() || msgType == VoiceConstant.ExpireMsgTypeEnum.DELAY_NO_MORE.getCode()) {
                //default 50
                VoiceReqDto voiceReq = new VoiceReqDto();
                if (msg.getVoiceType() == VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode()) {
                    voiceReq.setPageSize(3);
                } else {
                    //手动录音都展示出来
                    voiceReq.setPageSize(20);
                }
                voiceReq.setImei(msg.getImei());
                voiceReq.setStartDate(msg.getCreateTime());
                voiceReq.setEndDate(msg.getUpdateTime());
                Integer autoCount = voiceService.getBaseVoiceByMapCount(voiceReq);
                List<VoicePo> voiceList = new ArrayList<>(autoCount + 1);

                if (autoCount > 0) {
                    voiceList = voiceService.getTopByByMap(voiceReq);
                }else if (StringUtil.isNotBlank(msg.getVoiceId())){
                    VoicePo voice = voiceService.getBaseVoiceById(msg.getVoiceId());
                    if (voice != null) {
                        voiceList.add(voice);
                        autoCount = 1;
                    }
                }

                voiceMsgVo.setVoices(voiceList);
                voiceMsgVo.setVoiceCount(autoCount);
                voiceMsgVoList.add(voiceMsgVo);
                continue;
            }

            // 非自动录音的指令记录
            voiceMsgVoList.add(voiceMsgVo);
        }
        return JsonResponseUtil.succ(voiceMsgVoList);
    }

    /**
     * 更新为已读
     * @author: saiuna
     * @Date: 2020/11/23  14:49
     */
    @ApiOperation("更新消息为已读")
    @ApiImplicitParam(name = "carId", value = "车辆编号", required = true)
    @PostMapping("/update/read")
    public JsonResult<Void> updateRead(Long carId) {
        TokenUser user = getTokenUser();
        if (carId== null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }

        try {
            authService.checkDeviceAuth(user, carId);
        } catch (Exception e) {
            return JsonResponseUtil.succ();
        }
        String imei = carService.getCarDtoByCarId(carId).getImei();
        voiceService.updateReadAll(Collections.singletonList(imei));
        voiceMessageService.updateReadByCarId(carId, user.getUserId(), FkIdType.fromUserType(user.getUserType()));
        return JsonResponseUtil.succ();
    }

    /**
     * 只包含录音消息，录音文件额外接口删除
     * @author: saiuna
     * @Date: 2020/11/23  14:53
     */
    @ApiOperation("删除录音消息")
    @PostMapping("/del")
    @OperationLog(module = BusinessType.RECORD, action = OperationType.DELETE)
    public JsonResult<Void> delete(@RequestBody VoiceMessageReqDto messageReq) {
        TokenUser user = getTokenUser();
        String lang = user.getLang();
        if (messageReq.getCarId() == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        authService.checkDeviceAuth(user, messageReq.getCarId());

        if (CollectionUtils.isNotEmpty(messageReq.getMessageIds())) {
            Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(messageReq), HashMap.class);
            voiceMessageService.deleteBatch(map);
        }

        if (CollectionUtils.isNotEmpty(messageReq.getVoiceIds())) {
            voiceService.deleteBatch(messageReq.getVoiceIds());
        }
        return JsonResponseUtil.succ();
    }


    /**
     * 删除所有消息，包括录音
     * @author: saiuna
     * @Date: 2020/11/23  14:53
     */
    @ApiOperation(value = "删除所有消息", notes = "删除所有消息，包括录音")
    @ApiImplicitParam(name = "imeis", value = "IMEI号列表", required = true, dataType = "List<String>")
    @PutMapping("/unlock")
    public JsonResult unLockByImeis(@RequestBody  List<String> imeis) {
        if (CollectionUtils.isEmpty(imeis)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        boolean a = UserConstant.ADMIN_PARENT_ID.equals(getUser().getParentId());
        if (a) {
            for (String imei : imeis) {
                voiceMessageService.unLockDevice(imei);
            }
        } else {
            return JsonResponseUtil.fail(DetailedErrorType.NO_DATA_PERMISSION);
        }
        return JsonResponseUtil.succ();
    }


    /**
     * 删除所有消息，包括录音
     * @author: saiuna
     * @Date: 2020/11/23  14:53
     */
    @ApiOperation(value = "删除所有消息，包括录音", notes = "删除所有消息，包括录音")
    @ApiImplicitParam(name = "carId", value = "车辆编号", required = true, dataType = "Long", paramType = "query")
    @PostMapping("/del/all")
    @OperationLog(module = BusinessType.RECORD, action = OperationType.DELETE)
    public JsonResult deleteAll(Long carId) {
        User user = getUser();
        if (carId== null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carId);

        VoiceMessageReqDto messageReq = new VoiceMessageReqDto();
        messageReq.setUserId(user.getUserId());
        messageReq.setUserType(user.getUserType());
        messageReq.setLang(user.getLang());
        messageReq.setCarId(carId);
        Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(messageReq), HashMap.class);
        voiceMessageService.deleteByCarId(map);

        CarDto car = carService.getCarDtoByCarId(messageReq.getCarId());
        if (car != null) {
            voiceService.delByImei(car.getImei());
        }
        return JsonResponseUtil.succ();
    }


    @Override
    public JsonResult<Void> deleteByCarIdIsNotUserId(RemoteVoiceMessageReqDto remoteVoiceMessageReqDto) {
        voiceMessageService.deleteByCarIdIsNotUserId(remoteVoiceMessageReqDto.getCarIds());
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<RemoteVoiceMessageDto> getLastTimeAutoRecordByCarId(RemoteVoiceMessageReqDto remoteVoiceMessageReqDto) {
        RemoteVoiceMessageDto lastTimeAutoRecordByCarId = voiceMessageService.getLastTimeAutoRecordByCarId(remoteVoiceMessageReqDto.getCarId());
        return JsonResponseUtil.succ(lastTimeAutoRecordByCarId);
    }

    @Override
    public JsonResult<RemoteVoiceMessageDto> getLastTimeManualRecordByCarId(RemoteVoiceMessageReqDto remoteVoiceMessageReqDto) {
        RemoteVoiceMessageDto lastTimeManualRecordByCarId = voiceMessageService.getLastTimeManualRecordByCarId(remoteVoiceMessageReqDto.getCarId());
        return JsonResponseUtil.succ(lastTimeManualRecordByCarId);
    }

    @Override
    public JsonResult<Void> syncUpdateById(RemoteVoiceMessageDto remoteVoiceMessageDto) {
        voiceMessageService.syncUpdateById(remoteVoiceMessageDto);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> updateById(RemoteVoiceMessageDto remoteVoiceMessageDto) {
        voiceMessageService.updateById(remoteVoiceMessageDto);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> saveIndependent(RemoteVoiceMessageDto remoteVoiceMessageDto) {
        voiceMessageService.saveIndependent(remoteVoiceMessageDto);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<RemoteVoiceMessageDto> getVoiceRecordResultByMap(String serNo) {
        Map<String, Object> map = new HashMap<>();
        map.put("msgType", VoiceConstant.ExpireMsgTypeEnum.EXECUTE_ANSWER.getCode());
        map.put("serNo", serNo);
        VoiceMessagePo voiceMessagePo = voiceMessageService.getVoiceReordResultByMap(map);
        RemoteVoiceMessageDto remoteVoiceMessageDto = new RemoteVoiceMessageDto();
        BeanUtils.copyProperties(voiceMessagePo, remoteVoiceMessageDto);
        return JsonResponseUtil.succ(remoteVoiceMessageDto);
    }

    @Override
    public JsonResult<RemoteVoiceMessageDto> getLastMessage(String imei, Integer msgType) {
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("msgType", msgType);
        paramsMap.put("imei",imei);
        VoiceMessagePo voiceMessagePo = voiceMessageService.getLastMessage(paramsMap);
        RemoteVoiceMessageDto remoteVoiceMessageDto = new RemoteVoiceMessageDto();
        BeanUtils.copyProperties(voiceMessagePo, remoteVoiceMessageDto);
        return JsonResponseUtil.succ(remoteVoiceMessageDto);
    }

    @Override
    public Integer updateVoiceMessageByMap(Integer msgType, String serNo, Integer state) {
        HashMap<String, Object> params = new HashMap<>();
        params.put("msgType",VoiceConstant.ExpireMsgTypeEnum.VOICE_FILE.getCode());
        params.put("serNo", serNo);
        params.put("state", state);
        return  voiceMessageService.updateVoiceMessageByMap(params);
    }


}