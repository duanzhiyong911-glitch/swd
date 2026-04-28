package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.commons.constant.DataSizeConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.VideoDataDetailTypeEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.VideoDataRechargeBatch;
import com.swd.ljdw.device.entity.dto.req.BandwidthRechargeQueryDto;
import com.swd.ljdw.device.entity.dto.res.*;
import com.swd.ljdw.device.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/data")
@Api(tags = "带宽流量")
public class BandwidthController {

    @Autowired
    private VideoDataMonthStatService videoDataMonthStatService;

    @Autowired
    private VideoDataDayStatService videoDataDayStatService;

    @Autowired
    private VideoDataRechargeBatchService videoDataRechargeBatchService;

    @Autowired
    private VideoDataDetailService videoDataDetailService;

    @Autowired
    private VideoDataService videoDataService;

    /**
     * 带宽流量统计分页
     */
    @ApiOperation("带宽流量统计分页")
    @PostMapping("/statPageList")
    public JsonResult<List<BandwidthStatVO>> statPageList(@RequestBody BandwidthStatDto req, @GetSassTokenUser TokenUser user) {
        Page<BandwidthStatVO> page = videoDataMonthStatService.getBandwidthStatList(user, req);
        return JsonResponseUtil.succ(page.getRecords(), (int) page.getTotal(), (int) page.getCurrent(), (int) page.getSize());
    }

    /**
     * 带宽流量明细
     */
    @ApiOperation("带宽流量明细")
    @PostMapping("/dataDetail")
    public JsonResult<List<BandwidthDetailVO>> dataDetail(@RequestBody BandwidthDetailDto req) {
        List<BandwidthDetailVO> result = videoDataDayStatService.queryByCarId(req);
        return JsonResponseUtil.succ(result);
    }

    /**
     * 带宽流量批次分页
     */
    @ApiOperation("带宽流量批次分页")
    @PostMapping("/rechargeBatchPageList")
    public JsonResult<List<VideoDataRechargeBatch>> rechargeBatchPageList(@RequestBody BandwidthBatchDto req) {
        Page<VideoDataRechargeBatch> page = videoDataRechargeBatchService.getBandwidthBatchList(req);
        return JsonResponseUtil.succ(page.getRecords(), (int) page.getTotal(), req);
    }

    /**
     * 带宽流量批次详情分页
     */
    @ApiOperation("带宽流量批次详情分页")
    @PostMapping("/rechargeBatchDetailPageList")
    public JsonResult<List<BandwidthBatchDetailVO>> rechargeBatchDetailPageList(@RequestBody BandwidthBatchDetailDto req) {
        // 先查询批次信息
        VideoDataRechargeBatch batch = videoDataRechargeBatchService.getById(req.getBatchId());
        if (batch == null || StringUtils.isBlank(batch.getCarIds())) {
            return JsonResponseUtil.succ(new ArrayList<>());
        }
        List<Long> carIds = Arrays.stream(batch.getCarIds().split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());

        Page<BandwidthBatchDetailVO> page = videoDataDetailService.getBandwidthBatchDetailList(req, carIds);
        return JsonResponseUtil.succ(page.getRecords(), (int) page.getTotal(), req);
    }

    /**
     * 流量充值/回收批量添加设备
     */
    @ApiOperation("流量充值/回收批量添加设备")
    @PostMapping("/rechargePageList")
    public JsonResult<List<BandwidthRechargeQueryVO>> rechargePageList(@RequestBody BandwidthRechargeQueryDto req) {
        List<BandwidthRechargeQueryVO> result = videoDataMonthStatService.getBandwidthRechargeList(req.getImeis());
        return JsonResponseUtil.succ(result);
    }

    /**
     * 流量充值/回收
     */
    @ApiOperation("流量充值/回收")
    @PostMapping("/recharge")
    public JsonResult recharge(@RequestBody BandwidthRechargeDto req, @GetSassTokenUser TokenUser user) {
        List<Long> carIds = req.getBandwidthRecharge().stream().map(BandwidthRecharge::getCarId).collect(Collectors.toList());
        List<String> imeis = req.getBandwidthRecharge().stream().map(BandwidthRecharge::getImei).collect(Collectors.toList());
        Map<String, Double> imeiDataSizeMap = req.getBandwidthRecharge().stream()
                .collect(Collectors.toMap(
                        BandwidthRecharge::getImei,
                        BandwidthRecharge::getDataSize,
                        (existing, replacement) -> existing
                ));

        if (CollectionUtils.isEmpty(carIds) || CollectionUtils.isEmpty(imeis)) {
            return JsonResponseUtil.fail(ErrorTranslateCode.CAR_ID_ISNULL);
        }

        if (imeis.size() > 1000) {
            return JsonResponseUtil.fail(ErrorTranslateCode.DEVICE_COUNT_EXCEEDS_LIMIT_1000);
        }

        if (req.getRechargeType() == VideoDataDetailTypeEnum.RECYCLE.getType()) {
            List<BandwidthRechargeQueryVO> bandwidthRechargeList = videoDataMonthStatService.getBandwidthRechargeList(imeis);
            if (CollectionUtils.isEmpty(bandwidthRechargeList)) {
                return JsonResponseUtil.fail(ErrorTranslateCode.PARAMETER_ERROR);
            }
            for (BandwidthRechargeQueryVO bandwidthRecharge : bandwidthRechargeList) {
                String imei = bandwidthRecharge.getImei();
                Double dataSize = imeiDataSizeMap.get(imei);
                if (bandwidthRecharge.getRestOfDataBin() < (long) Math.ceil(dataSize * DataSizeConstant.ONE_GB)) {
                    return JsonResponseUtil.fail(ErrorTranslateCode.DEVICE_BANDWIDTH_RECLAIM_OVERFLOW);
                }
            }
        }

        //批次表插入
        Long batchId = videoDataRechargeBatchService.insert(req, user);

        //详情表插入
        videoDataDetailService.insert(req, user, batchId);

        //日/月统计表插入
        videoDataService.statDayAndMonth(carIds, DateTimeUtil.getUTCNowTime());

        return JsonResponseUtil.succ();
    }
}
