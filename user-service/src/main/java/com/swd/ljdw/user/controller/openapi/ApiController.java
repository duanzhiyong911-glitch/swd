package com.swd.ljdw.user.controller.openapi;

import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.kingmed.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.base.core.util.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

/**
 * @Description 对外api（产品说，这次开放的接口不统一归列到openApiController那）
 * 新对接的第三方：哈高,金域医学,武汉理工光科,S711L
 * @Author ZCone
 * @Since 2022/5/23 17:20
 */
@Api(tags = "对外api")
@RestController
@RequestMapping("/api")
public class ApiController extends AbstractController {

    @Value("${hagao.userId:5677}")
    private Long hagaoUserId;

    @Value("${kingmed.userId:9775}")
    private Long kingmedUserId;

    @Value("${S711L.userId:11424}")
    private Long S711LUserId;

    @Value("${gxTelecom.userId:13763}")
    private Long gxTelecomUserId;

    @Value("${ziSon.userId:12050}")
    private Long ziSonUserId;

//    @Autowired
//    private CarAreaService carAreaService;

    @Autowired
    private UserService userService;

    @Autowired
    private AssetsInfoService assetsInfoService;

    @Autowired
    private AssetsAllocationService assetsAllocationService;

    @Autowired
    private AssetsDailyRecordService assetsDailyRecordService;

//    @Autowired
//    private CarService carService;

    @Autowired
    private ApiService apiService;

    // todo 待定服务
//    /**
//     * 哈高-添加或更新
//     *
//     * @param dto 入参
//     * @return jsonResult
//     */
//    @ApiOperation(value = "哈高-添加或更新")
//    @ApiImplicitParam(name = "dto", value = "哈高入参")
//    @PostMapping("/hagao/addOrUpdate")
//    public ResponseVo addOrUpdate(@RequestBody HaGaoCarAreaDto dto) {
//        User tokenUser = getUser();
//        // 校验是否是哈高用户
//        List<Long> allChildId = userService.getAllChildId(hagaoUserId);
//        if (!allChildId.contains(tokenUser.getUserId())) {
//            return ResponseVo.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
//        carAreaService.addOrUpdate(dto);
//        return ResponseVo.success();
//    }
//
//    /**
//     * 哈高-获取设备清理面积
//     *
//     * @param dto 入参
//     * @return jsonResult
//     */
//    @ApiOperation(value = "哈高-获取设备清理面积")
//    @ApiImplicitParam(name = "dto", value = "哈高入参")
//    @PostMapping("/hagao/getMachineArea")
//    public ResponseVo getMachineArea(@RequestBody HaGaoCarAreaDto dto) {
//        User tokenUser = getUser();
//        // 校验是否是哈高用户
//        List<Long> allChildId = userService.getAllChildId(hagaoUserId);
//        if (!allChildId.contains(tokenUser.getUserId())) {
//            return ResponseVo.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
//        HaGaoCarAreaVo vo = carAreaService.getMachineArea(dto);
//        return ResponseVo.success(vo);
//    }

    /**
     * 金域医学-新增资产信息
     */
    @ApiOperation(value = "金域医学-新增资产信息")
    @ApiImplicitParam(name = "dto", value = "金域医学api入参dto", dataType = "AssetsInfoDto", dataTypeClass = AssetsInfoDto.class)
    @PostMapping("/kingmed/save")
    public JsonResult<Object> save(@RequestBody AssetsInfoDto dto) {
        User tokenUser = getUser();
        // 校验是否是金域医学用户
        checkUser(tokenUser);

        Assert.notNull(dto.getProprietary(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(dto.getAssetsType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(dto.getDepartment(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(dto.getProducer(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(dto.getModels(), DetailedErrorType.PARAM_IS_NULL);

        assetsInfoService.save(dto);

        return JsonResponseUtil.succ();
    }

    /**
     * 金域医学-更新资产信息
     */
    @ApiOperation(value = "金域医学-更新资产信息")
    @ApiImplicitParam(name = "dto", value = "金域医学api入参dto", dataType = "AssetsInfoDto", dataTypeClass = AssetsInfoDto.class)
    @PutMapping("/kingmed/update")
    public JsonResult<Object> update(@RequestBody AssetsInfoDto dto) {
        User tokenUser = getUser();
        // 校验是否是金域医学用户
        checkUser(tokenUser);

        assetsInfoService.update(dto);

        return JsonResponseUtil.succ();
    }

    /**
     * 金域医学-删除资产信息
     */
    @ApiOperation(value = "金域医学-删除资产信息")
    @ApiImplicitParam(name = "imei", value = "iemi", dataType = "String", dataTypeClass = String.class)
    @PostMapping("/kingmed/delete")
    public JsonResult<Object> delete(String imei) {
        User tokenUser = getUser();
        // 校验是否是金域医学用户
        checkUser(tokenUser);

        assetsInfoService.delete(imei);

        return JsonResponseUtil.succ();
    }

    /**
     * 金域医学-查询资产信息
     */
    @ApiOperation(value = "金域医学-查询资产信息")
    @ApiImplicitParam(name = "dto", value = "金域医学api入参dto", dataType = "AssetsInfoDto", dataTypeClass = AssetsInfoDto.class)
    @PostMapping("/kingmed/queryInfo")
    public JsonResult<Object> queryInfo(@RequestBody AssetsInfoDto dto) {
        User tokenUser = getUser();
        // 校验是否是金域医学用户
        checkUser(tokenUser);

        Integer count = assetsInfoService.countByCondition(dto);
        if (count == 0) {
            return JsonResponseUtil.succ(Collections.emptyList(), count);
        }
        List<AssetsInfoVo> list = assetsInfoService.getByCondition(dto);
        JsonResult vo = JsonResponseUtil.succ(list);
        vo.setTotal(count);
        vo.setPageIndex(dto.getPageIndex());
        vo.setPageSize(dto.getPageSize());
        return vo;
    }

    /**
     * 金域医学-查询调拨记录
     */
    @ApiOperation(value = "查询调拨记录")
    @ApiImplicitParam(name = "dto", value = "金域医学-调拨记录入参", dataType = "AssetsAllocationDto", dataTypeClass = AssetsAllocationDto.class)
    @PostMapping("/kingmed/queryAllocation")
    public JsonResult<Object> queryAllocation(@RequestBody AssetsAllocationDto dto) {
        User tokenUser = getUser();
        // 校验是否是金域医学用户
        checkUser(tokenUser);

        Assert.notNull(dto.getFromDate(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(dto.getToDate(), DetailedErrorType.PARAM_IS_NULL);

        List<AssetsAllocationVo> allocationVos = assetsAllocationService.queryAllocation(dto);
        return JsonResponseUtil.succ(allocationVos);
    }

    /**
     * 金域医学-统计省调入次数
     */
    @ApiOperation(value = "统计省调入次数")
    @ApiImplicitParam(name = "dto", value = "金域医学-调拨记录入参", dataType = "AssetsAllocationDto", dataTypeClass = AssetsAllocationDto.class)
    @PostMapping("/kingmed/countAllocation")
    public JsonResult<Object> countAllocation(@RequestBody AssetsAllocationDto dto) {
        User tokenUser = getUser();
        // 校验是否是金域医学用户
        checkUser(tokenUser);

        Assert.notNull(dto.getToDate(), DetailedErrorType.PARAM_IS_NULL);

        AssetsAllocationResultVo resultVo = assetsAllocationService.countAllocation(dto);
        return JsonResponseUtil.succ(resultVo);
    }

    /**
     * 校验用户
     * @param tokenUser
     */
    private void checkUser(User tokenUser) {
        User kingmedUser = userService.getByUserId(kingmedUserId);
        if (kingmedUser == null || !kingmedUser.getUserId().equals(tokenUser.getUserId())) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
    }

    // todo 待定服务
//    /**
//     * 武汉理工光科-批量获取车辆信息
//     */
//    @ApiOperation("武汉理工光科-批量获取车辆信息")
//    @ApiImplicitParam(name = "carInfoApiVo", value = "车辆信息api实体")
//    @PostMapping("/car/findByCarNo")
//    public ResponseVo findByImeis(@RequestBody CarInfoApiVo carInfoApiVo) {
//        User tokenUser = getUser();
//        Assert.notNull(carInfoApiVo, DetailedErrorType.PARAM_IS_NULL);
//        Assert.isEmptyCollect(carInfoApiVo.getCarNos(), UserErrorType.CARNOS_IS_NULL, tokenUser.getLang());
//        if (carInfoApiVo.getCarNos().size() > 1000) {
//            throw new BaseException(UserErrorType.CARNOS_GREATER_THAN_EXIST);
//        }
//        if (carInfoApiVo.getMapType() == null) {
//            carInfoApiVo.setMapType(MapConstant.MAP_BAIDU);
//        }
//        carInfoApiVo.setUserId(tokenUser.getUserId());
//        Map<String,List<CarInfoApi>> list=carService.findByCarNo(carInfoApiVo);
//        return ResponseVo.success(list);
//    }
    // todo 待定服务
//    /**
//     * S711L对外api-获取车辆里程
//     */
//    @ApiOperation(value = "获取车辆里程")
//    @ApiImplicitParam(name = "mileageDto", value = "S711L对外api-入参")
//    @PostMapping("/car/getCarMileages")
//    public ResponseVo getCarMileages(@RequestBody S711LMileageDto mileageDto) {
//        User tokenUser = getUser();
//        // 校验是否是定制用户
//        if (!S711LUserId.equals(tokenUser.getUserId())) {
//            return ResponseVo.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
//        List<Long> carIds = mileageDto.getCarIds();
//        List<String> imeis = mileageDto.getImeis();
//        if (CollectionUtils.isEmpty(carIds) && CollectionUtils.isEmpty(imeis)) {
//            return ResponseVo.fail(DetailedErrorType.PARAM_IS_NULL);
//        }
//        mileageDto.setUserId(tokenUser.getUserId());
//        mileageDto.setUserType(tokenUser.getUserType());
//        List<S711LMileageVo> carMileages = apiService.getCarMileages(mileageDto);
//        return ResponseVo.success(carMileages);
//    }
    // todo 待定服务
//    /**
//     * S711L对外api-获取断电/拆机报警记录
//     */
//    @ApiOperation(value = "获取断电/拆机报警记录")
//    @ApiImplicitParam(name = "alarmDto",value = "S711L对外api-入参")
//    @PostMapping("/car/getCarAlarmRecord")
//    public ResponseVo getCarAlarmRecord(@RequestBody S711LAlarmDto alarmDto) {
//        User tokenUser = getUser();
//        // 校验是否是定制用户
//        if (!S711LUserId.equals(tokenUser.getUserId())) {
//            return ResponseVo.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
//        if (alarmDto.getCarId() == null && alarmDto.getImei() == null) {
//            return ResponseVo.fail(DetailedErrorType.PARAM_IS_NULL);
//        }
//        alarmDto.setUserId(tokenUser.getUserId());
//        alarmDto.setUserType(tokenUser.getUserType());
//        Map<String, Object> map = apiService.getCarAlarmRecord(alarmDto);
//        ResponseVo responseVo = ResponseVo.success(map.get("list"));
//        responseVo.setTotal((int) map.get("count"));
//        responseVo.setPageIndex(alarmDto.getPageIndex());
//        responseVo.setPageSize(alarmDto.getPageSize());
//        return responseVo;
//    }
    // todo 待定服务
//    /**
//     * S711L对外api-获取车辆里程（调试专用）
//     */
//    @ApiOperation("S711L对外api-获取车辆里程（调试专用）")
//    @ApiImplicitParam(name = "mileageDto", value = "里程dto")
//    @PostMapping("/car/getCarMileagesTest")
//    public ResponseVo getCarMileagesTest(@RequestBody S711LMileageDto mileageDto) {
//        User tokenUser = getUser();
//        // 校验是否是定制用户
//        if (!S711LUserId.equals(tokenUser.getUserId())) {
//            return ResponseVo.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
//        List<Long> carIds = mileageDto.getCarIds();
//        List<String> imeis = mileageDto.getImeis();
//        if (CollectionUtils.isEmpty(carIds) && CollectionUtils.isEmpty(imeis)) {
//            return ResponseVo.fail(DetailedErrorType.PARAM_IS_NULL);
//        }
//        mileageDto.setUserId(tokenUser.getUserId());
//        mileageDto.setUserType(tokenUser.getUserType());
//        List<S711LMileageTestVo> carMileages = apiService.getCarMileagesTest(mileageDto);
//        return ResponseVo.success(carMileages);
//    }
    // todo 待定服务
//    /**
//     * S722L对外API，获取车辆定位信息、vin码、电量
//     * @return
//     */
//    @ApiOperation("S722L对外API，获取车辆定位信息、vin码、电量")
//    @ApiImplicitParam(name = "s722LCarDTO", value = "s722LCarDTO")
//    @PostMapping("/car/getCarInfo")
//    public ResponseVo getCarInfo(@RequestBody S722LCarDTO s722LCarDTO) {
//
//        List<String> imeis = s722LCarDTO.getImeis();
//        if (CollectionUtils.isEmpty(imeis)) {
//            return ResponseVo.fail(DetailedErrorType.PARAM_IS_NULL);
//        }
//
//        List<S722LCarInfoVO> carInfoByS722L = apiService.getCarInfoByS722L(s722LCarDTO);
//        return ResponseVo.success(carInfoByS722L);
//    }
    // todo 待定服务
//    /**
//     * 广西电信对外api-大批量获取车辆状态
//     */
//    @ApiOperation("广西电信对外api-大批量获取车辆状态")
//    @ApiImplicitParam(name = "carStatusDTO", value = "车辆状态dto")
//    @OpenApiFrequency(company = "gxTelecom", time = 30000)
//    @PostMapping("/gxTelecom/queryCarStatus")
//    public ResponseVo queryCarStatus(@RequestBody GXTelecomCarStatusDTO carStatusDTO) throws ExecutionException, InterruptedException {
//        User tokenUser = getUser();
//        // 校验是否是定制用户
//        if (!Objects.equals(tokenUser.getUserId(), gxTelecomUserId)) {
//            return ResponseVo.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
//        if (CollectionUtils.isEmpty(carStatusDTO.getImeis())) {
//            return ResponseVo.fail(DetailedErrorType.PARAM_IS_NULL);
//        }
//        return ResponseVo.success(apiService.getCarStatusByGXTelecom(carStatusDTO));
//    }
    // todo 待定服务
//    /**
//     * 长沙智尚对外api-统计总里程+今日里程
//     */
//    @ApiOperation(value = "统计总里程+今日里程")
//    @ApiImplicitParam(name = "ziSonCarDTO", value = "长沙智尚车辆信息DTO")
//    @OpenApiFrequency(company = "zison", time = 30000)
//    @PostMapping("/zison/calcTotalMileages")
//    public ResponseVo calcTotalMileages(@RequestBody ZiSonCarDTO ziSonCarDTO) throws ExecutionException, InterruptedException {
//        User tokenUser = getUser();
//        // 校验是否是定制用户
//        if (!Objects.equals(tokenUser.getUserId(), ziSonUserId)) {
//            return ResponseVo.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
//        if (CollectionUtils.isEmpty(ziSonCarDTO.getImeis())) {
//            return ResponseVo.fail(DetailedErrorType.PARAM_IS_NULL);
//        }
//        return ResponseVo.success(apiService.getMileageStaByZiSon(ziSonCarDTO, tokenUser));
//    }

}
