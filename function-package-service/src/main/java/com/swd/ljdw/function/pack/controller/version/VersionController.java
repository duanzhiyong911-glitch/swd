package com.swd.ljdw.function.pack.controller.version;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.feign.function.pack.RemoteSaasVersionService;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasMachineReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasMachineRespDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasVersionReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasVersionVo;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.dto.version.*;
import com.swd.ljdw.function.pack.entity.po.Version;
import com.swd.ljdw.function.pack.entity.vo.version.VersionOverviewVO;
import com.swd.ljdw.function.pack.entity.vo.version.VersionVO;
import com.swd.ljdw.function.pack.service.VersionMachinetypeService;
import com.swd.ljdw.function.pack.service.VersionService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Api(tags = "SaaS-版本管理")
@RestController
@RequestMapping(RemoteSaasVersionService.PATH)
public class VersionController extends AbstractController implements RemoteSaasVersionService {

    @Autowired
    private VersionService versionService;

    @Autowired
    private VersionMachinetypeService versionMachinetypeService;

//    @ApiOperation("新增版本")
//    @PostMapping(value = "/save", produces = MediaType.APPLICATION_JSON_VALUE)
//    public JsonResult<Void> save(@RequestBody VersionSaveDTO versionSaveDTO) {
//        Assert.isNotBank(versionSaveDTO.getVersionName(), DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(versionSaveDTO.getVersionType(), DetailedErrorType.PARAM_IS_NULL);
//        if (CollUtil.isEmpty(versionSaveDTO.getPeriodSaveDTOs())) {
//            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
//        }
//        if (versionSaveDTO.getVersionName().length() > 50) {
//            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
//        }
//        versionService.save(versionSaveDTO);
//        return JsonResponseUtil.succ();
//    }

    @ApiOperation("更新版本")
    @OperationLog(module = BusinessType.VERSION_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> update(@RequestBody VersionUpdateDTO versionUpdateDTO) {
        if (CollUtil.isEmpty(versionUpdateDTO.getPeriodUpdateDTOs())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        versionService.update(versionUpdateDTO);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("通过主键删除")
    @PostMapping(value = "/deleteById", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> deleteById(@RequestBody VersionDeleteDTO versionDeleteDTO) {
        versionService.deleteById(versionDeleteDTO.getVersionId());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("通过主键查询版本")
    @GetMapping(value = "/queryById")
    public JsonResult<VersionVO> queryById(@RequestParam Long versionId) {
        return JsonResponseUtil.succ(versionService.queryById(versionId));
    }

    @ApiOperation("获取所购买的版本列表")
    @PostMapping(value = "/getList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<VersionVO>> getList(@RequestBody VersionQueryDTO versionQueryDTO) {
        TokenUser tokenUser = getTokenUser();
        Page<VersionVO> pageResult = versionService.getOnSaleList(versionQueryDTO, tokenUser);
        return JsonResponseUtil.succ(
                pageResult.getRecords(),
                (int) pageResult.getTotal(),
                (int) pageResult.getCurrent(),
                (int) pageResult.getSize()
        );
    }

    @ApiOperation("通过设备ID获取升级版本信息")
    @GetMapping(value = "/getVersionByImei", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<VersionVO> getVersionByImei(@RequestParam String imei) {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(versionService.getVersionByImei(imei, tokenUser));
    }

    @ApiOperation("分页查询版本列表")
    @PostMapping(value = "/getBaseList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<VersionVO>> getBaseList(@RequestBody VersionQueryDTO versionQueryDTO) {
        TokenUser tokenUser = getTokenUser();
        versionQueryDTO.setEntId(Optional.ofNullable(versionQueryDTO.getEntId()).orElse(tokenUser.getEntId()));
        Page<VersionVO> pageResult = versionService.getList(versionQueryDTO);
        return JsonResponseUtil.succ(pageResult.getRecords(), (int) pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @ApiOperation("版本状态上下架")
    @OperationLog(module = BusinessType.VERSION_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping(value = "/updateOnSale", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> updateOnSale(@RequestBody VersionUpdateStatusDTO versionUpdateStatusDTO) {
        Assert.notNull(versionUpdateStatusDTO.getVersionId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(versionUpdateStatusDTO.getOnSale(), DetailedErrorType.PARAM_IS_NULL);
        versionService.updateOnSale(versionUpdateStatusDTO);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("版本排序变更")
    @PostMapping(value = "/updateSort", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> updateSort(@RequestBody List<VersionUpdateStatusDTO> dtoList) {
        Assert.notEmptyCollect(dtoList, DetailedErrorType.PARAM_IS_NULL);
        versionService.updateSort(dtoList);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("政企-产品服务-版本概览")
    @GetMapping(value = "/versionOverview")
    public JsonResult<VersionOverviewVO> versionOverview() {
        TokenUser tokenUser = getTokenUser();
        VersionOverviewVO overview = versionService.versionOverview(tokenUser);
        return JsonResponseUtil.succ(overview);
    }

    @Override
    @PostMapping("/getListByIds")
    public JsonResult<List<RemoteSaasVersionVo>> getListByIds(RemoteSaasVersionReqDto reqDto) {
        Assert.notEmptyCollect(reqDto.getVersionIds(), DetailedErrorType.PARAM_IS_NULL);
        List<Version> list = versionService.listByIds(reqDto.getVersionIds());
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteSaasVersionVo.class));
    }

    @Override
    @PostMapping("/getBoundMachineTypeByVersionId")
    public JsonResult<List<RemoteSaasMachineRespDto>> getBoundMachineTypeByVersionId(RemoteSaasMachineReqDto reqDto) {
        Assert.notEmptyCollect(reqDto.getVersionIds(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(versionMachinetypeService.getBoundMachineTypeByVersionId(reqDto.getVersionIds()));
    }

    @PostMapping("/deleteVersionMachine")
    public JsonResult<Void> deleteVersionMachine(@RequestBody DeleteVersionMachineDTO reqDto) {
        Assert.notNull(reqDto.getVersionId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getMachineTypeId(), DetailedErrorType.PARAM_IS_NULL);
        versionMachinetypeService.deleteVersionMachine(reqDto);
        return JsonResponseUtil.succ();
    }

    @PostMapping("/saveVersionMachine")
    public JsonResult<Void> saveVersionMachine(@RequestBody SaveVersionMachineDTO reqDto) {
        Assert.notNull(reqDto.getVersionId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notEmptyCollect(reqDto.getMachineTypeIds(), DetailedErrorType.PARAM_IS_NULL);
        versionMachinetypeService.saveVersionMachine(reqDto);
        return JsonResponseUtil.succ();
    }

}