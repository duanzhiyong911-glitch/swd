package com.swd.ljdw.multimedia.controller;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.multimedia.RemoteVoiceService;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.dto.VoiceDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceExistDto;
import com.swd.ljdw.multimedia.entity.dto.req.VoiceShareReqDto;
import com.swd.ljdw.multimedia.entity.po.VoicePo;
import com.swd.ljdw.multimedia.entity.pojo.VoiceShareVo;
import com.swd.ljdw.multimedia.service.VoiceService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.util.AliOSSUtil;
import com.swd.ljdw.multimedia.util.OutputUtil;
import com.swd.ljdw.multimedia.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 语音
 *
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "录音")
@RestController
@RequestMapping("/voice")
@Slf4j
public class VoiceController extends AbstractController implements RemoteVoiceService {
    @Autowired
    private VoiceService voiceService;
    @Autowired
    private CarService carService;

    @ApiOperation(value = "根据状态和时间查询录音", notes = "根据状态和时间查询录音")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆编号", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "state", value = "录音状态，0表示未读，1表示已读，null表示所有状态", dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "查询开始时间，格式为\"yyyy-MM-dd HH:mm:ss\"", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "查询结束时间，格式为\"yyyy-MM-dd HH:mm:ss\"", required = true, dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/getByRecTimeAndState", method = {RequestMethod.POST, RequestMethod.GET})
    public JsonResult<List<VoicePo>> getByRecTimeAndState(Long carId, Integer state, String startTime, String endTime) {

        User user = getUser();
        String lang = user.getLang();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);

        CarDto car = carService.getCarDtoByCarId(carId);
        if (car == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        List<VoicePo> voicePos = voiceService.getByRecTimeAndState(car.getImei(), startTime, endTime, state);
        return JsonResponseUtil.succ(voicePos);
    }

    @ApiOperation(value = "删除语音", notes = "根据语音id删除语音文件")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "voiceIds", value = "录音id，多个以英文逗号分隔", required = true)
    })
    @OperationLog(module = BusinessType.RECORD, action = OperationType.DELETE)
    @RequestMapping(value = "/del", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> del(String voiceIds) {
        Assert.hasLength(voiceIds, DetailedErrorType.PARAM_IS_NULL);
        String[] voiceIdArray = voiceIds.split(",");
        if (voiceIdArray.length == 0) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        for (String voiceId : voiceIdArray) {
            voiceService.del(voiceId);
        }
        return JsonResponseUtil.succ();
    }


    @ApiOperation("更新语音状态")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "voiceId", value = "录音id", required = true),
            @ApiImplicitParam(name = "state", value = "录音状态"),
    })
    @OperationLog(module = BusinessType.RECORD, action = OperationType.UPDATE)
    @RequestMapping(value = "/updateState", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> updateState(@RequestParam(value = "voiceId") String voiceId,
                                        @RequestParam(value = "state", required = false) Integer state) {
        Assert.notNull(voiceId, DetailedErrorType.PARAM_IS_NULL);
        if (state == null) {
            state = 1;
        }
        voiceService.updateState(voiceId, state);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("加载语音")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "voiceId", value = "语音id")
    })
    @RequestMapping(value = "/getVoice", method = {RequestMethod.GET, RequestMethod.POST})
    public void getVoice(String voiceId, HttpSession session, HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("audio/x-mpeg");
        response.setStatus(404);
        OutputStream out = response.getOutputStream();
        try {
            if (voiceId != null) {
                VoicePo voicePo = voiceService.getVoice(voiceId);
                if (voicePo != null) {
                    response.setStatus(200);
                    out.write(voicePo.getVoiceContent());
                }
                voicePo = null;
            }
        } catch (Exception e) {
            log.warn(e.getMessage());
        } finally {
            out.flush();
            out.close();
        }
    }

    /**
     * 此接口查询的是自动录音存在于哪些日期（此日期是相对于用户时区的）当中
     * 由于系统是以录音指令的下发时间（createTime）和结束时间（updateTime）为条件去查询tVoice表中的录音，
     * 故接口所需要查询的只是在这个区间当中哪些天有录音。
     *
     * @param voiceDto 查询录音Dto
     * @date 2022/02/10
     * @author LiuYadai
     */
    @ApiOperation("判断指定的时间区间内哪些天存在自动录音，返回这些日期和当天最早的录音id返回的日期对应用户的当前时区")
    @PostMapping("/exist")
    public JsonResult<List<VoiceExistDto>> queryExistVoiceDate(@RequestBody VoiceDto voiceDto) {
        TokenUser user = getTokenUser();
        // 未传时区信息
        Integer timeZoneSecond = user.getTimeZone();
        if (timeZoneSecond == null) {
            return JsonResponseUtil.fail(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }

        //参数校验
        if (Objects.isNull(voiceDto)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        if (Objects.isNull(voiceDto.getCarId())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        if (Objects.isNull(voiceDto.getStartTime()) || Objects.isNull(voiceDto.getEndTime())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }

        //获取存在录音的日期
        return JsonResponseUtil.succ(voiceService.getVoiceExistVoDays(voiceDto, timeZoneSecond));
    }

    /**
     * 分页查询自动录音历史数据<br/>
     * 入参：<br/>
     * 1. carId、startTime、endTime不可为空<br/>
     * 2. voiceId和queryDirection必须同时存在或者同时不存在<br/>
     * 3. voiceId和queryDirection皆为空时，默认查询startTime-endTime区间内最新的pageSize条数据<br/>
     * 4. queryDirection为0-查询voiceId对应的recTime以前的pageSize条数据<br/>
     * 5. queryDirection为1-查询voiceId对应的recTime以后的pageSize条数据<br/>
     * 6. queryDirection为2-特殊情况——查询voiceId对应的recTime以后的pageSize条数据（包含当前voiceId）<br/>
     * 7. 每页数量默认20条，前端可通过传入pageSize字段来修改<br/>
     *
     * @param voiceDto 查询录音Dto
     * @date 2022/02/10
     * @author LiuYadai
     */
    @ApiOperation("分页查询自动录音历史数据")
    @PostMapping("/auto/list")
    public JsonResult<List<VoicePo>> getAutoRecordListByCarId(@RequestBody VoiceDto voiceDto) {
        TokenUser user = getTokenUser();
        //参数校验
        if (Objects.isNull(voiceDto)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        if (Objects.isNull(voiceDto.getCarId())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        if (Objects.isNull(voiceDto.getStartTime()) || Objects.isNull(voiceDto.getEndTime())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        // voiceId和queryDirection必须同时存在或者同时不存在
        if (Objects.isNull(voiceDto.getVoiceId()) ^ Objects.isNull(voiceDto.getQueryDirection())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_CONFLICT);
        }

        //分页查询
        return JsonResponseUtil.succ(voiceService.queryVoiceListByVoiceDto(voiceDto));
    }

    @ApiOperation("根据车辆id分页查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆Id", required = true),
            @ApiImplicitParam(name = "state", value = "状态", required = false),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false),
            @ApiImplicitParam(name = "rowCount", value = "数量", required = false),
            @ApiImplicitParam(name = "pageNO", value = "分页", required = false)
    })
    @RequestMapping(value = "/queryPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<VoicePo>> getByCarIdPage(@RequestParam(value = "carId") Long carId,
                                                    @RequestParam(value = "state", required = false) Integer state,
                                                    @RequestParam(value = "startTime", required = false) String startTime,
                                                    @RequestParam(value = "endTime", required = false) String endTime,
                                                    @RequestParam(value = "rowCount", required = false) Integer rowCount,
                                                    @RequestParam(value = "pageNO", required = false) Integer pageNO) {
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);

        if (rowCount == null) {
            rowCount = 20;
        }
        if (pageNO == null) {
            pageNO = 1;
        }
        CarDto car = carService.getCarDtoByCarId(carId);
        if (car == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        List<VoicePo> voicePos = new ArrayList<>();

        //总数
        Integer count = voiceService.queryPageCount(car.getImei(), startTime, endTime, state);

        if (count > 0) {
            voicePos.addAll(voiceService.queryPage(car.getImei(), startTime, endTime, state, rowCount, pageNO));
        }

        Collections.reverse(voicePos);

        return JsonResponseUtil.succ(voicePos, count);
    }

    @Override
    public JsonResult<Void> delByImei(RemoteVoiceDto voiceDto) {
        if (CollectionUtils.isNotEmpty(voiceDto.getImeis())) {
            voiceService.delByImeis(voiceDto.getImeis());
        } else {
            voiceService.delByImei(voiceDto.getImei());
        }
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/updateDeleted")
    public JsonResult<Void> updateDeleted(@RequestParam Long carId, @RequestParam Integer deleted) {
        voiceService.updateDeleted(carId, deleted);
        return JsonResponseUtil.succ();
    }


    /**
     * consumer搬迁过来的
     */
    @RequestMapping("/saveVoiceUrl")
    public void testVoice(String voiceId, HttpSession session, HttpServletRequest request, HttpServletResponse response) {
        VoicePo voicePo = voiceService.getVoice(voiceId);
        // modify by hugc 2022-10-09 如果没有转换成mp3的，从oss中获取流重新转换
        if(StringUtil.isEmpty(voicePo.getUrl())){
            String ossUrl = voicePo.getOssUrl();
            InputStream input = AliOSSUtil.downloadFile(ossUrl);
            try {
                byte[] bytes = toByteArray(input);
                voicePo.setVoiceContent(bytes);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        // voiceService.gatewayVoiceInsert(voice);
        //ARM编码的录音文件特殊处理，剔除坏帧
        Voice voice = new Voice();
        BeanUtil.copyProperties(voicePo,voice);
        voiceService.handleAmrVideo(voice);

        voiceService.handleWavVideo(voice);

        voiceService.updateUrl(voice.getUrl(), voice.getVoiceId());

        OutputUtil.renderText(request, response, voice.getUrl());

    }

    private  byte[] toByteArray(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024*4];
        int n = 0;
        while (-1 != (n = input.read(buffer))) {
            output.write(buffer, 0, n);
        }
        return output.toByteArray();
    }

    @ApiOperation("分享录音")
    @PostMapping(value = "/voiceShare")
    public JsonResult<List<VoiceShareVo>> voiceShare(@RequestBody VoiceShareReqDto voiceShareDto) {
        TokenUser user = getTokenUser();
        List<VoiceShareVo> voiceShareVos = voiceService.voiceShare(voiceShareDto.getVoices());
        if(voiceShareVos == null){
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }else {
            return JsonResponseUtil.succ(voiceShareVos);
        }
    }
    /* 根据车辆id分页查询 */
    @ApiOperation("根据车辆id分页查询录音记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token校验", required = false),
            @ApiImplicitParam(name = "carId", value = "车辆Id", required = false),
            @ApiImplicitParam(name = "deletedState", value = "删除状态", required = false),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false),
            @ApiImplicitParam(name = "rowCount", value = "数量", required = false),
            @ApiImplicitParam(name = "pageNO", value = "分页", required = false)
    })
    @RequestMapping(value = "/queryPageByImei", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult queryPageByImei(String token,  Long carId, Integer deletedState, String startTime, String endTime, Integer rowCount, Integer pageNO) {
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);

        if (rowCount == null) {
            rowCount = 20;
        }
        if (pageNO == null) {
            pageNO = 1;
        }

        CarDto car = carService.getCarDtoByCarId(carId);
        if (car == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        List<VoicePo> voices = new ArrayList<>();

        /** 总数 */
        Integer count = voiceService.queryPageCount(car.getImei(), startTime, endTime, null, deletedState);

        if (count > 0) {
            List<VoicePo> voicesList = voiceService.queryPage(car.getImei(), startTime, endTime, null, rowCount, pageNO, deletedState);
            if (car.getMachineType().equals(MachineTypeID.TR11)) {
                voicesList.stream().forEach(voice -> {
                    String url = voice.getUrl();
                    String[] str = url.split("[/\\\\]");
                    String firstVoiceName = str[str.length - 1];
                    String[] voiceNameArr = firstVoiceName.split("_");
                    // 名称格式: 867696067327616_20240819_200300_1724069383461.flac
                    String voiceStartTime = null;
                    String sessionId = null;
                    if (voiceNameArr.length == 4){
                        voiceStartTime = voiceNameArr[1]+""+voiceNameArr[2];
                    }
                    if (voiceNameArr.length > 4) {
                        voiceStartTime = voiceNameArr[2]+""+voiceNameArr[3];
                        sessionId = voiceNameArr[4];
                    }
                    if (StringUtil.isNotBlank(voiceStartTime)){
                        // 定义输入和输出的日期格式
                        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                        // 解析输入日期字符串为 LocalDateTime 对象
                        LocalDateTime dateTime = LocalDateTime.parse(voiceStartTime, inputFormatter);
                        // 格式化为指定的输出格式
                        String voiceStartTimeFormat = dateTime.format(outputFormatter);
                        voice.setVoiceStartTime(voiceStartTimeFormat);
                        voice.setSessionId(sessionId);
                    }
                });
            }
            voices.addAll(voicesList);
        }

        JsonResult result = JsonResponseUtil.succ(voices);
        result.setTotal(count);

        return result;
    }
}