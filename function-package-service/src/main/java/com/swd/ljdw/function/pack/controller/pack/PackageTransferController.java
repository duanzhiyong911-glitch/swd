package com.swd.ljdw.function.pack.controller.pack;

import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.OldEquipmentMarginVo;
import com.swd.ljdw.function.pack.service.PackageTransferService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author yanzu
 * @description 套餐转移
 * @create 2023-08-24 15:21
 **/
@Api(tags = "套餐转移")
@RestController
@RequestMapping("/packageTransfer")
public class PackageTransferController extends AbstractController {

    @Autowired
    private PackageTransferService packageTransferService;

    @ApiOperation("获取旧设备功能余量")
    @GetMapping(value = "/getOldEquipmentMargin", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<OldEquipmentMarginVo>> getOldEquipmentMargin(@RequestParam String imei) {
        TokenUser user = getTokenUser();
        Assert.notNull(imei, DetailedErrorType.PARAM_IS_NULL);
        packageTransferService.verificationImei(user,imei,DetailedErrorType.DATA_NOT_EXISTS);
        List<OldEquipmentMarginVo> list = packageTransferService.getOldEquipmentMargin(imei);
        return JsonResponseUtil.succ(list);
    }


//    @ApiOperation("余量转移")
//    @PostMapping(value = "/transfer", produces = MediaType.APPLICATION_JSON_VALUE)
//    public JsonResult transfer(@RequestBody PackageTransferDTO dto) {
//        TokenUser user = getTokenUser();
//        Assert.notNull(dto.getOldImei(), DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(dto.getNewImei(), DetailedErrorType.PARAM_IS_NULL);
//        packageTransferService.transfer(dto,user);
//        return JsonResponseUtil.succ();
//    }




}
