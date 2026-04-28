package com.swd.ljdw.multimedia.controller;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.constant.VoiceConstant;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceExistDto;
import com.swd.ljdw.multimedia.entity.po.VoicePo;
import com.swd.ljdw.multimedia.entity.pojo.*;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.ToClientVoiceService;
import com.swd.ljdw.multimedia.service.VoiceService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @Description C端APP-录音
 * @Author ldy
 * @Since 2022/11/15 10:34
 */
@Api(tags = "C端APP-录音")
@RestController
@RequestMapping("/toClient/voice")
public class ToClientVoiceController extends AbstractController {


    @Autowired
    private VoiceService voiceService;

    @Autowired
    private ToClientVoiceService toClientVoiceService;

//    @Autowired
//    private ToClientFunctionService toClientFunctionService;

    @Autowired
    private CarService carService;

//    @Autowired
//    private ToClientInstructionService toClientInstructionService;

    @Autowired
    private RedisService redisService;

    @ApiOperation("获取录音列表（仅录音文件）")
    @PostMapping(value = "/getVoiceList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ToClientVoiceVo>> getAutoRecordListByCarId(@RequestBody ToClientVoiceDto toClientVoiceDto) {
        ToClientUser user = getToClientUser();

        /* 参数校验 */
        if (toClientVoiceDto == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        Long carId = toClientVoiceDto.getCarId();
        if (carId == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        String startTime = toClientVoiceDto.getStartTime();
        String endTime = toClientVoiceDto.getEndTime();
        if (startTime == null || endTime == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        String voiceId = toClientVoiceDto.getVoiceId();
        Integer queryDirection = toClientVoiceDto.getQueryDirection();
        // voiceId和queryDirection必须同时存在或者同时不存在
        if ((voiceId == null && queryDirection != null)
                || (voiceId != null && queryDirection == null)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_CONFLICT);
        }
        List<VoicePo> voiceList = new ArrayList<>();
        Boolean needQueryDB = Boolean.FALSE;
        // 紧急优化处理：传这种固定时间格式的才认为需要去查db
        if (startTime.contains("16:00:00") && endTime.contains("15:59:59")) {
            needQueryDB = Boolean.TRUE;
        } else if (Objects.equals(toClientVoiceDto.getAsc(), Boolean.TRUE)) {
            needQueryDB = Boolean.TRUE;
        } else if (Objects.nonNull(voiceId)) {
            CarDto car = carService.getCarDtoByCarId(carId);
            if (Objects.isNull(car)) {
                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
            }
            Integer voiceQuality = Objects.isNull(toClientVoiceDto.getVoiceQuality()) ? VoiceConstant.GENERAL_QUALITY_VOICE : toClientVoiceDto.getVoiceQuality();
            int pageSize = Objects.isNull(toClientVoiceDto.getPageSize()) ? 20 : toClientVoiceDto.getPageSize();
            List<String> redisList = redisService.getVoiceList(RedisConstant.VOICE_LIST + car.getImei());
            if (CollUtil.isEmpty(redisList)) {
                needQueryDB = Boolean.TRUE;
            } else {
                int index = 0;
                int arrayLength = redisList.size() - 1;
                for (int i = 0; i <= arrayLength; i++) {
                    String redisString = redisList.get(i);
                    VoicePo voice = JSON.parseObject(redisString, VoicePo.class);
                    if (Objects.equals(voice.getVoiceId(), voiceId)) {
                        index = i;
                    }
                    voiceList.add(voice);
                }
                VoicePo lastVoice = voiceList.get(arrayLength);
                // 如果索引位为0，则认为滚动分页查询已经超过所缓存list的长度，则修改endTime为list的最后一条数据的时间去查DB
                if (index == 0) {
                    toClientVoiceDto.setEndTime(lastVoice.getRecTime());
                    needQueryDB = Boolean.TRUE;
                } else {
                    int subStartIndex = index + 1;
                    int subEndIndex = Math.min(index + pageSize + 1, redisList.size());
                    voiceList = voiceList.subList(subStartIndex, subEndIndex);
                    for (VoicePo voice : voiceList) {
                        Integer deleted = voice.getDeleted();
                        Integer duration = voice.getDuration();
                        Integer redisVoiceQuality = voice.getVoiceQuality();
                        if (!Objects.equals(deleted, 0)
                                || !Objects.equals(redisVoiceQuality, voiceQuality)
                                || Objects.isNull(duration)) {
                            continue;
                        }
                        BigDecimal bd = new BigDecimal( duration / 1000F);
                        duration = bd.setScale(0, BigDecimal.ROUND_HALF_UP).intValue();
                        voice.setDuration(duration);
                    }
                    if (CollUtil.isEmpty(voiceList)) {
                        toClientVoiceDto.setEndTime(lastVoice.getRecTime());
                        needQueryDB = Boolean.TRUE;
                    } else if (voiceList.size() < 20) {
                        // 当缓存不足20时，查DB补充到20
                        VoicePo lastRedisPageVoice = voiceList.get(voiceList.size() - 1);
                        VoiceDto voiceDto = BeanUtil.copyToEntity(toClientVoiceDto, VoiceDto.class);
                        voiceDto.setEndTime(lastRedisPageVoice.getRecTime());
                        voiceDto.setDeleted(0);
                        voiceDto.setPageSize(20 - voiceList.size());
                        List<VoicePo> supplyVoiceList = voiceService.queryVoiceListByVoiceDto(voiceDto);
                        if (CollUtil.isNotEmpty(supplyVoiceList)) {
                            voiceList.addAll(supplyVoiceList);
                        }
                    }
                }
            }
        } else {
            CarDto car = carService.getCarDtoByCarId(carId);
            if (Objects.isNull(car)) {
                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
            }
            Integer voiceQuality = Objects.isNull(toClientVoiceDto.getVoiceQuality()) ? VoiceConstant.GENERAL_QUALITY_VOICE : toClientVoiceDto.getVoiceQuality();
            int pageSize = Objects.isNull(toClientVoiceDto.getPageSize()) ? 20 : toClientVoiceDto.getPageSize();
            List<String> redisList = redisService.lRangeVoice(RedisConstant.VOICE_LIST + car.getImei(), 0, pageSize - 1);
            if (CollUtil.isEmpty(redisList)) {
                needQueryDB = Boolean.TRUE;
            } else {
                for (String redisString : redisList) {
                    VoicePo voice = JSON.parseObject(redisString, VoicePo.class);
                    Integer deleted = voice.getDeleted();
                    Integer duration = voice.getDuration();
                    Integer redisVoiceQuality = voice.getVoiceQuality();
                    if (!Objects.equals(deleted, 0)
                            || !Objects.equals(redisVoiceQuality, voiceQuality)
                            || Objects.isNull(duration)) {
                        continue;
                    }
                    BigDecimal bd = new BigDecimal( duration / 1000F);
                    duration = bd.setScale(0, BigDecimal.ROUND_HALF_UP).intValue();
                    voice.setDuration(duration);
                    voiceList.add(voice);
                }
                if (CollUtil.isEmpty(voiceList)) {
                    needQueryDB = Boolean.TRUE;
                } else if (voiceList.size() < 20) {
                    // 当缓存不足20时，查DB补充到20
                    VoicePo lastRedisPageVoice = voiceList.get(voiceList.size() - 1);
                    VoiceDto voiceDto = BeanUtil.copyToEntity(toClientVoiceDto, VoiceDto.class);
                    voiceDto.setVoiceId(lastRedisPageVoice.getVoiceId());
                    voiceDto.setQueryDirection(0);
                    voiceDto.setDeleted(0);
                    voiceDto.setPageSize(20 - voiceList.size());
                    List<VoicePo> supplyVoiceList = voiceService.queryVoiceListByVoiceDto(voiceDto);
                    if (CollUtil.isNotEmpty(supplyVoiceList)) {
                        voiceList.addAll(supplyVoiceList);
                    }
                }
            }
        }
        if (needQueryDB) {
            VoiceDto voiceDto = BeanUtil.copyToEntity(toClientVoiceDto, VoiceDto.class);
            voiceDto.setDeleted(0);
            voiceList = voiceService.queryVoiceListByVoiceDto(voiceDto);
        }
        return JsonResponseUtil.succ(BeanUtil.copyToList(voiceList, ToClientVoiceVo.class));
    }


    /**
     *
     * 获取智能录音状态
     *
     * */
    @ApiOperation("获取录音状态")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "long"),
            @ApiImplicitParam(name = "voiceQuality", value = "录音品质：0.普通录音 1.高清录音", dataType = "Integer")
    })
    @GetMapping("/getVoiceStatus")
    public JsonResult<ToClientOrderLogVo> getVoiceStatus(Long carId, Integer voiceQuality) {
        ToClientUser user = getToClientUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        ToClientOrderLogVo log = toClientVoiceService.getVoiceStatus(carId, voiceQuality, 2);
        return JsonResponseUtil.succ(log);

    }



    @ApiOperation("下发录音指令）")
    @PostMapping(value = "/voiceControl", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ToClientVoiceControlVo> voiceControl(@RequestBody ToClientRemoteControlDto remoteControl) {
        ToClientUser user = getToClientUser();
        String lang = user.getLang();
        Assert.notNull(remoteControl.getVoiceType(), DetailedErrorType.PARAM_VALUE_ERROR);
        Assert.notNull(remoteControl.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(remoteControl.getParamName(), DetailedErrorType.PARAM_IS_NULL);
//		Assert.notNull(remoteControl.getControlType(), DetailedErrorType.PARAM_IS_NULL);

        /**判断用户是否有操作的权限*/
        // todo 权限校验
//        authToClientUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, remoteControl.getCarId());

        //指令类型 当前分为（0 手动录音， 1: 开启自动录音， 2： 关闭自动录音）
        if (remoteControl.getVoiceType() > 2 || remoteControl.getVoiceType() < 0) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        //07.12特殊处理，特殊的指令名称将更换
        if ("SODALM,ON,0,3,2,%@#".equals(remoteControl.getParamName())) {
            remoteControl.setParamName("SODALM,ON,0,3,2,30#");
        }

        /**设置发送指令用户信息*/
        remoteControl.setUserType(user.getUserType());
        remoteControl.setUserId(user.getUserId());
        remoteControl.setLang(user.getLang());
        //3 录音指令
        remoteControl.setControlType(3);
        String serNO=toClientVoiceService.voiceControl(remoteControl);
        ToClientVoiceControlVo toClientVoiceControlVo=new ToClientVoiceControlVo();
        toClientVoiceControlVo.setSerNO(serNO);
        return JsonResponseUtil.succ(toClientVoiceControlVo);
    }



    @ApiOperation("获取存在录音的时间")
    @PostMapping(value = "/getTimeWithVoice", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ToClientVoiceExistVo>> queryExistVoiceDate(@RequestBody ToClientVoiceDto voiceDto) {
        // 获取当前登录用户
        ToClientUser user = getToClientUser();
        /* 参数校验 */
        if (voiceDto == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        Long carId = voiceDto.getCarId();
        String startTime = voiceDto.getStartTime();
        String endTime = voiceDto.getEndTime();
        if (carId == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        if (startTime == null || endTime == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        // 未传时区信息
        Integer timeZoneSecond = user.getTimeZoneSecond();
        if (timeZoneSecond == null) {
            return JsonResponseUtil.fail(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }

        /* 获取存在录音的日期 */
        List<VoiceExistDto> existList = voiceService.getVoiceExistVoDays(BeanUtil.copyToEntity(voiceDto, VoiceDto.class), timeZoneSecond);
        return JsonResponseUtil.succ(BeanUtil.copyToList(existList, ToClientVoiceExistVo.class));
    }



    @ApiOperation("删除语音")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "voiceIds", value = "录音id数组", dataType = "String")})
    @PostMapping(value = "/delVoice", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult del(@RequestBody ToClientVoiceDelDto toClientVoiceDelDto) {
        ToClientUser user = getToClientUser();
        Assert.notNull(toClientVoiceDelDto, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(toClientVoiceDelDto.getVoiceIds(), DetailedErrorType.PARAM_IS_NULL);

        toClientVoiceService.del(user, toClientVoiceDelDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新语音状态")
    @PostMapping("/updateStateRead")
    public JsonResult updateStateRead(@RequestBody ToClientVoiceStateDto voiceStateDto) {
        String voiceId = voiceStateDto.getVoiceId();
        Integer state = voiceStateDto.getState() == null ? 1 : voiceStateDto.getState();

        Assert.notNull(voiceId, DetailedErrorType.PARAM_IS_NULL);
        voiceService.updateState(voiceId, state);
        // 更新录音列表缓存状态
        toClientVoiceService.updateVoiceRedisState(voiceId, state);

        return JsonResponseUtil.succ();
    }

    @ApiOperation("删除所有语音")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", required = true),
            @ApiImplicitParam(name = "voiceQuality", value = "录音品质：0普通录音，1高清录音", dataType = "Integer", required = true)
    })
    @PostMapping("/delAll")
    public JsonResult<Integer> delAll(@RequestBody ToClientVoiceDto toClientVoiceDto) {
        ToClientUser tokenUser = getToClientUser();
        Long carId = toClientVoiceDto.getCarId();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(toClientVoiceDto.getVoiceQuality(), DetailedErrorType.PARAM_IS_NULL);
        //鉴权
        // todo 权限校验
//        authToClientUserOperaCar(tokenUser.getUserType(), tokenUser.getUserId(), UserConstant.ACCOUNT_CAR, carId);

        toClientVoiceService.delAll(tokenUser, toClientVoiceDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("回收站录音列表")
    @PostMapping(value = "/getDeletedVoiceList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ClientVoiceDeletedVo>> getDeletedVoiceList(@RequestBody ClientVoiceDeletedDto clientVoiceDeletedDto) {
        ToClientUser toClientUser = getToClientUser();
        if (Objects.isNull(clientVoiceDeletedDto.getCarId()) && Objects.isNull(clientVoiceDeletedDto.getImei())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        return JsonResponseUtil.succ(toClientVoiceService.getDeletedVoiceList(clientVoiceDeletedDto));
    }
    @ApiOperation("分享录音")
    @PostMapping(value = "/voiceShare")
    public JsonResult<List<VoiceShareVo>> voiceShare(@RequestBody ClientVoiceShareDto clientVoiceShareDto) {
        ToClientUser toClientUser = getToClientUser();
        List<VoiceShareVo> voiceShareVos = toClientVoiceService.voiceShare(clientVoiceShareDto.getVoices());
        if(voiceShareVos == null ){
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return JsonResponseUtil.succ(voiceShareVos);
    }
}
