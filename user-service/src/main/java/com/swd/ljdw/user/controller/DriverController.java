package com.swd.ljdw.user.controller;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.DriverDTO;
import com.swd.ljdw.user.entity.vo.DriverVO;
import com.swd.ljdw.user.service.DriverService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Description 司机controller
 * @Author ZCone
 * @Since 2023/6/20 15:56
 */
@Api(tags = "司机")
@RestController
@RequestMapping("/driver")
public class DriverController extends AbstractController {

    @Autowired
    private DriverService driverService;

    @ApiOperation("新增司机")
    @OperationLog(module = BusinessType.STATISTICAL_REPORTS, action = OperationType.INSERT)
    @PostMapping("/insert")
    public JsonResult<Integer> insert(@ApiParam(value = "司机DTO") @RequestBody DriverDTO driverDTO) {
        TokenUser user = getTokenUser();
        Assert.isNotBank(driverDTO.getDriverName(), DetailedErrorType.PARAM_IS_NULL, ErrorTranslateCode.DRIVER_NAME_IS_NOT_NULL.getTransCode());
        driverDTO.setBelongEntId(Optional.ofNullable(driverDTO.getBelongEntId()).orElse(user.getEntId()));
        return JsonResponseUtil.succ(driverService.insert(driverDTO,user.getLang()));
    }

    @ApiOperation("批量新增司机")
    @OperationLog(module = BusinessType.STATISTICAL_REPORTS, action = OperationType.INSERT)
    @PostMapping("/improtExcel")
    public JsonResult<String> improtExcel(@RequestParam MultipartFile file, @RequestParam Long belongEntId) {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(driverService.improtExcel(file, user, belongEntId));
    }

    @ApiOperation(value = "获取批量新增司机模板")
    @GetMapping("/getImprotExcelUrl")
    public JsonResult getImprotExcelUrl() {
        TokenUser tokenUser = getTokenUser();
        String url = driverService.getImprotExcelUrl(tokenUser);
        return JsonResponseUtil.succ(url);
    }


    @ApiOperation("更新司机")
    @OperationLog(module = BusinessType.STATISTICAL_REPORTS, action = OperationType.UPDATE)
    @PostMapping("/update")
    public JsonResult<Integer> update(@ApiParam(value = "司机DTO") @RequestBody DriverDTO driverDTO) {
        TokenUser user = getTokenUser();
        Assert.isNotBank(driverDTO.getDriverName(), DetailedErrorType.PARAM_IS_NULL, ErrorTranslateCode.DRIVER_NAME_IS_NOT_NULL.getTransCode());
        driverDTO.setBelongEntId(Optional.ofNullable(driverDTO.getBelongEntId()).orElse(user.getEntId()));
        return JsonResponseUtil.succ(driverService.update(driverDTO,user.getLang()));
    }

    @ApiOperation("根据id获取司机信息")
    @GetMapping("/getById")
    public JsonResult<DriverVO> getById(@ApiParam(value = "主键id", required = true) @RequestParam Long id) {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(driverService.getById(id, user));
    }

    @ApiOperation("获取司机列表")
    @PostMapping("/getList")
    public JsonResult<List<DriverVO>> getList(@ApiParam(value = "司机DTO") @RequestBody DriverDTO driverDTO) {
        return driverService.getList(driverDTO, getTokenUser());
    }

    @ApiOperation("批量绑定")
    @OperationLog(module = BusinessType.STATISTICAL_REPORTS, action = OperationType.UPDATE)
    @PostMapping("/boundBatch")
    public JsonResult<Object> boundBatch(@ApiParam(value = "司机DTO") @RequestBody List<DriverDTO> driverDTOs) {
        TokenUser user = getTokenUser();
        List<DriverDTO> list = driverDTOs.stream()
                .filter(val -> Objects.nonNull(val.getCardNumber()))
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(list)) {
            throw new BaseException(ErrorTranslateCode.DRIVER_CARD_NUMBER_IS_NULL);
        }
        List<DriverDTO> values = list.stream()
                .collect(Collectors.groupingBy(DriverDTO::getCardNumber))
                .values()
                .stream()
                .filter(group -> group.size() > 1)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(values)) {
            throw new BaseException(ErrorTranslateCode.DUPLICATE_CARD_NUMBER);
        }
        driverService.boundBatch(driverDTOs, user);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("批量解绑")
    @OperationLog(module = BusinessType.STATISTICAL_REPORTS, action = OperationType.UPDATE)
    @PostMapping("/unBoundBatch")
    public JsonResult<Object> unBoundBatch(@ApiParam(value = "主键ids", required = true) @RequestParam List<String> ids) {
        driverService.unBoundBatch(ids);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("批量删除")
    @OperationLog(module = BusinessType.STATISTICAL_REPORTS, action = OperationType.DELETE)
    @PostMapping("/batchDelete")
    public JsonResult<Object> batchDelete(@ApiParam(value = "主键ids", required = true) @RequestParam List<String> ids) {
        List<Long> collect = ids.stream().map(Long::valueOf).collect(Collectors.toList());
        driverService.removeBatchByIds(collect);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("司机列表导出")
    @GetMapping("/getListExport")
    @CommonRepeatRequestChecker
    public void getListExport(@ApiParam(value = "司机DTO") DriverDTO driverDTO, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        driverService.getListExport(driverDTO, user, response);
    }

}
