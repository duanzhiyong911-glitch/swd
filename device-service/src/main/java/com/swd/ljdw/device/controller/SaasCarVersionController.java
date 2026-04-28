package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.api.feign.device.RemoteSaasCarVersionService;
import com.swd.ljdw.api.pojo.device.RemoteSaasCarVersion;
import com.swd.ljdw.api.pojo.device.RemoteUpdateSassCarVersionDto;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.res.CarBriefInfoResDto;
import com.swd.ljdw.device.entity.dto.res.GetCarVersionResDto;
import com.swd.ljdw.device.entity.dto.res.GetCarVersionStatisticsResDto;
import com.swd.ljdw.device.entity.po.SaasCarVersion;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.SaasCarVersionService;
import com.swd.ljdw.device.util.BeanUtil;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@RestController
@RequestMapping(RemoteSaasCarVersionService.PATH)
public class SaasCarVersionController extends AbstractController implements RemoteSaasCarVersionService {

    @Autowired
    private SaasCarVersionService saasCarVersionService;

    @Autowired
    private CarService carService;

    @ApiOperation("服务版本")
    @GetMapping("/getCarVersion")
    public JsonResult<GetCarVersionResDto> getCarVersion(@RequestParam Long carId) {
        return JsonResponseUtil.succ(saasCarVersionService.getCarVersion(getTokenUser(), carId));
    }

    @ApiOperation("服务版本")
    @GetMapping("/getCarVersionStatistics")
    public JsonResult<GetCarVersionStatisticsResDto> getCarVersionStatistics() {
        return JsonResponseUtil.succ(saasCarVersionService.getCarVersionStatistics());
    }

    @Override
    public JsonResult<RemoteSaasCarVersion> getByCarId(Long carId) {
        LambdaQueryWrapper<SaasCarVersion> query = Wrappers.lambdaQuery(SaasCarVersion.class)
                .eq(SaasCarVersion::getCarId, carId)
                .eq(SaasCarVersion::getDeleted, YesOrNoConstant.NO);
        SaasCarVersion carVersion = saasCarVersionService.getOne(query);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carVersion, RemoteSaasCarVersion.class));
    }

    @Override
    public JsonResult<RemoteSaasCarVersion> getByCarIdAndVersionId(Long carId, Long versionId) {
        LambdaQueryWrapper<SaasCarVersion> query = Wrappers.lambdaQuery(SaasCarVersion.class)
                .eq(SaasCarVersion::getCarId, carId)
                .eq(SaasCarVersion::getVersionId, versionId);
        SaasCarVersion carVersion = saasCarVersionService.getOne(query);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carVersion, RemoteSaasCarVersion.class));
    }

    @Override
    public JsonResult<List<RemoteSaasCarVersion>> listCarVersionByCarId(Long carId) {
        LambdaQueryWrapper<SaasCarVersion> query = Wrappers.lambdaQuery(SaasCarVersion.class)
                .eq(SaasCarVersion::getCarId, carId);
        List<SaasCarVersion> carVersion = saasCarVersionService.list(query);
        return JsonResponseUtil.succ(BeanUtil.copyToList(carVersion, RemoteSaasCarVersion.class));
    }


    @Override
    public JsonResult<Boolean> exist(Long versionId) {
        LambdaQueryWrapper<SaasCarVersion> query = Wrappers.lambdaQuery(SaasCarVersion.class)
                .eq(SaasCarVersion::getVersionId, versionId)
                .eq(SaasCarVersion::getDeleted, YesOrNoConstant.NO);
        long count = saasCarVersionService.count(query);
        return JsonResponseUtil.succ(count > 0);
    }

    @Override
    public JsonResult<List<Long>> getCarIdsByEntId(Long entId) {
        List<CarBriefInfoResDto> deviceByEnt = carService.getDeviceByEnt(entId);
        if (CollectionUtils.isEmpty(deviceByEnt)){
            return JsonResponseUtil.succ(Collections.emptyList());
        }
        return JsonResponseUtil.succ(deviceByEnt
                .stream()
                .map(CarBriefInfoResDto::getCarId)
                .collect(Collectors.toList()));
    }

    @Override
    public JsonResult<Void> updateSassCarVersionId(RemoteUpdateSassCarVersionDto dto) {
        saasCarVersionService.updateSassCarVersionId(dto);
        return JsonResponseUtil.succ();
    }
}
