package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordCountResDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordInsertReqDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordReqDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteAssetsDailyRecordService.PATH)
public interface RemoteAssetsDailyRecordService {

    String PATH = "/assetsDailyRecord";

    /**
     * 获取资产每日记录信息
     * @param imei imei号
     * @param today 日期
     * @return AssetsDailyRecordResDto
     */
    @GetMapping("/getRecord")
    JsonResult<AssetsDailyRecordResDto> getRecord(@RequestParam("imei") String imei, @RequestParam("today") String today);

    /**
     * 更新资产每日记录信息
     * @param assetsDailyRecordReqDto 资产每日记录信息入参
     */
    @PostMapping("/update")
    JsonResult<Void> update(@RequestBody AssetsDailyRecordReqDto assetsDailyRecordReqDto);

    /**
     * 获取未分配数量
     * @param imei imei号
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return AssetsDailyRecordCountResDto
     */
    @GetMapping("/getNotAllocatedCount")
    JsonResult<AssetsDailyRecordCountResDto> getNotAllocatedCount(@RequestParam("imei") String imei, @RequestParam("startDate") String startDate, @RequestParam("endDate") String endDate);

    /**
     * 批量插入资产每日记录信息
     * @param assetsDailyRecordInsertReqDto 资产每日记录信息新增入参
     */
    @PostMapping("/insertBatch")
    JsonResult<Void> insertBatch(@RequestBody AssetsDailyRecordInsertReqDto assetsDailyRecordInsertReqDto);

}