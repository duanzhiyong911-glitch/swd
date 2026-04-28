package com.swd.ljdw.alarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.alarm.entity.dto.req.*;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceVo;
import com.swd.ljdw.alarm.entity.dto.res.ToClientAreaVo;
import com.swd.ljdw.alarm.entity.po.Area;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.entity.po.ToClientUser;
import com.swd.ljdw.alarm.service.AreaService;
import com.swd.ljdw.alarm.service.CarFenceBoundService;
import com.swd.ljdw.alarm.service.CarFenceService;
import com.swd.ljdw.alarm.service.ToClientUserService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.alarm.util.HMapUtils;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * C端APP-围栏
 *
 * @author icxx
 * @version 1.0
 * @since 2022 -11-15 09:59:01
 */
@Api(tags = "C端APP-围栏")
@RestController
@RequestMapping("/toClient/carFence")
public class ToClientCarFenceController extends AbstractController {

    @Autowired
    private CarFenceService carFenceService;
    @Autowired
    private CarFenceBoundService carFenceBoundService;
    @Autowired
    private AreaService areaService;
    @Autowired
    private ToClientUserService toClientUserService;

    /***
     * 根据用户id分页查询
     * @param carFenceVo 电子围栏入参
     * @return car fence list
     */
    @ApiOperation("获取围栏列表（带围栏所有信息）")
    @PostMapping(value = "/getCarFenceList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<CarFence>> getCarFenceList(@RequestBody CarFenceDto carFenceVo) {
        ToClientUser user = getToClientUser();
        carFenceVo.setObjectId(user.getUserId());
        carFenceVo.setUserType(user.getUserType());
        // C端新接口不需要用version做版本控制
        carFenceVo.setTypes(null);
        Integer carFenceListCount = carFenceService.getCarFenceListCountFeign(carFenceVo);
        List<CarFence> carFenceList = new ArrayList<>();
        if (carFenceListCount > 0) {
            IPage<CarFenceVo> carFencePage = carFenceService.getCarFenceList(carFenceVo);
            carFenceList = BeanUtil.copyToList(carFencePage.getRecords(), CarFence.class);
        }
        return JsonResponseUtil.succ(carFenceList, carFenceListCount);
    }

    /**
     * 编辑围栏
     *
     * @param carFenceEditDto 编辑编辑实体
     * @return the json result
     */
    /* 修改 */
    @ApiOperation("编辑围栏")
    @PostMapping("/updateFence")
    public JsonResult<String> updateFence(@RequestBody CarFenceEditDto carFenceEditDto) {
        ToClientUser userToken = getToClientUser();
                // 校验
        Assert.notNull(carFenceEditDto.getCarFenceId(), DetailedErrorType.PARAM_IS_NULL);

        CarFence carFence = BeanUtil.copyToEntity(carFenceEditDto, CarFence.class);
        Integer mapType = carFenceEditDto.getMapType();
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        carFenceService.update(getTokenUser(), carFence, mapType, userToken.getLang());
        return JsonResponseUtil.succ();
    }

    /**
     * 新增围栏
     *
     * @param carFenceEditDto  编辑编辑实体
     * @return the json result
     */
    @ApiOperation("新增围栏")
    @PostMapping("/addFence")
    public JsonResult<CarFenceEditDto> add(@RequestBody CarFenceEditDto carFenceEditDto) {
        ToClientUser userToken = getToClientUser();
        CarFence carFence = BeanUtil.copyToEntity(carFenceEditDto, CarFence.class);
        Long deptId = carFence.getObjectId() == null ? userToken.getUserId() : carFence.getObjectId();
        ToClientUser toClientUser = toClientUserService.getByUserId(deptId);
        //carFence.setUserType(toClientUser == null ? UserConstant.ACCOUNT_CAR : toClientUser.getUserType());
        carFence.setObjectId(deptId);
        Integer mapType = carFenceEditDto.getMapType();
        Long insert = carFenceService.insert(getTokenUser(), carFence, mapType, userToken.getLang());

        CarFenceEditDto carFenceResult = new CarFenceEditDto();
        carFenceResult.setCarFenceId(insert);
        return JsonResponseUtil.succ(carFenceResult);
    }

    @ApiOperation("取消关联围栏（批量）")
    @PostMapping("/batchUnBoundFence")
    public JsonResult<String> batchUnBoundFence(@RequestBody ToClientCarFenceBoundDto carFenceBoundDto) {
        ToClientUser user = getToClientUser();
        Long carId = carFenceBoundDto.getCarId();
        String carFenceIds = carFenceBoundDto.getCarFenceIds();
        /* 校验 */
        Assert.notNull(carId,  DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(carFenceIds, DetailedErrorType.PARAM_IS_NULL);
        List<Long> carFenceIdArray = StringUtil.getLongList(carFenceIds);
        carFenceBoundService.delBatchAndSyn(carId, carFenceIdArray);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("关联围栏（批量）")
    @PostMapping("/batchBoundFence")
    public JsonResult<String> batchBoundFence(@RequestBody ToClientCarFenceBoundDto carFenceBoundDto) {
        ToClientUser user = getToClientUser();
        Long carId = carFenceBoundDto.getCarId();
        String carFenceIds = carFenceBoundDto.getCarFenceIds();
        // 校验
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(carFenceIds,  DetailedErrorType.PARAM_IS_NULL);
        List<Long> carFenceIdArray = StringUtil.getLongList(carFenceIds);
        //批量绑定，todo  如果有一个已经绑定，抛出异常，这样是否合适？
        carFenceBoundService.boundBatchFence(carId, carFenceIdArray);
        return JsonResponseUtil.succ();
    }


    /**批量删除*/
    @ApiOperation("删除围栏（批量）")
    @PostMapping("/batchDelFence")
    public JsonResult delBatch(@RequestBody ToClientCarFenceDto carFenceDto) {
        ToClientUser userToken = getToClientUser();
        String carFenceIds = carFenceDto.getCarFenceIds();

        Assert.hasLength(carFenceIds, DetailedErrorType.PARAM_IS_NULL);

        List<String> idList = new ArrayList<String>(Arrays.asList(carFenceIds.split(",")));
        for (String string : idList) {
            carFenceService.delAndSyn(Long.parseLong(string));
        }

        return JsonResponseUtil.succ();

    }
    @ApiOperation("获取区域围栏可选择区域列表")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "level", value = "0 国家， 1 省， 2 市  3 县", dataType = "Integer", required = true),
            @ApiImplicitParam(name = "parent", value = "父级行政编码", dataType = "String", required = true)
    })
    @GetMapping("/getAreaData")
    public JsonResult<List<ToClientAreaVo>> getBaseData(Integer level, String parent) {
        ToClientUser userToken = getToClientUser();
        String lang = userToken.getLang();
        if (level == null && StringUtil.isBlank(parent)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        Map<String, Object> map = new HMapUtils().put("level", level).put("parent", parent);
        List<Area> list = areaService.getBaseByMap(map);
        Collections.sort(list, new Comparator<Area>() {
            @Override
            public int compare(Area o1, Area o2) {
                return o1.getInitial().compareTo(o2.getInitial()) ;
            }
        });
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, ToClientAreaVo.class));
    }

    @ApiOperation("新增围栏并绑定设备关联（国际1.0）")
    @PostMapping("/abroad/addFence")
    public JsonResult abroadAddFence(@RequestBody AbroadCarFenceEditDTO carFenceDto) {
        ToClientUser userToken = getToClientUser();
        Integer carId = carFenceDto.getCarId();
        // 校验
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        CarFence carFence = BeanUtil.copyToEntity(carFenceDto, CarFence.class);
        Long userId = carFence.getObjectId() == null ? userToken.getUserId() : carFence.getObjectId();
        ToClientUser toClientUser = toClientUserService.getByUserId(userId);
        //carFence.setUserType(toClientUser == null ? UserConstant.ACCOUNT_CAR : toClientUser.getUserType());
        carFence.setObjectId(userId);
        Long carFenceId = carFenceService.insert(getTokenUser(), carFence, null, userToken.getLang());
        // 围栏绑定设备关联
        List<Long> carFenceIds = new ArrayList<>();
        carFenceIds.add(carFenceId);
        carFenceBoundService.boundBatchFence(Long.valueOf(carId), carFenceIds);
        return JsonResponseUtil.succ();
    }

}
