package com.swd.ljdw.user.controller;

import com.swd.ljdw.api.feign.user.RemoteAssetsDailyRecordService;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordCountResDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordInsertReqDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordReqDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.service.AssetsDailyRecordService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zcone
 */
@Api(tags = "资产每日记录信息")
@RestController
@RequestMapping(RemoteAssetsDailyRecordService.PATH)
public class KingmedAssetsDailyRecordController implements RemoteAssetsDailyRecordService {

    @Autowired
    private AssetsDailyRecordService assetsDailyRecordService;

    @Override
    @GetMapping("/getRecord")
    public JsonResult<AssetsDailyRecordResDto> getRecord(String imei, String today) {
        AssetsDailyRecordResDto assetsDailyRecordResDto = assetsDailyRecordService.getRecord(imei, today);
        return JsonResponseUtil.succ(assetsDailyRecordResDto);
    }

    @Override
    @PostMapping("/update")
    public JsonResult<Void> update(AssetsDailyRecordReqDto assetsDailyRecordReqDto) {
        assetsDailyRecordService.update(assetsDailyRecordReqDto);
        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping("/getNotAllocatedCount")
    public JsonResult<AssetsDailyRecordCountResDto> getNotAllocatedCount(String imei, String startDate, String endDate) {
        AssetsDailyRecordCountResDto assetsDailyRecordCountResDto = assetsDailyRecordService.getNotAllocatedCount(imei, startDate, endDate);
        return JsonResponseUtil.succ(assetsDailyRecordCountResDto);
    }

    @Override
    @PostMapping("/insertBatch")
    public JsonResult<Void> insertBatch(AssetsDailyRecordInsertReqDto assetsDailyRecordInsertReqDto) {
        assetsDailyRecordService.insertBatch(assetsDailyRecordInsertReqDto);
        return JsonResponseUtil.succ();
    }

}
