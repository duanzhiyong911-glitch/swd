package com.swd.ljdw.general.feign.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.general.PositionDistance;
import com.swd.ljdw.api.pojo.general.qimen.RemoteImeiTrail;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.api.pojo.location.mileage.RemoteMileageStaByDayDto;
import com.swd.ljdw.api.pojo.location.mileage.StatusStaOverview;
import com.swd.ljdw.api.pojo.location.mileage.StatusStaOverviewReqDto;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceReq;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceResult;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteStopDetailDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteStopDetailVo;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.general.convertor.ImeiTrailConvertor;
import com.swd.ljdw.general.entity.api.qimen.ImeiTrail;

import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.CarPowerStatisticsVo;
import com.swd.ljdw.general.entity.pojo.Position;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsVo;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.util.BeanUtil;
import com.swd.ljdw.general.util.HttpClientUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Service
public class PositionServiceImpl implements PositionService {

    @Autowired
    private RemotePositionService remotePositionService;

    @Override
    public List<Position> getByImeiAndTime(String imei, String startTime, String endTime, Integer mapType) {
        JsonResult<List<PositionDto>> jsonResult = remotePositionService.getByImeiAndTime(imei, startTime, endTime, mapType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, Position.class))
                .orElse(null);
    }

    @Override
    public List<MileageDaySta> mileageStaByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond) {
        RemoteMileageStaByDayDto dto = new RemoteMileageStaByDayDto(carId, startTime, endTime, timeZoneSecond);
        JsonResult<List<MileageDaySta>> jsonResult = remotePositionService.mileageStaByDayFeign(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<StopDetail> getStopDetail(Long carId, String startTime, String endTime, Boolean acc, Integer rowCount, Integer pageNO, Integer stopInterval, Integer mapType) {
        RemoteStopDetailDto dto = new RemoteStopDetailDto(carId, startTime, endTime, acc, rowCount, pageNO, stopInterval, mapType);
        JsonResult<List<RemoteStopDetailVo>> jsonResult = remotePositionService.getStopDetailFeign(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, StopDetail.class))
                .orElse(null);
    }

    @Override
    public List<StatusStaOverview> getStaOverviewData(TokenUser user,List<CarDto> cars, String startTime, String endTime, Long diffDays) {
        StatusStaOverviewReqDto dto = new StatusStaOverviewReqDto();
        dto.setCars(BeanUtil.copyToList(cars, com.swd.ljdw.api.pojo.location.third.CarDto.class));
        dto.setStartTime(startTime);
        dto.setEndTime(endTime);
        dto.setDiffDays(diffDays);
        dto.setUser(user);
        JsonResult<List<StatusStaOverview>> jsonResult = remotePositionService.getStaOverviewDataFeign(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<CarPowerStatisticsVo> getCarPowerStatisticsByImei(Long carId, String startTime, String endTime, Integer mapType) {
        RemoteCarPowerStatisticsDto dto = new RemoteCarPowerStatisticsDto(carId, startTime, endTime, mapType);
        JsonResult<List<RemoteCarPowerStatisticsVo>> jsonResult = remotePositionService.getCarPowerStatisticsByImei(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, CarPowerStatisticsVo.class))
                .orElse(null);
    }
    
    @Override
    public List<MileageDaySta> mileageDaySta(String imei, String startTime, String endTime, int timeZoneSecond) {
        JsonResult<List<MileageDaySta>> mileageDayStas = remotePositionService.mileageDayStaFeign(imei, startTime, endTime, timeZoneSecond);
        return Optional.ofNullable(mileageDayStas)
                .map(JsonResult::getData)
                .orElse(new ArrayList<>());
    }
    
    @Override
    public List<ImeiTrail> batchGetImeiTrail(Set<String> imeiList, String startTime, String endTime, Integer mapType, Boolean filter) {
        JsonResult<List<RemoteImeiTrail>> imeiTrailJson = remotePositionService.batchGetImeiTrailFeign(imeiList, startTime, endTime, mapType, filter);
        return Optional.ofNullable(imeiTrailJson)
                .map(JsonResult::getData)
                .map(ImeiTrailConvertor.INSTANCE::remote2ImeiTrailList)
                .orElse(new ArrayList<>());
    }
    
    @Override
    public List<Position> getTaoBaoPosition(RemoteCarResDto car, String startTime, String endTime) {
        JsonResult<List<PositionDto>> positions = remotePositionService.getTaoBaoPositionFegin(car.getImei(), startTime, endTime);
        return Optional.ofNullable(positions)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, Position.class))
                .orElse(new ArrayList<>());
    }
    
    @Override
    public void queryHistoryExport(RemoteHistoryTraceReq historyTraceReq, TokenUser userDtoToken, HttpServletResponse response) {
        historyTraceReq.setUser(userDtoToken);
        JsonResult<RemoteHistoryTraceResult> result = remotePositionService.queryHistoryData(historyTraceReq);
        if (result == null || result.getData() == null) {
            return;
        }
        ExportExcelUtils.exportPosHisToExcel(response, result.getData().getTableHeads(), DateTimeUtil.getNowTimeyyyyMMdd(), result.getData().getResult());
    }

    @Override
    public List<Position> getLoadListByImeiAndTime(String imei, String startTime, String endTime, Integer mapType) {
        JsonResult<List<PositionDto>> positions = remotePositionService.getLoadListByImeiAndTimeFeign( imei,  startTime,
                 endTime,  mapType, null,null);
        return Optional.ofNullable(positions)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, Position.class))
                .orElse(new ArrayList<>());
    }

    /**
     * 根据OSM接口获取详细地址
     */
    @Override
    public String getAddressByOSM(Double lat, Double lon) {
        String url = String.format("%s?format=geocodejson&lat=%s&lon=%s", PlatformConstant.osmTakeAddressURL, lat, lon);
        String result = HttpClientUtil.sendGet(url);
        try {
            JSONObject jsonObject = JSON.parseObject(result);
            String label = jsonObject.getJSONArray("features").getJSONObject(0).getJSONObject("properties").getJSONObject("geocoding").getString("label");
            List<String> addr = Arrays.asList(label.split(","));
            Collections.reverse(addr);
            return addr.stream().map(v -> v.trim()).collect(Collectors.joining());
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("请求osm接口失败！");
        }
        return "";
    }

    @Override
    public List<PositionDistance> getByImeiAndTimeForDistanceSta(String imei, String startTime, String endTime, Integer mapType, Integer columnType) {
        JsonResult<List<PositionDistance>> jsonResult = remotePositionService.getByImeiAndTimeForDistanceSta(imei, startTime, endTime, mapType,columnType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
//                .map(val -> BeanUtil.copyToList(val, Position.class))
                .orElse(null);
    }

}
