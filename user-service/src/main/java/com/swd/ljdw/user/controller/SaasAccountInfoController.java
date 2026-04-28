package com.swd.ljdw.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.SaasAccountInfoDeleteDTO;
import com.swd.ljdw.user.entity.dto.SaasAccountInfoQueryDTO;
import com.swd.ljdw.user.entity.dto.SaasAccountInfoSaveDTO;
import com.swd.ljdw.user.entity.dto.SaasAccountInfoUpdateDTO;
import com.swd.ljdw.user.entity.vo.SaasAccountBalanceVO;
import com.swd.ljdw.user.entity.vo.SaasAccountInfoListVO;
import com.swd.ljdw.user.entity.vo.SaasAccountInfoVO;
import com.swd.ljdw.user.service.SaasAccountInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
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
@Api(tags = "SaaS-账户信息")
@RestController
@RequestMapping("/saas/accountInfo")
public class SaasAccountInfoController extends AbstractController {

    @Autowired
    private SaasAccountInfoService saasAccountInfoService;

    @ApiOperation("新增账户信息表")
    @PostMapping(value = "/save", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> save(@RequestBody SaasAccountInfoSaveDTO saveDTO) {
        saasAccountInfoService.save(saveDTO);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新账户信息表")
    @PostMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> update(@RequestBody SaasAccountInfoUpdateDTO updateDTO) {
        saasAccountInfoService.update(updateDTO);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("通过主键删除")
    @PostMapping(value = "/deleteById", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> deleteById(@RequestBody SaasAccountInfoDeleteDTO deleteDTO) {
        saasAccountInfoService.deleteById(deleteDTO.getId());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("通过主键查询账户信息")
    @GetMapping(value = "/getById")
    public JsonResult<SaasAccountInfoVO> getById(@RequestParam Long id) {
        return JsonResponseUtil.succ(saasAccountInfoService.getById(id));
    }

    @ApiOperation("账户信息列表")
    @PostMapping(value = "/getList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<SaasAccountInfoListVO>> getList(@RequestBody SaasAccountInfoQueryDTO queryDTO) {
        TokenUser user = getTokenUser();
        queryDTO.setEntId(Optional.ofNullable(queryDTO.getEntId()).orElse(user.getEntId()));
        Page<SaasAccountInfoListVO> pageResult = saasAccountInfoService.getList(queryDTO);
        return JsonResponseUtil.succ(pageResult.getRecords(), (int) pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @ApiOperation("账户信息列表导出")
    @PostMapping(value = "/exportList", produces = MediaType.APPLICATION_JSON_VALUE)
    public void exportList(@RequestBody SaasAccountInfoQueryDTO queryDTO, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        queryDTO.setEntId(Optional.ofNullable(queryDTO.getEntId()).orElse(user.getEntId()));
        saasAccountInfoService.exportList(queryDTO, user.getLang(), response);
    }

    @ApiOperation("查询账号总额、可用余额、冻结金额")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "entId", value = "企业id", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "currency", value = "币种，CNY为人民币(默认)，USD为美元", dataType = "String", dataTypeClass = String.class)
    })
    @GetMapping("/getAccountBalance")
    public JsonResult<SaasAccountBalanceVO> getAccountBalance(Long entId, String currency) {
        TokenUser user = getTokenUser();
        entId = Optional.ofNullable(entId).orElse(user.getEntId());
        SaasAccountBalanceVO accountBalance = saasAccountInfoService.getAccountBalance(entId, currency);
        return JsonResponseUtil.succ(accountBalance);
    }


}
