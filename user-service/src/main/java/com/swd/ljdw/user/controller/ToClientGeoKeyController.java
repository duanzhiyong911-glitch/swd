package com.swd.ljdw.user.controller;


import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.entity.dto.geoKey.ToClientGeoKeyRequestDto;
import com.swd.ljdw.user.entity.pojo.geoKey.ToClientGeoKey;
import com.swd.ljdw.user.service.ToClientGeoKeyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


/**
 * @Description C端APP-轨迹
 * @Author ldy
 * @Since 2022/11/15 10:34
 */
@Api(tags = "C端APP-轨迹")
@RestController
@RequestMapping("/toClient/geoKey")
public class ToClientGeoKeyController extends AbstractController {


    @Autowired
    private ToClientGeoKeyService toClientGeoKeyService;


    /**
     * 获取地址解析key
     */
    @ApiOperation("获取地址解析key")
    @PostMapping(value = "/findAvailableGeoKey")
    public JsonResult<List<ToClientGeoKey>> getAvailableGeoKey(@RequestBody ToClientGeoKeyRequestDto toClientGeoKeyRequestDto) {
        ToClientGeoKey geoKey = toClientGeoKeyService.getForClient(toClientGeoKeyRequestDto);
        List<ToClientGeoKey> geoKeys = new ArrayList<>();
        geoKeys.add(geoKey);
        return JsonResponseUtil.succ(geoKeys);
    }


}
