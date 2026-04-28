package com.swd.ljdw.alarm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.swd.ljdw.alarm.entity.po.StealIntervals;
import com.swd.ljdw.alarm.service.StealIntervalsService;
import com.swd.ljdw.api.feign.alarm.RemoteStealIntervalsService;
import com.swd.ljdw.api.pojo.alarm.RemoteStealIntervals;
import com.swd.ljdw.api.pojo.alarm.StealIntervalsReqDto;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description StealIntervalsController
 * @Author wangyi
 * @Date 2024-11-02
 */
@Api("偷油记录")
@RestController
@RequestMapping(RemoteStealIntervalsService.PATH)
public class StealIntervalsController extends AbstractController implements RemoteStealIntervalsService {
    @Autowired
    private StealIntervalsService stealIntervalsService;
    
    @Override
    public JsonResult<List<RemoteStealIntervals>> getStealIntervalsByImeiFeign(@RequestBody StealIntervalsReqDto dto) {
        String imei = dto.getImei();
        String startTime = dto.getStartTime();
        String endTime = dto.getEndTime();
        Assert.isNotBank(imei, DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(endTime, DetailedErrorType.PARAM_IS_NULL);
        
        // 在归档数据库查询偷油归档数据
        LambdaQueryWrapper<StealIntervals> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StealIntervals::getImei, imei)
                .gt(StealIntervals::getEndTime, startTime)
                .lt(StealIntervals::getStartTime, endTime);
        return JsonResponseUtil.succ(stealIntervalsService.getList(wrapper));
    }
}
