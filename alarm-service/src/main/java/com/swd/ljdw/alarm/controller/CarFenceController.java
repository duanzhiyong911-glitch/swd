package com.swd.ljdw.alarm.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.convertor.CarFenceConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.CarFenceSta;
import com.swd.ljdw.alarm.entity.dto.req.BatchTransferReqDto;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceDto;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceEditDto;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceEditVo;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceVo;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.CalibrateService;
import com.swd.ljdw.alarm.service.CarFenceBoundService;
import com.swd.ljdw.alarm.service.CarFenceService;
import com.swd.ljdw.alarm.service.MileageConvertService;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.alarm.RemoteCarFenceService;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceEditDto;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.*;

/**
 * @author LSY
 * @since 2023/8/7
 */
@Api(tags = "围栏")
@Slf4j
@RestController
@RequestMapping("/carFence")
public class CarFenceController extends AbstractController implements RemoteCarFenceService {

    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private CarFenceService carFenceService;
    @Autowired
    private CarFenceBoundService carFenceBoundService;
    @Autowired
    private UserService userService;
    @Resource
    private MileageConvertService mileageConvertService;

    @ApiOperation("根据用户Id查询围栏")
    @ApiImplicitParam(name = "mapType", value = "地图类型（默认为1） 1：百度坐标系 2：谷歌坐标系", required = false, dataType = "Integer")
    @RequestMapping(value = "/getByUserId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarFenceVo>> getByUserId(@GetSassTokenUser(required = true)TokenUser userToken,
                                                    @RequestParam(defaultValue = "1", required = false) Integer mapType) {
        List<CarFence> carFences=carFenceService.getByUserIdAndUserType(userToken.getUserId(),userToken.getUserType());
        /** 经纬度校准 */
        if (carFences != null&&carFences.size()>0) {
            for(CarFence carFence:carFences){
                calibrateService.calCarFence(carFence, MapConstant.MAP_ORI, mapType);
            }
            /**查询绑定车辆数量*/
            List<Long> carFenceIds=new ArrayList<>();
            for(CarFence cf:carFences){
                carFenceIds.add(cf.getCarFenceId());
            }
            List<CarFenceSta> carFenceStaes=carFenceBoundService.groupByCarFenceId(carFenceIds);
            if(carFenceStaes.size()>0){
                Map<Long,Integer> carFenceMap=new HashMap<>();
                for(CarFenceSta cfs:carFenceStaes){
                    carFenceMap.put(cfs.getCarFenceId(), cfs.getCarNum());
                }
                for(CarFence cf:carFences){
                    Integer carNum=carFenceMap.get(cf.getCarFenceId());
                    if(carNum!=null){
                        cf.setCarNum(carNum);
                    }
                }
            }
        }
        return JsonResponseUtil.succ(CarFenceConvertor.INSTANCE.toVoList(carFences));
    }



    /***
     * 根据用户id分页查询，APP也用到，做一个版本控制
     * @return
     */
    @ApiOperation("根据用部门id分页查询")
    @ApiImplicitParam(name = "carFenceDto", value = "电子围栏")
    @GetMapping(value = "/getByDeptIdPage")
    public JsonResult<List<CarFenceVo>> getByDeptIdPage(CarFenceDto carFenceDto) {
        TokenUser user = getTokenUser();
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        if (Objects.isNull(carFenceDto.getObjectId()) || Objects.isNull(carFenceDto.getObjectType())){
            carFenceDto.setObjectId(objectDto.getObjectId());
            carFenceDto.setObjectType(objectDto.getObjectType());
        }
        carFenceDto.setUserType(user.getUserType());
        // 单个接口做版本控制，不影响其他接口
//        if (StringUtils.isNotBlank(carFenceDto.getVersion())) {
//            carFenceDto.setTypes(null);
//        } else {
//            //兼容 APP 2.2.0之前版本
//            List<Integer> types = new ArrayList<>();
//            types.add(0);
//            types.add(1);
//            carFenceDto.setTypes(types);
//        }
        IPage<CarFenceVo> carFencePage = carFenceService.getCarFenceList(carFenceDto);
        return JsonResponseUtil.succ(carFencePage.getRecords(), (int)carFencePage.getTotal());
    }
    
    /***
     * 根据用户id分页查询，APP也用到，做一个版本控制
     * @return
     */
    @ApiOperation("根据用组织id分页查询")
    @ApiImplicitParam(name = "carFenceDto", value = "电子围栏")
    @GetMapping(value = "/getByEntIdPage")
    public JsonResult<List<CarFenceVo>> getByEntIdPage(CarFenceDto carFenceDto) {
        TokenUser user = getTokenUser();
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        if (Objects.isNull(carFenceDto.getObjectId()) || Objects.isNull(carFenceDto.getObjectType())){
            carFenceDto.setObjectId(objectDto.getObjectId());
            carFenceDto.setObjectType(objectDto.getObjectType());
        }
        carFenceDto.setUserType(user.getUserType());
        // 单个接口做版本控制，不影响其他接口
        //        if (StringUtils.isNotBlank(carFenceDto.getVersion())) {
        //            carFenceDto.setTypes(null);
        //        } else {
        //            //兼容 APP 2.2.0之前版本
        //            List<Integer> types = new ArrayList<>();
        //            types.add(0);
        //            types.add(1);
        //            carFenceDto.setTypes(types);
        //        }
        IPage<CarFenceVo> carFencePage = carFenceService.getCarFenceList(carFenceDto);
        return JsonResponseUtil.succ(carFencePage.getRecords(), (int)carFencePage.getTotal());
    }

    @ApiOperation("根据围栏id查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceId", value = "围栏Id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/getByCarFenceId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<CarFence> getByCarFenceId(@RequestParam Long carFenceId, @RequestParam(defaultValue = "1", required = false) Integer mapType) {
        TokenUser userToken = getTokenUser();
        CarFence carFence = carFenceService.getByIdAndMapType(carFenceId, mapType);
        if (carFence != null) {
            String customName = UserUtils.singleDevice(userToken)?
                    userToken.getUserName():
                    userService.getByDeptId(userToken.getDeptId()).getDeptName();
            //查询绑定设备数量
            List<CarFenceSta> carFenceStaes = carFenceBoundService.groupByCarFenceId(Lists.newArrayList(carFenceId));
            carFence.setCarNum(CollectionUtils.isNotEmpty(carFenceStaes)?carFenceStaes.get(0).getCarNum():0);
            carFence.setCustomName(customName);
        }
        return JsonResponseUtil.succ(carFence);
    }

    @ApiOperation("批量转移围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "targetDeptId", value = "转移的目标部门id", required = true),
            @ApiImplicitParam(name = "objectType", value = "对象类型", required = true),
            @ApiImplicitParam(name = "carfenceIds", value = "需要转移的围栏列表", required = true)
    })
    @OperationLog(module = BusinessType.FENCE, action = OperationType.TRANS)
    @PostMapping(value = "/batchTransfer")
    public JsonResult<Void> batchTransfer(@Valid @RequestBody BatchTransferReqDto batchTransferReqDto) {
        Long targetObjectId = batchTransferReqDto.getTargetObjectId();
        Integer objectType = batchTransferReqDto.getObjectType();
        String carfenceIds = batchTransferReqDto.getCarfenceIds();
        if (ObjectTypeEnum.DEPARTMENT.getType().equals(objectType)) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        String[] carfenceIdsSplit = carfenceIds.split(",");
        ArrayList<Long> carfenceIdList = new ArrayList<>();
        for (String carfenceId : carfenceIdsSplit){
            carfenceIdList.add(Long.valueOf(carfenceId));
        }
        List<CarFence> carFenceList = carFenceService.getByIds(carfenceIdList);
        for (CarFence carFence : carFenceList){
            carFence.setCarFenceId(null);
            carFence.setObjectId(targetObjectId);
            carFence.setObjectType(objectType);
            carFenceService.batchTransfer(carFence);
        }
        return JsonResponseUtil.succ();

    }

    @ApiOperation("添加围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceEditDto", value = "车辆电子围栏编辑Dto"),
    })
    @OperationLog(module = BusinessType.FENCE, action = OperationType.INSERT)
    @PostMapping(value = "/add")
    public JsonResult<CarFenceEditVo> add (@RequestBody CarFenceEditDto carFenceEditDto) {

        TokenUser userToken = getTokenUser();
        //校验限速里程合法性
        if (!isValidMileageAndConvert(userToken.getUserId(), carFenceEditDto)) {
            throw new BaseException(DetailedErrorType.PARAM_ILLEGAL_LENGTH_ERROR);
        }
        return JsonResponseUtil.succ(carFenceService.add(carFenceEditDto, userToken));
    }



    private static final BigDecimal KPH_MIN = new BigDecimal("5");
    private static final BigDecimal KPH_MAX = new BigDecimal("1000");
    private static final BigDecimal MPH_MIN = new BigDecimal("3.11");
    private static final BigDecimal MPH_MAX = new BigDecimal("621.37");
    /**
     * 校验里程是否是合法的
     * km/h   限定范围5～1000
     * 英里   限定范围 5~621
     */
    private boolean isValidMileageAndConvert (Long userId, CarFenceEditDto carFenceEditDto) {

        BigDecimal speedLimit       = carFenceEditDto.getSpeedLimit();
        Integer    speedLimitSwitch = carFenceEditDto.getSpeedLimitSwitch();

        // 兼容app旧版本，开关为空时默认校验通过
        if (Objects.isNull(speedLimitSwitch)) {
            return true;
        }

        //开关关闭不走校验
        if (speedLimitSwitch == 0) {
            //设置速度为null,不更新此字段
            carFenceEditDto.setSpeedLimit(null);
            return true;
        }

        // 参数有效性检查（非空校验和负值校验）
        if (speedLimit == null || speedLimit.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }

        // 获取用户速度单位并判断类型
        String speedUnit = mileageConvertService.getSpeedUnit(userId);
        boolean isKilometerPerHour = MileageConstant.KILOMETER_PER_HOUR.equals(speedUnit);

        // 根据单位类型获取对应的阈值
        BigDecimal minSpeedLimit = isKilometerPerHour ? KPH_MIN : MPH_MIN;
        BigDecimal maxSpeedLimit = isKilometerPerHour ? KPH_MAX : MPH_MAX;

        //如果长度单位为英里，则将前端传km,转换为英里后比较
        if (! isKilometerPerHour) {
            SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speedLimit);
            speedLimit = Optional.ofNullable(speedConvertDTO).map(SpeedConvertDTO::getSpeed).orElse(new BigDecimal(0));
        }

        // 范围校验（使用BigDecimal精确比较）
        return speedLimit.compareTo(minSpeedLimit) >= 0
                && speedLimit.compareTo(maxSpeedLimit) <= 0;
    }

    @Override
    public JsonResult<Long> addApi(RemoteCarFenceEditDto remoteCarFenceEditDto) {
        CarFenceEditVo add = carFenceService.add(CarFenceConvertor.INSTANCE.remoteCarFenceEditDtoToCarFenceEditDto(remoteCarFenceEditDto), remoteCarFenceEditDto.getUser());
        return JsonResponseUtil.succ(add.getCarFenceId());
    }

    @ApiOperation("修改围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceEditDto", value = "车辆电子围栏编辑VO"),
            @ApiImplicitParam(name = "mapType", value = "地图类型（默认为1） 1：百度坐标系 2：谷歌坐标系")
    })
    @OperationLog(module = BusinessType.FENCE, action = OperationType.UPDATE)
    @PostMapping(value = "/update")
    public JsonResult<Void> update(@RequestBody CarFenceEditDto carFenceEditDto) {
        TokenUser userToken = getTokenUser();
        //校验限速里程合法性
        if (!isValidMileageAndConvert(userToken.getUserId(), carFenceEditDto)) {
            throw new BaseException(DetailedErrorType.PARAM_ILLEGAL_LENGTH_ERROR);
        }

        CarFence carFence = BeanUtil.copyProperties(carFenceEditDto, CarFence.class);
        if (carFenceEditDto.getMapType() == null) {
            carFenceEditDto.setMapType(MapConstant.MAP_BAIDU);
        }
        carFenceService.update(userToken, carFence, carFenceEditDto.getMapType(), userToken.getLang());
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> updateApi(RemoteCarFenceEditDto remoteCarFenceEditDto) {
        TokenUser userToken = remoteCarFenceEditDto.getUser();
        CarFence carFence = BeanUtil.copyProperties(remoteCarFenceEditDto, CarFence.class);
        carFenceService.update(userToken, carFence, remoteCarFenceEditDto.getMapType(), userToken.getLang());
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.alarm.api.RemoteCarFence>> getByUserIdForApi(Integer mapType) {
        TokenUser user = getTokenUser();
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        CarFenceDto carFenceDto = new CarFenceDto();
        carFenceDto.setPageSize(Integer.MAX_VALUE);// 不分页
        carFenceDto.setObjectId(objectDto.getObjectId());
        carFenceDto.setObjectType(objectDto.getObjectType());
        carFenceDto.setUserType(user.getUserType());
        carFenceDto.setMapType(mapType);
        IPage<CarFenceVo> carFencePage = carFenceService.getCarFenceList(carFenceDto);
        return JsonResponseUtil.succ(CarFenceConvertor.INSTANCE.carFenceVoListToCarFenceList(carFencePage.getRecords()), (int)carFencePage.getTotal());
    }

    @Override
    public JsonResult<RemoteCarFence> getByCarFenceIdApi(@RequestParam(value = "carFenceId") Long carFenceId,
                                                         @RequestParam(value = "mapType", defaultValue = "1") Integer mapType) {
        CarFence carFence = this.getByCarFenceId(carFenceId, mapType).getData();
        return JsonResponseUtil.succ(BeanUtil.copyProperties(carFence, RemoteCarFence.class));
    }

    @Override
    @PostMapping ("/getCarFenceListByCarFenceIds")
    public JsonResult<List<RemoteCarFence>> getCarFenceListByCarFenceIds (@RequestBody CarFenceRemoteQueryVo queryVo) {

        List<CarFence> carFences = carFenceService.getByIds(queryVo.getCarFenceIds());
        if (CollectionUtils.isNotEmpty(carFences)) {
            return JsonResponseUtil.succ(JSON.parseArray(JSON.toJSONString(carFences), RemoteCarFence.class));
        }
        return JsonResponseUtil.succ(Collections.emptyList());
    }

    @ApiOperation("删除围栏")
    @ApiImplicitParam(name = "carFenceId", value = "围栏id")
    @OperationLog(module = BusinessType.FENCE, action = OperationType.DELETE)
    @RequestMapping(value = "/del", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> del(Long carFenceId) {
        carFenceService.delAndSyn(carFenceId);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> delApi(Long carFenceId) {
        carFenceService.delAndSyn(carFenceId);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "批量删除围栏")
    @ApiImplicitParam(name = "carFenceIds",value = "电子围栏id")
    @OperationLog(module = BusinessType.FENCE, action = OperationType.DELETE)
    @Override
    @PostMapping(value = "/delBatch")
    public JsonResult<Void> delBatch(@RequestParam String carFenceIds) {
        List<String> idList = new ArrayList<>(Arrays.asList(carFenceIds.split(",")));
        for (String string : idList) {
            carFenceService.delAndSyn(Long.parseLong(string));
        }
        return JsonResponseUtil.succ();
    }
    @ApiOperation(value = "getByIdAndMapType")
    @Override
    public JsonResult<CarFenceRemoteDto> getByIdAndMapType(@RequestParam("carFenceId") Long carFenceId,
                                                           @RequestParam("mapType") Integer mapType) {
        CarFence carFence=carFenceService.getByIdAndMapType(carFenceId,mapType);
        CarFenceRemoteDto remoteDto = CarFenceConvertor.INSTANCE.toRemoteDto(carFence);
        return JsonResponseUtil.succ(remoteDto);
    }

    @ApiOperation(value = "getCarFenceList")
    @Override
    public JsonResult<IPage<CarFenceRemoteDto>> getCarFenceList(@RequestBody CarFenceRemoteVo fenceVo) {
        CarFenceDto carFenceDto = BeanUtil.copyProperties(fenceVo,CarFenceDto.class);
        IPage<CarFenceVo> carFencePage = carFenceService.getCarFenceList(carFenceDto);
        IPage<CarFenceRemoteDto> result = new PageDTO<>();
        BeanUtil.copyProperties(carFencePage,result, CopyOptions.create().setIgnoreProperties("records"));
        List<CarFenceVo> records = carFencePage.getRecords();
        List<CarFenceRemoteDto> remoteVoList = CarFenceConvertor.INSTANCE.toRemoteVoList(records);
        result.setRecords(remoteVoList);
        return JsonResponseUtil.succ(result);
    }
    @ApiOperation(value = "insert")
    @Override
    public JsonResult<Long> insert(@RequestBody CarFenceInsertDto insertDto) {
        // todo 定制用户围栏objectType修改
        CarFence carFence = BeanUtil.copyProperties(insertDto,CarFence.class);
        Integer mapType = insertDto.getMapType();
        String lang = insertDto.getLang();
        Long insert = carFenceService.insert(getTokenUser(), carFence, mapType, lang);
        return JsonResponseUtil.succ(insert);
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.alarm.api.RemoteCarFence>> getCarFenceListApi(com.swd.ljdw.api.pojo.alarm.api.CarFenceVo fenceVo) {
        IPage<CarFenceVo> page = carFenceService.getCarFenceList(CarFenceConvertor.INSTANCE.carFenceVoToCarFenceDto(fenceVo));
        return JsonResponseUtil.succ(CarFenceConvertor.INSTANCE.carFenceVoListToCarFenceList(page.getRecords()), Math.toIntExact(page.getTotal()));
    }

    /***
     * 根据用户id分页查询， APP也用到，做一个版本控制
     * @return
     */
    @ApiOperation("根据用户id分页查询")
    @ApiImplicitParam(name = "fenceVo", value = "电子围栏")
    @RequestMapping(value = "/getByUserIdPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarFenceVo>> getByUserIdPage(CarFenceDto fenceVo) {
        TokenUser user = getTokenUser();
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        fenceVo.setObjectId(objectDto.getObjectId());
        fenceVo.setObjectType(objectDto.getObjectType());
        // 单个接口做版本控制，不影响其他接口
        if (StringUtil.isNotBlank(fenceVo.getVersion())) {
            fenceVo.setTypes(null);
        } else {
            //兼容 APP 2.2.0之前版本
            List<Integer> types = new ArrayList<>();
            types.add(0);
            types.add(1);
            fenceVo.setTypes(types);
        }
        IPage<CarFenceVo> carFenceList = carFenceService.getCarFenceList(fenceVo);
        return JsonResponseUtil.succ(carFenceList.getRecords(),(int)carFenceList.getTotal());
    }

}
