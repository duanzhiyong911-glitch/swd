package com.swd.ljdw.device.controller;

import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.req.DeviceRenewalQueryReqDto;
import com.swd.ljdw.device.entity.dto.req.DeviceRenewalSetReqDto;
import com.swd.ljdw.device.entity.dto.res.DeviceRenewalDto;
import com.swd.ljdw.device.service.RenewalManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 设备续费管理
 *
 * @author lrk
 * @date 2025/10/24
 */
@Slf4j
@RestController
@RequestMapping("renewalManage")
public class RenewalManageController {

    @Autowired
    private RenewalManageService renewalManageService;

    @PostMapping("/setNoRenewalBatch")
    public JsonResult<Void> setNoRenewalBatch(@RequestBody @Validated DeviceRenewalSetReqDto deviceRenewalSetReqDto) {
        renewalManageService.setNoRenewalBatch(deviceRenewalSetReqDto);
        return JsonResponseUtil.succ();
    }

    @PostMapping("/pageList")
    public JsonResult<List<DeviceRenewalDto>> pageList(@GetSassTokenUser TokenUser user, @RequestBody @NotNull DeviceRenewalQueryReqDto deviceRenewalQueryReqDto) {
        PageVO<DeviceRenewalDto> pageVO = renewalManageService.pageList(user, deviceRenewalQueryReqDto);
        return JsonResponseUtil.succ(pageVO.getData(), (int) pageVO.getTotal(), deviceRenewalQueryReqDto.getPageIndex(), deviceRenewalQueryReqDto.getPageSize());
    }

    @PostMapping("/export")
    public void export(HttpServletResponse response, @GetSassTokenUser TokenUser user, @RequestBody @NotNull DeviceRenewalQueryReqDto deviceRenewalQueryReqDto) {
        renewalManageService.export(response, user, deviceRenewalQueryReqDto);
    }

}
