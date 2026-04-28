package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.feign.device.RemoteExpireMsgController;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.req.ExpireMsgReqDto;
import com.swd.ljdw.device.entity.dto.res.ExpireMsgResDto;
import com.swd.ljdw.device.service.ExpireMsgService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 到期历史详情
 * @author admin
 */
@Api(tags = "到期历史详情")
@RestController
@RequestMapping("/expireMsg")
public class ExpireMsgController extends AbstractController implements RemoteExpireMsgController {
    @Autowired
    private ExpireMsgService expireMsgService;

    @ApiOperation(value = "列表")
    @GetMapping("/list")
    public JsonResult<List<ExpireMsgResDto>> list(@Valid ExpireMsgReqDto req) {
        IPage<ExpireMsgResDto> expireMsgDtoIPage = expireMsgService.getList(req);
        return JsonResponseUtil.succ(expireMsgDtoIPage.getRecords(), Math.toIntExact(expireMsgDtoIPage.getTotal()));
    }

    @Override
    @PostMapping("/getExpireMsgListOutStream")
    public byte[] getExpireMsgListOutStream(@RequestParam("lang") String lang, @RequestParam("detailId") String detailId) {
        return expireMsgService.getExpireMsgListOutputStream(lang, detailId);
    }
}
