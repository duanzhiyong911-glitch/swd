package com.swd.ljdw.location.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.api.feign.location.RemotePositionArchiveService;
import com.swd.ljdw.api.pojo.location.business.OverViewMileageReqDto;
import com.swd.ljdw.api.pojo.location.mileage.DataStatisticDto;
import com.swd.ljdw.api.pojo.location.position.PositionArchiveStatisticalDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.elasticjob.handler.PositionJobHandler;
import com.swd.ljdw.location.entity.dto.third.CommonBaseReq;
import com.swd.ljdw.location.entity.po.PositionArchive;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.service.PositionArchiveService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;


/**
 * 历史轨迹-归档数据
 *
 * @author saiuna
 * @date 2021-01-11 11:08:09
 */

@Slf4j
@Api(tags = "历史轨迹-归档数据")
@RestController
@RequestMapping("/position/archive")
public class PositionArchiveController extends AbstractController implements RemotePositionArchiveService {
    @Autowired
    private PositionArchiveService positionarchiveService;

    @Autowired
    private PositionArchiveService archiveService;
    @Autowired
    private PositionJobHandler positionJobHandler;
    @Qualifier("locationThreadPool")
    @Resource
    private ThreadPoolTaskExecutor locationthreadPoolTaskExecutor;
    @Autowired
    private CarService carService;

    /**
     * 列表
     * @author saiuna
     * @date 2021-01-11 11:08:09
     */
    @ApiOperation(value = "列表")
    @ApiImplicitParam(name = "params", value = "参数map")
    @GetMapping("/list")
    public JsonResult<List<PositionArchive>> list(@RequestParam Map<String, Object> params){
        if (params == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
       List<PositionArchive> list = positionarchiveService.getList(params);
        return JsonResponseUtil.succ(list);
    }


    @ApiOperation(value = "根据用户查询里程信息")
    @PostMapping("/getOverViewMieageByUser")
    public JsonResult<DataStatisticDto> getOverViewMieageByUser(@RequestBody OverViewMileageReqDto reqDto) {
        CommonBaseReq commonBaseReq = BeanUtil.copyProperties(reqDto, CommonBaseReq.class);
        List<String> imeis = reqDto.getImeis();
        DataStatisticDto overViewMieageByUser = archiveService.getOverViewMieageByUser(commonBaseReq, imeis);
        return JsonResponseUtil.succ(overViewMieageByUser);
    }

    @ApiOperation(value = "全量手动触发里程统计逻辑")
    @PostMapping("/calcPositionOverViewByDay")
    public JsonResult<String> calcPositionOverViewByDay(){
        locationthreadPoolTaskExecutor.submit(()->{
            long start = System.currentTimeMillis();
            positionJobHandler.calcPositionOverViewByDay();
            long end = System.currentTimeMillis();
            log.info(CharSequenceUtil.format("calcPositionOverViewByDay-运行统计 归档！耗时：{}毫秒",(end-start)));
        });
        return JsonResponseUtil.succ("success");
    }

    @ApiOperation(value = "指定时间对所有用户设备进行归档")
    @PostMapping("/calcPositionOverViewByTime")
    public JsonResult<String> calcPositionOverViewByTime(@RequestParam("time") String time){
        if (CharSequenceUtil.isBlank(time)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        locationthreadPoolTaskExecutor.submit(()->{
            long start = System.currentTimeMillis();
            positionJobHandler.calcPositionOverViewByDay(time);
            long end = System.currentTimeMillis();
            log.info(CharSequenceUtil.format("calcPositionOverViewByTime-运行统计 归档！耗时：{}毫秒",(end-start)));
        });
        return JsonResponseUtil.succ("success");
    }


    /**
     * 该方法会对归档表进行检查,所以相对单纯的全局归档会耗时更长
     *
     * 批量检查设备在指定时间是否归档
     * 检查后仅对未归档设备进行归档
     * @param time
     * @return
     */
    @ApiOperation(value = "全局检查激活设备指定时间未归档设备进行归档")
    @PostMapping("/fixDeviceCheckIsArchive")
    public JsonResult<String> fixDeviceCheckIsArchive(@RequestParam String time){
        if (CharSequenceUtil.isBlank(time)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        locationthreadPoolTaskExecutor.submit(()->{
            long start = System.currentTimeMillis();
            positionJobHandler.calcPositionOverViewByCheckIsArchive(time);
            long end = System.currentTimeMillis();
            log.info(CharSequenceUtil.format("fixDeviceCheckIsArchive-运行统计 归档！耗时：{}毫秒",(end-start)));
        });
        return JsonResponseUtil.succ("success");
    }


    @ApiOperation(value = "指定IMEI手动触发里程统计逻辑")
    @PostMapping("/queryCalcPosition")
    public JsonResult<String> queryCalcPosition(@RequestParam String imei,@RequestParam String time){
        locationthreadPoolTaskExecutor.submit(()->{
            long start = System.currentTimeMillis();
            CarDto carDto = carService.getByImei(imei);
            List<CarDto> carDtoList = Lists.newArrayList();
            carDtoList.add(carDto);
            positionJobHandler.queryCalcPosition(carDtoList, time);
            long end = System.currentTimeMillis();
            log.info(CharSequenceUtil.format("queryCalcPosition-运行统计 归档！耗时：{}毫秒,imei:{},time:{}",(end-start),imei,time));
        });
        return JsonResponseUtil.succ("success");
    }

    @PostMapping ("/queryStatisticalPositionArchive")
    public JsonResult<List<PositionArchiveStatisticalDto>> queryStatisticalPositionArchive (@RequestBody OverViewMileageReqDto reqDto) {

        return JsonResponseUtil.succ(archiveService.queryStatisticalPositionArchive(reqDto));
    }
}
