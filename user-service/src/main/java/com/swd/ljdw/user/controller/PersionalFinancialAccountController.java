package com.swd.ljdw.user.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.profit.PersionalFinancialAccountDTO;
import com.swd.ljdw.user.entity.pojo.profit.PersionalFinancialAccount;
import com.swd.ljdw.user.service.IPersionalFinancialAccountService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 个人金融账号表（银行卡、支付宝） 接口
 *
 * @author : icxx
 * @version 1.0
 * @since 2023-07-20
 */
@Api(tags = "个人金融账号表（银行卡、支付宝）")
@RestController
@RequestMapping("/persionalFinancialAccount")
@RequiredArgsConstructor
public class PersionalFinancialAccountController {

    private final IPersionalFinancialAccountService persionalFinancialAccountService;


    /**
     * 根据主键查询
     *
     * @param id 主键id
     * @return result 结果对象
     */
    @ApiImplicitParams(value = {@ApiImplicitParam(name = "id", value = "主键id", dataType = "java.lang.String")})
    @ApiOperation("根据主键查询")
    @GetMapping("getById")
    public JsonResult<PersionalFinancialAccountDTO> getById(@RequestParam String id) {
        PersionalFinancialAccount persionalFinancialAccount = persionalFinancialAccountService.selectById(id);
        return JsonResponseUtil.succ(persionalFinancialAccountService.convert2DTO(persionalFinancialAccount));
    }

    /**
     * 根据可用账号id查询
     *
     * @param persionalAccountId 可用账号id
     * @return result 结果对象
     */
    @ApiImplicitParams(value = {@ApiImplicitParam(name = "persionalAccountId", value = "可用账号id", dataType = "java.lang.Long")})
    @ApiOperation("根据可用账号id查询")
    @GetMapping("getByPersionalAccountId")
    public JsonResult<List<PersionalFinancialAccountDTO>> getByPersionalAccountId(@RequestParam Long persionalAccountId) {
        List<PersionalFinancialAccount> financialAccounts = persionalFinancialAccountService.selectByPersionalAccountId(persionalAccountId);
        List<PersionalFinancialAccountDTO> accountDTOList = persionalFinancialAccountService.convert2DTOList(financialAccounts);
        return JsonResponseUtil.succ(accountDTOList);
    }


//    /**
//     * 新增记录
//     *
//     * @param persionalFinancialAccountDTO 实体DTO
//     * @return result 结果对象
//     */
//    @ApiOperation("新增记录")
//    @ApiParam(name = "persionalFinancialAccountDTO", value = "实体VO")
//    @PostMapping("insert")
//    public JsonResult<String> insert(@RequestBody PersionalFinancialAccountDTO persionalFinancialAccountDTO) {
//        Assert.notNull(persionalFinancialAccountDTO.getPersionalAccountId(), DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(persionalFinancialAccountDTO.getType(),DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(persionalFinancialAccountDTO.getAccountNumber(),DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(persionalFinancialAccountDTO.getIsDefaultPayment(),DetailedErrorType.PARAM_IS_NULL);
//        int i = persionalFinancialAccountService.insert(persionalFinancialAccountDTO);
//        return JsonResponseUtil.succ("插入成功");
//    }

//    /**
//     * 修改记录
//     *
//     * @param persionalFinancialAccountDTO 实体DTO
//     * @return result 结果对象
//     */
//    @ApiOperation("修改记录")
//    @ApiParam(name = "persionalFinancialAccountDTO", value = "实体VO")
//    @PostMapping("update")
//    public JsonResult<String> update(@RequestBody PersionalFinancialAccountDTO persionalFinancialAccountDTO) {
//        Assert.notNull(persionalFinancialAccountDTO.getId(), DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(persionalFinancialAccountDTO.getPersionalAccountId(), DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(persionalFinancialAccountDTO.getType(),DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(persionalFinancialAccountDTO.getAccountNumber(),DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(persionalFinancialAccountDTO.getIsDefaultPayment(),DetailedErrorType.PARAM_IS_NULL);
//        persionalFinancialAccountService.update(persionalFinancialAccountDTO);
//        return JsonResponseUtil.succ("更新成功");
//    }

}
