package com.swd.ljdw.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.SaasProfitSharingDetailQueryDTO;
import com.swd.ljdw.user.entity.vo.SaasProfitCalcAmountVO;
import com.swd.ljdw.user.entity.vo.SaasProfitSharingDetailListVO;
import com.swd.ljdw.user.service.SaasProfitSharingDetailService;
import com.swd.ljdw.base.core.util.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Api(tags = "saas-分账详单")
@RestController
@RequestMapping("/saas/profitSharingDetail")
public class SaasProfitSharingDetailController extends AbstractController {

    @Autowired
    private SaasProfitSharingDetailService saasProfitSharingDetailService;

    @ApiOperation("分账详单列表查询")
    @PostMapping("/getList")
    public JsonResult<List<SaasProfitSharingDetailListVO>> getList(@RequestBody SaasProfitSharingDetailQueryDTO queryDTO) {
        TokenUser user = getTokenUser();
        Assert.notNull(queryDTO, DetailedErrorType.PARAM_IS_NULL);
        queryDTO.setEntId(Optional.ofNullable(queryDTO.getEntId()).orElse(user.getEntId()));
        IPage<SaasProfitSharingDetailListVO> pageResult = saasProfitSharingDetailService.getList(queryDTO);
        return JsonResponseUtil.succ(pageResult.getRecords(), (int) pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @ApiOperation("分账详单列表导出")
    @PostMapping("/exportList")
    public void exportList(@RequestBody SaasProfitSharingDetailQueryDTO queryDTO, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        Assert.notNull(queryDTO, DetailedErrorType.PARAM_IS_NULL);
        queryDTO.setEntId(Optional.ofNullable(queryDTO.getEntId()).orElse(user.getEntId()));
        saasProfitSharingDetailService.exportList(queryDTO, user.getTimeZone(), user.getLang(), response);
    }

    @ApiOperation("分账详单合计金额")
    @PostMapping("/getCalcAmount")
    public JsonResult<SaasProfitCalcAmountVO> getCalcAmount(@RequestBody SaasProfitSharingDetailQueryDTO queryDTO) {
        TokenUser user = getTokenUser();
        Assert.notNull(queryDTO, DetailedErrorType.PARAM_IS_NULL);
        queryDTO.setEntId(Optional.ofNullable(queryDTO.getEntId()).orElse(user.getEntId()));
        return JsonResponseUtil.succ(saasProfitSharingDetailService.getCalcAmount(queryDTO));
    }

}
