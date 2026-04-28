package com.swd.ljdw.location.controller;

import com.swd.ljdw.location.elasticjob.handler.OilVolumeStatFilingJobHandler;
import com.swd.ljdw.location.entity.dto.business.OilStatTaskMsg;
import com.swd.ljdw.location.util.LogUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author ch
 * @since 2024-03-13
 */
@Api(tags = "油量归档手动触发器")
@RestController
@RequestMapping("/oilVolume")
public class OilVolumeAnalysisController {
    @Autowired
    private OilVolumeStatFilingJobHandler oilVolumeStatFilingJob;


    @ApiOperation("油量统计归档手动触发-批量归档")
    @PostMapping("/triggerOilArchiving")
    public String triggerOilArchiving(@RequestBody OilStatTaskMsg oilStatTaskMsg) {
        oilVolumeStatFilingJob.oilVolumeStatTaskHandler(oilStatTaskMsg);
        LogUtil.info("===油量统计归档手动触发===");
        return "success";
    }

    @ApiOperation("油量统计归档手动触发-单设备")
    @PostMapping("/singleTriggerOil")
    public String singleTriggerOil(@RequestBody OilStatTaskMsg oilStatTaskMsg) {
        oilVolumeStatFilingJob.sendOilStatTask(oilStatTaskMsg);
        LogUtil.info("===油量统计归档手动触发===");
        return "success";
    }
}
