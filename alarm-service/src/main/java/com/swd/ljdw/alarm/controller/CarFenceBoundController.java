package com.swd.ljdw.alarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.convertor.CarFenceConvertor;
import com.swd.ljdw.alarm.convertor.CarFenceStaConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.CarFenceSta;
import com.swd.ljdw.alarm.entity.dto.req.GroupFenceBoundDto;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.entity.po.CarFenceBound;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.alarm.RemoteCarFenceBoundService;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.alarm.CarFenceStaDto;
import com.swd.ljdw.api.pojo.alarm.DelBatchAndSynDto;
import com.swd.ljdw.api.pojo.alarm.GetCarFenceIdsByUserIdAndCarIdDto;
import com.swd.ljdw.api.pojo.alarm.api.GetByUserIdAndCarIdDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFence;
import com.swd.ljdw.api.pojo.device.CarGroup;
import com.swd.ljdw.api.pojo.device.RemoteMonitorCarsVo;
import com.swd.ljdw.api.pojo.device.api.CarDto;
import com.swd.ljdw.api.pojo.device.api.TreeCar;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/8
 */
@Api(tags = "多车电子围栏绑定")
@RestController
@RequestMapping(RemoteCarFenceBoundService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class CarFenceBoundController extends AbstractController implements RemoteCarFenceBoundService {

    @Autowired
    private CarFenceBoundService carFenceBoundService;
    @Autowired
    private CarFenceService carFenceService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private AuthService authService;
    @Autowired
    private UserService userService;
    @Autowired
    private RemoteCarFunctionService remoteCarFunctionService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    /* 查询车辆绑定电子围栏 */
    @ApiOperation(value = "查询车辆绑定电子围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "rowCount", value = "每页显示行数"),
            @ApiImplicitParam(name = "pageNO", value = "页数"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/queryCarFencePage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarFenceVo>> queryCarFencePage(Long carId,
                                                          @RequestParam(required = false, defaultValue = "20") Integer rowCount,
                                                          @RequestParam(required = false,  defaultValue = "1") Integer pageNO,
                                                          @RequestParam(required = false, defaultValue = "1") Integer mapType) {
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        IPage<CarFenceVo> carFenceVoPage = carFenceBoundService.queryCarFencePage(Page.of(pageNO, rowCount), carId, mapType);
        List<CarFenceVo> carFenceVoList = carFenceVoPage.getRecords();
        return JsonResponseUtil.succ(carFenceVoList, Math.toIntExact(carFenceVoPage.getTotal()));
    }

    @Override
    public JsonResult<List<RemoteCarFence>> queryCarFencePageApi(Long carId, Integer rowCount, Integer pageNO, Integer mapType){
        JsonResult<List<CarFenceVo>> listJsonResult = this.queryCarFencePage(carId, rowCount, pageNO, mapType);
        return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyToList(listJsonResult.getData(), RemoteCarFence.class), listJsonResult.getTotal());
    }

    @Override
    public JsonResult<List<CarGroup>> getCarGroupAndStatusApi(Long targetUserId, Integer orderType, Long groupId, Integer mapType, Long carFenceId){
        JsonResult<List<CarGroupVo>> result = this.getCarGroupAndStatusByObjectType(targetUserId, ObjectTypeEnum.ORGANIZATION.getType(), orderType, groupId, mapType, carFenceId);
        return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyToList(result.getData(), CarGroup.class), result.getTotal());
    }


    /* 根据用户id和车辆id查询 */
    @ApiOperation(value = "根据用户id和车辆id查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "mapType", value = "地图类型，1：百度地图，2：高德地图"),
            @ApiImplicitParam(name = "carId", value = "车辆id")
    })
    @RequestMapping(value = "/getByUserIdAndCarId",method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<List<CarFenceVo>> getByUserIdAndCarId(Integer mapType,Long carId) {
        User userToken = getUser();

        Assert.notNull(carId,  DetailedErrorType.PARAM_IS_NULL);

        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }

        List<CarFence> carFences=carFenceService.getByUserIdAndUserType(userToken.getUserId(),userToken.getUserType());

        /** 经纬度校准 */
        if (carFences != null&&carFences.size()>0) {
            for(CarFence carFence:carFences){
                calibrateService.calCarFence(carFence, MapConstant.MAP_ORI, mapType);
            }

            /**查询指定车辆是否绑定*/
            List<CarFenceBound> carFenceBounds=carFenceBoundService.getByCarId(carId);
            Map<Long,CarFenceBound> boundMap=new HashMap<>();
            for(CarFenceBound cfb:carFenceBounds){
                boundMap.put(cfb.getCarFenceId(), cfb);
            }

            for(CarFence cf:carFences){
                cf.setBoundCar(boundMap.containsKey(cf.getCarFenceId()));
            }
        }

        return JsonResponseUtil.succ(CarFenceConvertor.INSTANCE.toVoList(carFences));
    }

    @Override
    public JsonResult<List<RemoteCarFence>> getByUserIdAndCarIdApi(@RequestBody GetByUserIdAndCarIdDto getByUserIdAndCarIdDto) {
        TokenUser user = getByUserIdAndCarIdDto.getUser();
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        Long objectId = objectDto.getObjectId();
        Integer objectType = objectDto.getObjectType();
        Integer mapType = getByUserIdAndCarIdDto.getMapType();
        Long carId = getByUserIdAndCarIdDto.getCarId();
        List<CarFence> carFences=carFenceService.getByObjectIdAndObjectType(objectId, objectType);

        /** 经纬度校准 */
        if (carFences != null&&carFences.size()>0) {
            for(CarFence carFence:carFences){
                calibrateService.calCarFence(carFence, MapConstant.MAP_ORI, mapType);
            }

            /**查询指定车辆是否绑定*/
            List<CarFenceBound> carFenceBounds=carFenceBoundService.getByCarId(carId);
            Map<Long,CarFenceBound> boundMap=new HashMap<>();
            for(CarFenceBound cfb:carFenceBounds){
                boundMap.put(cfb.getCarFenceId(), cfb);
            }

            for(CarFence cf:carFences){
                cf.setBoundCar(boundMap.containsKey(cf.getCarFenceId()));
            }
        }

        List<CarFenceVo> carFenceVos = CarFenceConvertor.INSTANCE.toVoList(carFences);
        return JsonResponseUtil.succ(BeanUtil.copyToList(carFenceVos, RemoteCarFence.class));
    }

    @Override
    public JsonResult<List<TreeCar>> queryPageApi(Long userId, Long carFenceId, Boolean bound, Integer rowCount, Integer pageNO, Long carId){
        JsonResult<List<TreeCarVo>> listJsonResult = this.queryPage(userId, carFenceId, bound, rowCount, pageNO, carId);
        return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyToList(listJsonResult.getData(), TreeCar.class), listJsonResult.getTotal(), listJsonResult.getPageIndex(), listJsonResult.getPageSize());
    }


    @ApiOperation("分页查询 PC")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "entId", value = "组织ID"),
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏id"),
            @ApiImplicitParam(name = "bound", value = "是否绑定"),
            @ApiImplicitParam(name = "pageSize", value = "页面大小 默认20"),
            @ApiImplicitParam(name = "pageIndex", value = "页下标 默认1"),
            @ApiImplicitParam(name = "carId", value = "车辆id")
    })
    @RequestMapping(value = "/queryPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<TreeCarVo>> queryPage(Long entId,Long carFenceId, Boolean bound,
                                                 @RequestParam(required = false,defaultValue = "20") Integer pageSize,
                                                 @RequestParam(required = false,defaultValue = "1") Integer pageIndex,
                                                 Long carId) {
        TokenUser userToken = getTokenUser();
        JsonResult<List<TreeCarVo>> queryPageJsonResult = carFenceBoundService.queryCarFenceBoundPage(entId, carFenceId, bound, pageIndex, pageSize, carId, userToken);
        return JsonResponseUtil.succ(queryPageJsonResult.getData(), queryPageJsonResult.getTotal(), pageIndex, pageSize);
    }


    @ApiOperation(value = "查询电子围栏绑定车辆")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏ID"),
            @ApiImplicitParam(name = "rowCount", value = "每页显示记录数"),
            @ApiImplicitParam(name = "pageNO", value = "页码")
    })
    @RequestMapping(value = "/queryCarPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarVo>> queryCarPage(Long carFenceId,
                                                @RequestParam(required = false, defaultValue = "20") Integer rowCount,
                                                @RequestParam(required = false, defaultValue = "1") Integer pageNO) {
        TokenUser userToken = getTokenUser();
        Assert.notNull(carFenceId, DetailedErrorType.PARAM_IS_NULL);
        IPage<CarFenceBound> carFenceBoundPage = carFenceBoundService.queryBoundPageByCarFenceId(Page.of(pageNO, rowCount), carFenceId);
        List<CarFenceBound> carFenceBoundPageRecords = carFenceBoundPage.getRecords();
        List<Long> carIdList = carFenceBoundPageRecords.stream().map(CarFenceBound::getCarId).collect(Collectors.toList());
        IPage<CarVo> carVoPage = carFenceBoundPage.convert(bound -> null);
        List<CarVo> carVoList = CollectionUtils.isEmpty(carIdList)?Collections.emptyList():deviceService.getByCarIds(carIdList);
        carVoPage.setRecords(carVoList);
        return JsonResponseUtil.succ(carVoPage.getRecords(), Math.toIntExact(carVoPage.getTotal()));
    }

    @Override
    public JsonResult<List<CarDto>> queryCarPageApi(Long carFenceId, Integer rowCount, Integer pageNO) {
        IPage<CarFenceBound> carFenceBoundPage = carFenceBoundService.queryBoundPageByCarFenceId(Page.of(pageNO, rowCount), carFenceId);
        List<CarFenceBound> carFenceBoundPageRecords = carFenceBoundPage.getRecords();
        List<Long> carIdList = carFenceBoundPageRecords.stream().map(CarFenceBound::getCarId).collect(Collectors.toList());
        IPage<CarVo> carVoPage = carFenceBoundPage.convert(bound -> null);
        List<CarVo> carVoList = CollectionUtils.isEmpty(carIdList)?Collections.emptyList():deviceService.getByCarIds(carIdList);
        return JsonResponseUtil.succ(BeanUtil.copyToList(carVoList, CarDto.class), Math.toIntExact(carVoPage.getTotal()));
    }


//    @ApiOperation("根据用户id查询直属车辆和状态")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "targetDeptId", value = "目标部门id"),
//            @ApiImplicitParam(name = "orderType", value = "命令类型"),
//            @ApiImplicitParam(name = "groupId", value = "组id"),
//            @ApiImplicitParam(name = "mapType", value = "地图类型"),
//            @ApiImplicitParam(name = "carFenceId", value = "电子围栏id", required = true)
//    })
//    @RequestMapping(value = "/getCarGroupAndStatus",produces = "application/json;charset=UTF-8", method = {RequestMethod.GET, RequestMethod.POST})
//    public JsonResult<List<MonitorGroupVo>> getCarGroupAndStatus(Long targetDeptId, Integer orderType,
//                                                                 @RequestParam(defaultValue = "0", required = false) Long groupId,
//                                                                 @RequestParam(defaultValue = "1", required = false) Integer mapType,
//                                                                 @RequestParam Long carFenceId) {
//        TokenUser userToken = getTokenUser();
//        if (targetDeptId == null) {
//            targetDeptId = userToken.getDeptId();
//        }
//        List<MonitorGroupVo> carGroups= deviceService.getMonitorCars(targetDeptId, groupId, mapType, orderType);
//        /**设置是否绑定电子围栏数据*/
//        if (CollectionUtils.isEmpty(carGroups)){
//            return JsonResponseUtil.succ(carGroups);
//        }
//        /**加载绑定数据*/
//        List<CarFenceBound> carFenceBounds=new ArrayList<>();
//        /**判断是代理商用户还是个人用户*/
//        if(Objects.equals(UserConstant.USER_TYPE_CAR, userToken.getUserType())){
//            CarFenceBound carFenceBound=carFenceBoundService.getByCarFenceIdAndCarId(carFenceId, userToken.getUserId());
//            if(carFenceBound != null){
//                carFenceBounds.add(carFenceBound);
//            }
//        } else {
//            carFenceBounds.addAll(carFenceBoundService.getByCarFenceIdAndUserId(carFenceId, false, userToken));
//        }
//        Map<Long,CarFenceBound> boundCarMap = carFenceBounds.stream().collect(Collectors.toMap(CarFenceBound::getCarId, Function.identity()));;
//        for(MonitorGroupVo cg:carGroups){
//            if(cg.getCarGroupId().equals(groupId)){
//                List<RemoteMonitorCarsVo> cars=cg.getCars();
//                for(RemoteMonitorCarsVo tc:cars){
//                    tc.setBoundFence(boundCarMap.containsKey(tc.getCarId()));
//                }
//                break;
//            }
//        }
//        return JsonResponseUtil.succ(carGroups);
//    }

    @ApiOperation("根据类型查询直属车辆和状态")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "objectId", value = "对象ID 组织/部门/个人的ID"),
            @ApiImplicitParam(name = "objectType", value = "对象类型，1：组织 2：部门 3：个人"),
            @ApiImplicitParam(name = "orderType", value = "命令类型"),
            @ApiImplicitParam(name = "groupId", value = "组id"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏id", required = true)
    })
    @RequestMapping(value = "V2/getCarGroupAndStatus",produces = "application/json;charset=UTF-8", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarGroupVo>> getCarGroupAndStatusByObjectType(Long objectId, Integer objectType, Integer orderType,
                                                                 @RequestParam(defaultValue = "0", required = false) Long groupId,
                                                                 @RequestParam(defaultValue = "1", required = false) Integer mapType,
                                                                 @RequestParam Long carFenceId) {
        TokenUser userToken = getTokenUser();
        return JsonResponseUtil.succ(carFenceBoundService.getCarGroupAndStatusByObjectType(
                objectId, objectType, orderType, groupId, mapType, carFenceId, userToken));
    }

    @ApiOperation(value = "搜索返回最后状态数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "entId", value = "目标组织ID"),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级"),
            @ApiImplicitParam(name = "name", value = "名称"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏ID")
    })
    @RequestMapping(value = "/searchCarWithStatus", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<TreeCarVo>> searchCarWithStatus(Long entId,
                                                           @RequestParam(defaultValue = "false", required = false) Boolean recursion,
                                                           String name,
                                                           @RequestParam(defaultValue = "1", required = false) Integer mapType,
                                                           Long carFenceId) {
        TokenUser userToken = getTokenUser();
        return JsonResponseUtil.succ(carFenceBoundService.searchCarWithStatus(entId, recursion, name, mapType, carFenceId, userToken));
    }

    @Override
    public JsonResult<List<TreeCar>> searchCarWithStatusApi(@RequestParam("targetUserId") Long targetUserId,
                                                     @RequestParam(value = "recursion", defaultValue = "false") Boolean recursion,
                                                     @RequestParam("name") String name,
                                                     @RequestParam(value = "mapType", defaultValue = "1") Integer mapType,
                                                     @RequestParam("carFenceId") Long carFenceId){
        JsonResult<List<TreeCarVo>> listJsonResult = this.searchCarWithStatus(targetUserId, recursion, name, mapType, carFenceId);
        return JsonResponseUtil.succ(
                listJsonResult
                        .getData()
                        .stream()
                        .map(vo->BeanUtil.copyToEntity(vo, TreeCar.class))
                        .collect(Collectors.toList())
        );
    }

    /**
     * 获取绑定围栏的用户-车辆分组
     * <br/> 默认取第一个分组前20个数据
     * @Date: 2021/2/20  11:00
     */
    @ApiOperation("获取围栏关联的车辆分组数据 APP")
    @GetMapping("/getBoundGroup")
    public JsonResult<List<GroupFenceBoundVo>> getBoundGroup(GroupFenceBoundDto req) {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(carFenceBoundService.getBoundGroup(req, user));
    }

    /**
     * 获取围栏下用户绑定的所有车辆及状态信息
     * @author saiuna
     * @Date: 2021/2/23  16:33
     */
//    @ApiOperation(value = "获取围栏下用户绑定的所有车辆及状态信息")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "carFenceId", value = "围栏ID"),
//            @ApiImplicitParam(name = "targetUserId", value = "目标用户ID"),
//            @ApiImplicitParam(name = "mapType", value = "地图类型"),
//            @ApiImplicitParam(name = "search", value = "搜索条件")
//    })
//    @GetMapping("/getCarByFence")
//    public JsonResult<List<CarVo>> getCarByFence(@RequestParam Long carFenceId, @RequestParam Long targetUserId, Integer mapType, String search) {
//        User user = getUser();
//        if (!targetUserId.equals(user.getUserId()) && !user.getUserType().equals(UserConstant.ACCOUNT_ADMIN)) {
//            /**鉴权*/
//            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_AGENT, targetUserId);
//        }
//        return JsonResponseUtil.succ(carFenceBoundService.getCarByFenceIdAndUserId(targetUserId, carFenceId, mapType, search));
//    }


    @ApiOperation("批量绑定车辆")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceId", value = "围栏Id", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "carIds", value = "车辆Id，多车辆用，隔开", required = true, dataType = "String")
    })
    @OperationLog(module = BusinessType.FENCE, action = OperationType.UPDATE)
    @RequestMapping(value = "/boundBatch" , method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> boundBatch(@RequestParam Long carFenceId,@RequestParam String carIds) {
        TokenUser user = UserContextHolder.getCurrentUser().get();
        carFenceBoundService.boundBatch(carFenceId, carIds, user.getEntId());
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> boundBatchApi(Long carFenceId, String carIds, Long entId) {
        carFenceBoundService.boundBatch(carFenceId, carIds, entId);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("批量绑定电子围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceIds", value = "电子围栏id,多个逗号分隔", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "carId", value = "车辆Id", required = true, dataType = "Long")
    })
    @RequestMapping(value = "/boundBatchFence", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1001, columnKey = "carId")
    public JsonResult<Void> boundBatchFence(@RequestParam Long carId, @RequestParam String carFenceIds) {
        List<Long> carFenceIdArray = StringUtil.getLongList(carFenceIds);
        carFenceBoundService.boundBatchFence(carId, carFenceIdArray);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "批量解绑")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏ID"),
            @ApiImplicitParam(name = "carIds", value = "车辆ID，多个以逗号分隔")
    })
    @OperationLog(module = BusinessType.FENCE, action = OperationType.UPDATE)
    @RequestMapping(value = "/unBoundBatch", method = {RequestMethod.GET, RequestMethod.POST})
    @Override
    public JsonResult<Void> unBoundBatch(@RequestParam Long carFenceId, @RequestParam String carIds) {
        List<Long> carIdList=StringUtil.getLongList(carIds);
        carFenceBoundService.delAndSynForCarBatch(carFenceId, carIdList);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("批量解除绑定电子围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceIds", value = "电子围栏id,多个逗号分隔", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "carId", value = "车辆Id", required = true, dataType = "Long")
    })
    @RequestMapping(value = "/unBoundBatchFence", method = {RequestMethod.GET, RequestMethod.POST})
    @Override
    public JsonResult<Void> unBoundBatchFence(@RequestParam Long carId, @RequestParam String carFenceIds) {
        List<Long> carFenceIdList=StringUtil.getLongList(carFenceIds);
        carFenceBoundService.delBatchAndSyn(carId, carFenceIdList);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("根据用户id和车辆id获取车辆围栏绑定")
    public JsonResult<List<Long>> getCarFenceIdsByUserIdAndCarId(@RequestBody GetCarFenceIdsByUserIdAndCarIdDto getCarFenceIdsByUserIdAndCarIdDto) {
        TokenUser user = getTokenUser();
        Long carId = getCarFenceIdsByUserIdAndCarIdDto.getCarId();
        Long userId = getCarFenceIdsByUserIdAndCarIdDto.getUserId();
        Assert.notNull(carId,  DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        List<Long> carFenceIds = carFenceBoundService.getCarFenceIdsByUserIdAndCarId(userId, carId);
        return JsonResponseUtil.succ(carFenceIds);
    }

    @Override
    @ApiOperation("批量删除车辆围栏绑定")
    public JsonResult<Void> delBatchAndSyn(@RequestBody DelBatchAndSynDto delBatchAndSynDto) {
        TokenUser user = getTokenUser();
        Long carId = delBatchAndSynDto.getCarId();
        List<Long> ids = delBatchAndSynDto.getIds();
        Assert.notNull(carId,  DetailedErrorType.PARAM_IS_NULL);
        Assert.notEmptyCollect(ids, DetailedErrorType.PARAM_IS_NULL);
        carFenceBoundService.delBatchAndSyn(carId, ids);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("根据车辆电子围栏id分组查询")
    public JsonResult<List<CarFenceStaDto>> groupByCarFenceId(@RequestBody List<Long> carFenceIds) {
        List<CarFenceSta> carFenceStaes=carFenceBoundService.groupByCarFenceId(carFenceIds);
        List<CarFenceStaDto> dtoList = CarFenceStaConvertor.INSTANCE.toDtoList(carFenceStaes);
        return JsonResponseUtil.succ(dtoList);
    }
}
