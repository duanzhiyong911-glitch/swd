package com.swd.ljdw.device.controller;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.device.RemoteLabelService;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.RemotePositionHistoryVO;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.req.LabelLinkedHisDto;
import com.swd.ljdw.device.entity.dto.req.SubTagDataDto;
import com.swd.ljdw.device.entity.dto.req.TempHumidStatisticsDto;
import com.swd.ljdw.device.entity.pojo.label.Label;
import com.swd.ljdw.device.entity.pojo.label.LabelDto;
import com.swd.ljdw.device.entity.pojo.label.LabelLink;
import com.swd.ljdw.device.entity.pojo.vo.label.*;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.service.CarFuntionService;
import com.swd.ljdw.device.util.BeanUtil;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description LabelController
 * @Author wangyi
 * @Date 2024-07-29
 */
@RestController
@Slf4j
@Api(tags = "子标签管理")
@RequestMapping(RemoteLabelService.PATH)
public class LabelController extends AbstractController implements RemoteLabelService {

    @Autowired
    private AuthService authService;
    @Autowired
    private LabelService labelService;
    @Autowired
    private LabelLinkService labelLinkService;
    @Autowired
    private CarService carService;
    @Autowired
    private RemotePositionService remotePositionService;
    @Autowired
    private CarFuntionService carFunctionService;
    @Autowired
    private UserService userService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

//    private LabelAlarmSwitchService labelAlarmSwitchService;
//
    @Autowired
    private LabelLinkedHistoryService labelLinkedHistoryService;
//
//    private PositionController positionController;
//
    @Autowired
    private LabelPointHistoryService labelPointHistoryService;
//
//    private TemperatureHumidityAlarmService temperatureHumidityAlarmService;

    @ApiOperation(value = "查询当前平台子标签信息")
    @ApiImplicitParam(name = "carId", value = "设备id", dataType = "Long", required = true)
    @GetMapping("/getLabelMsgByCarId")
    @FunctionVersionCheck(functionId = 1068L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<LabelMsgVo> getLabelMsgByCarId(@RequestParam("carId") Long carId) {
        TokenUser user = getTokenUser();
        // 校验用户是否有操作的权限
        authService.checkDeviceAuth(user, carId);
        CarDto car = carService.getByCarId(carId);
        Assert.notNull(car, DetailedErrorType.DATA_NOT_EXISTS);
        // 查询设备连接子标签的信息
        List<Label> labels = labelLinkService.getByCarId(car);
        // 获取主设备和子标签最新温湿度信息
        return JsonResponseUtil.succ(labelService.getNewestLabelMsg(car, labels));
    }


    @ApiOperation(value = "修改子标签昵称")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "labelId", value = "标签表主键id", required = true, dataType = "List"),
            @ApiImplicitParam(name = "tagName", value = "标签昵称", required = true, dataType = "List"),
    })
    @PutMapping("/updateTag")
    public JsonResult<Object> updateTag(Long labelId, String tagName) {
        if (labelId == null || StringUtils.isBlank(tagName)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (tagName.length() > 10) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        Label label = labelService.getById(labelId);
        if (label == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        label.setTagName(tagName);
        labelService.updateById(label);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "查阅绑定记录")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "设备id", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "labelId", value = "子标签数据库id", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "targetEntId", value = "目标用户id（不传则默认当前用户）", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "status", value = "关联状态（0，已取消；1，关联中）不传则全部", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "startTime", value = "关联开始时间UTC0", required = false, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "关联结束时间UTC0", required = false, dataType = "String"),
            @ApiImplicitParam(name = "pageIndex", value = "页码（默认为1）", required = false, dataType = "Integer", defaultValue = "1"),
            @ApiImplicitParam(name = "pageSize", value = "行数（默认为20）", required = false, dataType = "Integer", defaultValue = "20"),
    })
    @PostMapping("/getLabelLinkedHis")
    public JsonResult<List<LabelLinkedHisVo>> getLabelLinkedHis(@RequestBody LabelLinkedHisDto labelLinkedHisDto) {
        TokenUser user = getTokenUser();
//        Long targetEntId = Objects.isNull(labelLinkedHisDto.getTargetEntId())?user.getEntId():labelLinkedHisDto.getTargetEntId();
        List<Long> carIds = getCarIds(user,  labelLinkedHisDto.getTargetEntId() ,labelLinkedHisDto.getCarId(), null);
        // 初始化参数
        Integer pageNo = labelLinkedHisDto.getPageIndex();
        labelLinkedHisDto.setPageIndex(pageNo == null || pageNo <= 1 ? 1 : pageNo);
        Integer rowCount = labelLinkedHisDto.getPageSize();
        labelLinkedHisDto.setPageSize(rowCount == null || rowCount <= 0 ? 20 : rowCount);
        Integer status = labelLinkedHisDto.getStatus();
        if (status != null && status != 0 && status != 1) {
            labelLinkedHisDto.setStatus(null);
        }
        if (Objects.nonNull(labelLinkedHisDto.getStartTime()) && Objects.nonNull(labelLinkedHisDto.getEndTime())) {
            int duration = DateTimeUtil.getMonths(labelLinkedHisDto.getStartTime(), labelLinkedHisDto.getEndTime());
            if (duration > 3 || duration < 0) {
                // 时间跨度大于3个月 或 时间跨度小于0 或 结束时间大于当前时间
                throw new BaseException("10078", "90012", "时间跨度错误", null);
            }
        }
        // 分页查询
        return CollectionUtils.isEmpty(carIds)?
                JsonResponseUtil.succ(null, 0, labelLinkedHisDto.getPageIndex(), labelLinkedHisDto.getPageSize()):
                labelLinkedHistoryService.getPage(labelLinkedHisDto, carIds);
    }

    @ApiOperation(value = "查询子标签清单(统计表下拉菜单)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "targetUserId", value = "目标用户id", required = false, dataType = "Long"),
    })
    @GetMapping("/listLabelByUserId")
    // @FunctionVersionCheck(functionId = 1068L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<List<Label>> getByUserId(Long targetUserId, Long carId) {
        TokenUser user = getTokenUser();
        Long targetEntId = Objects.isNull(targetUserId) ? user.getEntId() : targetUserId;
        List<Long> carIds = this.getCarIds(user, targetEntId ,carId, null);
        return JsonResponseUtil.succ(labelService.getByCarIds(carIds));
    }

   @ApiOperation(value = "查询温湿度统计")
   @ApiImplicitParams({
           @ApiImplicitParam(name = "deviceId", value = "设备id", required = true, dataType = "Long"),
           @ApiImplicitParam(name = "deviceType", value = "设备类型（0，主设备；1，子标签）默认0", required = true, dataType = "Integer"),
           @ApiImplicitParam(name = "startTime", value = "开始时间UTC0", required = true, dataType = "String"),
           @ApiImplicitParam(name = "endTime", value = "结束时间UTC0", required = true, dataType = "String"),
           @ApiImplicitParam(name = "mapType", value = "地图编号（默认1）", required = false, dataType = "Integer"),
           @ApiImplicitParam(name = "filter", value = "是否过滤轨迹飘逸（默认false）", required = false, dataType = "boolean"),
           @ApiImplicitParam(name = "interval", value = "时间间隔（s）", required = false, dataType = "Long"),
   })
//   @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_TEMP_HUMID_STATISTICS,
//           columnKey = "deviceId", columnKeyType = ColumnKeyType.CARID,
//           dependColumnKey = "deviceType", dependColumnValue = "0")
   @PostMapping("/queryTempAndHumid")
   public JsonResult<TempHumidStatisticsVo> queryTempAndHumid(@RequestBody TempHumidStatisticsDto tempHumidStatisticsDto) {
       TokenUser user = getTokenUser();
       // 校验参数
       Assert.notNull(tempHumidStatisticsDto.getDeviceId(), DetailedErrorType.PARAM_IS_NULL);
       Integer deviceType = tempHumidStatisticsDto.getDeviceType();
       Assert.notNull(deviceType, DetailedErrorType.PARAM_IS_NULL);
       this.check31Days(getLang(), tempHumidStatisticsDto, TempHumidStatisticsDto::getStartTime, TempHumidStatisticsDto::getEndTime);
       Integer mapType = tempHumidStatisticsDto.getMapType();
       if (mapType == null) {
           mapType = MapConstant.MAP_BAIDU;
       }
       TempHumidStatisticsVo result = new TempHumidStatisticsVo();
       // 根据设备类型选择搜索方式
       if (deviceType == 0) {
           // 校验版本
           List<RemoteValidCarVersionRespDto> invalidCar = carFunctionService.validCarVersion(
                   new RemoteValidCarVersionReqDto(Collections.singletonList(tempHumidStatisticsDto.getDeviceId()), SaasFunctionIdConstant.SAAS_FUNCTION_TEMP_HUMID_STATISTICS));
           if (!invalidCar.isEmpty() && invalidCar.get(0).getCarId().equals(tempHumidStatisticsDto.getDeviceId())) {
               InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                       user.getEntId(),
                       ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                       ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
               ).getData();
               throw new BaseException("10070", "40005", "版本管控", informationCard);
           }
           RemotePositionHistoryVO positionHistoryVO = BeanUtil.copyToEntity(tempHumidStatisticsDto, RemotePositionHistoryVO.class);
           positionHistoryVO.setCarId(tempHumidStatisticsDto.getDeviceId());
           List<PositionDto> positions = remotePositionService.queryTemperature(positionHistoryVO).getData();
           result = labelPointHistoryService.position2TempHumid(positions, mapType, tempHumidStatisticsDto.getDeviceId());
       } else if (deviceType == 1) {
           Label label = labelService.getById(tempHumidStatisticsDto.getDeviceId());
           Assert.notNull(label, DetailedErrorType.PARAM_IS_NULL);
           List<LabelLink> labelLink = labelLinkService.getByLabelId(label.getLabelId());
           Assert.notEmptyCollect(labelLink, DetailedErrorType.PARAM_IS_NULL);
           
           List<Long> linkedCarIds = labelLink.stream().map(LabelLink::getCarId).collect(Collectors.toList());
           
           // 校验版本
           List<Long> validCar = carFunctionService.filterCarVersion(new RemoteValidCarVersionReqDto(linkedCarIds, SaasFunctionIdConstant.SAAS_FUNCTION_TEMP_HUMID_STATISTICS));
           if (CollectionUtils.isEmpty(validCar)) {
               InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                       user.getEntId(),
                       ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                       ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
               ).getData();
               throw new BaseException("10070", "40005", "版本管控", informationCard);
           }
           // 过滤设备
           for (Long carId : validCar) {
               try {
                   authService.checkDeviceAuth(user, carId);
               } catch (BaseException e) {
                   validCar.remove(carId);
               }
           }
           if (validCar.isEmpty()) {
               throw new BaseException(ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC);
           }
           
           result = labelPointHistoryService.getTempHumidHis(tempHumidStatisticsDto, label, mapType);
           result.setDeviceId(label.getLabelId());
           result.setDeviceName(label.getTagName());
       }

       return JsonResponseUtil.succ(result);
   }


   @ApiOperation(value = "查询温湿度统计导出")
   @ApiImplicitParams({
           @ApiImplicitParam(name = "deviceId", value = "设备id", required = true, dataType = "Long"),
           @ApiImplicitParam(name = "deviceType", value = "设备类型（0，主设备；1，子标签）默认0", required = true, dataType = "Integer"),
           @ApiImplicitParam(name = "startTime", value = "开始时间UTC0", required = true, dataType = "String"),
           @ApiImplicitParam(name = "endTime", value = "结束时间UTC0", required = true, dataType = "String"),
           @ApiImplicitParam(name = "mapType", value = "地图编号（默认1）", required = false, dataType = "Integer"),
           @ApiImplicitParam(name = "filter", value = "是否过滤轨迹飘逸（默认false）", required = false, dataType = "boolean"),
           @ApiImplicitParam(name = "interval", value = "时间间隔（s）", required = false, dataType = "Long"),
   })
//   @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_TEMP_HUMID_STATISTICS,
//           columnKey = "deviceId", columnKeyType = ColumnKeyType.CARID, dependColumn = true,
//           dependColumnKey = "deviceType", dependColumnValue = "0")
   @PostMapping("/queryTempAndHumidExport")
   public void queryTempAndHumidExport(@RequestBody TempHumidStatisticsDto tempHumidStatisticsDto, HttpServletResponse response) {
       TokenUser user = getTokenUser();
       setUserPerfence(user);
       TempHumidStatisticsVo data = this.queryTempAndHumid(tempHumidStatisticsDto).getData();
       labelPointHistoryService.getTempHumidHisExport(data, user, response, tempHumidStatisticsDto);
   }

    @ApiOperation(value = "APP上传SDK补充数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "labelId", value = "标签表主键id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "tagId", value = "子标签id", required = true, dataType = "String"),
            @ApiImplicitParam(name = "pointList", value = "子标签数据", required = false, dataType = "List"),
    })
    @PostMapping("/addTagData")
    public JsonResult<Object> addTagData(@RequestBody SubTagDataDto subTagDataDto) {
        Assert.notNull(subTagDataDto.getLabelId(), DetailedErrorType.PARAM_IS_NULL);
        if (CollUtil.isEmpty(subTagDataDto.getPointList())) {
            log.info("子标签需补充的数据为空");
            return JsonResponseUtil.succ();
        }
        Label label = labelService.getById(subTagDataDto.getLabelId());
        if (label == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        labelPointHistoryService.saveOrUpdatePoints(label.getTagId(), subTagDataDto.getPointList());
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "子标签模糊搜索")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "condition", value = "子标签id或昵称", required = true, dataType = "String"),
    })
    @GetMapping("/getSubtagMsg")
    public JsonResult<List<LabelDto>> getSubtagMsg(Long targetUserId,String condition) {
        return JsonResponseUtil.succ(labelService.getByCondition(targetUserId, condition));
    }

    private List<Long> getCarIds(TokenUser user, Long targetEntId ,Long carId, Integer groupId) {
        Long userId = user.getUserId();
        List<Long> carIds = new ArrayList<>();
        // 获取carIds
        if (Objects.equals(user.getUserType(), UserConstant.USER_TYPE_CAR)) {
            // 登录用户为车辆用户，则只能查询自己的车辆
            carIds.add(userId);
        } else if (carId != null) {
            authService.checkDeviceAuth(user, carId);
            carIds.add(carId);
        }
        if (Objects.nonNull(targetEntId)){
            List<CarDto> carDtoList = carService.listCarDtoByMachineType(MachineTypeID.supportLabelMachineIds, targetEntId, false,false , groupId);
            if (CollectionUtils.isEmpty(carIds)){
                if (CollectionUtils.isEmpty(carDtoList)){
                    return Lists.newArrayList();
                }
            } else {
                // 版本校验
                carIds = carFunctionService.filterCarVersion(new RemoteValidCarVersionReqDto(carIds, SaasFunctionIdConstant.SAAS_FUNCTION_TEMP_HUMID_STATISTICS));
                if (CollectionUtils.isEmpty(carIds)){
                    return Lists.newArrayList();
                }
                final List<Long> finalCarIds = carIds;
                carDtoList = carDtoList.stream().filter(carDto -> finalCarIds.contains(carDto.getCarId())).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(carDtoList)){
                    return Lists.newArrayList();
                }
            }
            carIds = carDtoList.stream().map(CarDto::getCarId).collect(Collectors.toList());
        }
        
        return carIds;
    }

    private <T> void check31Days(String lang, T dto, Function<T, String> getStartTime, Function<T, String> getEndTime) {
        String startTime = getStartTime.apply(dto);
        String endTime = getEndTime.apply(dto);
        Assert.hasLength(startTime, "10082", "10019", "开始时间不能为空", null);
        Assert.hasLength(endTime, "10084", "10020", "结束时间不能为空", null);

        long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException("10078", "90012", "时间跨度错误", null);
        }
    }

    /**
     * 根据imei号查询设备信息
     *
     * @param remoteLabelDto remoteLabelDto
     * @return RemoteCarResDto
     */
    @Override
    @PostMapping(value = "/checkLabelsFeign")
    public JsonResult<List<RemoteLabelResDto>> checkLabelsFeign(@RequestBody RemoteLabelIdsDto remoteLabelDto){
        List<Label> labels = labelService.checkLabels(remoteLabelDto.getLabelIds());
        return JsonResponseUtil.succ(BeanUtil.copyToList(labels, RemoteLabelResDto.class));
    }

    /**
     * 根据imei号查询设备信息
     *
     * @param tagId tagId
     * @return RemoteCarResDto
     */
    @Override
    @PostMapping(value = "/getLabelByTagId")
    public JsonResult<RemoteLabelResDto> getLabelByTagId(@RequestParam("tagId") String tagId){
        Label label = labelService.getLabelByTagId(tagId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(label, RemoteLabelResDto.class));
    }

    /**
     * 根据imei号查询设备信息
     *
     * @param remoteLabelPointHistoryListDto
     * @return RemoteCarResDto
     */
    @Override
    @PostMapping(value = "/saveOrUpdatePoints")
    public JsonResult<Void> saveOrUpdatePoints(@RequestBody RemoteLabelPointHistoryListDto remoteLabelPointHistoryListDto){
        labelPointHistoryService.saveOrUpdatePointsBatch(remoteLabelPointHistoryListDto.getLabelPointHistoryList());
        return JsonResponseUtil.succ();
    }

    /**
     * 根据imei号查询设备信息
     *
     * @param remoteLabelPointHistoryListDto
     * @return RemoteCarResDto
     */
    @Override
    @PostMapping(value = "/processLabelLinkStatus")
    public JsonResult<Void> processLabelLinkStatus(@RequestBody RemoteProcessLabelLinkStatusDto remoteLabelPointHistoryListDto){
        labelLinkService.processLabelLinkStatus(remoteLabelPointHistoryListDto);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping(value = "/saveNewLabel")
    public JsonResult<RemoteLabelListDto> saveNewLabel(@RequestBody RemoteSaveNewLabelDto remoteSaveNewLabelDto){
        return JsonResponseUtil.succ(labelLinkService.saveNewLabel(remoteSaveNewLabelDto));
    }
    
    @Override
    @PostMapping(value = "/getLabelById")
    public JsonResult<RemoteLabelResDto> getLabelById(Long labelId) {
        Label label = labelService.getById(labelId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(label, RemoteLabelResDto.class));
    }
    
    @Override
    @PostMapping(value = "/checkTempAvg")
    public RemoteTemperatureHumidityAlarmDto checkTempAvg(RemoteTemperatureHumidityAlarmDto alarmDetail) {
        Integer mapType = alarmDetail.getMapType();
        // 构造传参
        Long deviceId = alarmDetail.getLabelId() < 0 ? alarmDetail.getCarId() : alarmDetail.getLabelId();
        int deviceType = alarmDetail.getLabelId() < 0 ? 0 : 1;
        TempHumidStatisticsDto tempHumidStatisticsDto = new TempHumidStatisticsDto(deviceId
                , deviceType, alarmDetail.getStartTime(), alarmDetail.getEndTime(), mapType, false, 0L);
        
        TempHumidStatisticsVo result;
        // 根据设备类型选择搜索方式
        if (alarmDetail.getLabelId() < 0) {
            RemotePositionHistoryVO positionHistoryVO = BeanUtil.copyToEntity(tempHumidStatisticsDto, RemotePositionHistoryVO.class);
            positionHistoryVO.setCarId(tempHumidStatisticsDto.getDeviceId());
            List<PositionDto> positions = remotePositionService.queryTemperature(positionHistoryVO).getData();
            result = labelPointHistoryService.position2TempHumid(positions, mapType, tempHumidStatisticsDto.getDeviceId());
        } else {
            Label label = labelService.getById(tempHumidStatisticsDto.getDeviceId());
            result = labelPointHistoryService.getTempHumidHis(tempHumidStatisticsDto, label, mapType);
            result.setDeviceId(label.getLabelId());
            result.setDeviceName(label.getTagName());
        }
        alarmDetail.setTemperatureAvg(result.getTempAvg());
        // 更新数据库
        return alarmDetail;
    }

    @Override
    public JsonResult<RemoteLabelDto> getById(Long labelId) {
        Label label = labelService.getById(labelId);
        return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyProperties(label, RemoteLabelDto.class));
    }
}
