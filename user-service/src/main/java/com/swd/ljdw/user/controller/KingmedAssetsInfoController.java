package com.swd.ljdw.user.controller;

import com.swd.ljdw.api.feign.device.RemoteSearchService;
import com.swd.ljdw.api.feign.user.RemoteAssetsInfoService;
import com.swd.ljdw.api.pojo.user.assets.AssetsInfoResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsInfoVo;
import com.swd.ljdw.user.service.AssetsInfoService;
import com.swd.ljdw.user.util.BeanUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zcone
 */
@Api(tags = "资产信息")
@RestController
@RequestMapping(RemoteAssetsInfoService.PATH)
public class KingmedAssetsInfoController implements RemoteAssetsInfoService {

    @Autowired
    private AssetsInfoService assetsInfoService;

    @Override
    @GetMapping(value = "/getAssetsInfo")
    public JsonResult<AssetsInfoResDto> getAssetsInfo(String imei) {
        AssetsInfoVo assetsInfo = assetsInfoService.getAssetsInfo(imei);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(assetsInfo, AssetsInfoResDto.class));
    }

}
