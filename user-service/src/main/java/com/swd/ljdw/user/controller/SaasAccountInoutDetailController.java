package com.swd.ljdw.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.SaasAccountInoutDetailQueryDTO;
import com.swd.ljdw.user.entity.vo.SaasAccountInoutDetailBalanceVO;
import com.swd.ljdw.user.entity.vo.SaasAccountInoutDetailVO;
import com.swd.ljdw.user.service.SaasAccountInoutDetailService;
import com.swd.ljdw.base.core.util.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Api(tags = "SaaS-账户收支明细")
@RestController
@RequestMapping("/saas/accountInoutDetail")
public class SaasAccountInoutDetailController extends AbstractController {

    @Autowired
    private SaasAccountInoutDetailService saasAccountInoutDetailService;

    @ApiOperation("通过主键id查询收支明细")
    @GetMapping(value = "/getById")
    public JsonResult<SaasAccountInoutDetailVO> getById(@RequestParam Long id) {
        return JsonResponseUtil.succ(saasAccountInoutDetailService.getById(id));
    }

    @ApiOperation("收支明细列表")
    @PostMapping(value = "/getList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<SaasAccountInoutDetailVO>> getList(@RequestBody SaasAccountInoutDetailQueryDTO queryDTO) {
        TokenUser user = getTokenUser();
        Assert.notNull(queryDTO, DetailedErrorType.PARAM_IS_NULL);
        queryDTO.setEntId(Optional.ofNullable(queryDTO.getEntId()).orElse(user.getEntId()));
        Page<SaasAccountInoutDetailVO> pageResult = saasAccountInoutDetailService.getList(queryDTO);
        return JsonResponseUtil.succ(pageResult.getRecords(), (int) pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @ApiOperation("收支明细列表导出")
    @PostMapping(value = "/exportList", produces = MediaType.APPLICATION_JSON_VALUE)
    public void exportList(@RequestBody SaasAccountInoutDetailQueryDTO queryDTO, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        Assert.notNull(queryDTO, DetailedErrorType.PARAM_IS_NULL);
        queryDTO.setEntId(Optional.ofNullable(queryDTO.getEntId()).orElse(user.getEntId()));
        saasAccountInoutDetailService.exportList(queryDTO, user.getTimeZone(), user.getLang(), response);
    }

    @ApiOperation("收支明细合计金额")
    @PostMapping("/getCalcBalance")
    public JsonResult<SaasAccountInoutDetailBalanceVO> getCalcBalance(@RequestBody SaasAccountInoutDetailQueryDTO queryDTO) {
        TokenUser user = getTokenUser();
        Assert.notNull(queryDTO, DetailedErrorType.PARAM_IS_NULL);
        queryDTO.setEntId(Optional.ofNullable(queryDTO.getEntId()).orElse(user.getEntId()));
        return JsonResponseUtil.succ(saasAccountInoutDetailService.getCalcBalance(queryDTO));
    }


}