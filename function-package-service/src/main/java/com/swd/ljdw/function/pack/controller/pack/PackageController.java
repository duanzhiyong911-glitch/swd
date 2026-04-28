package com.swd.ljdw.function.pack.controller.pack;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.commons.constant.FunctionBuzTypeConstant;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ClientCustomPackageDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ClientCustomPackageDelDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ClientCustomPackageExportDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ClientCustomPackageListDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.PackageVO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.PackageFunctionRuleVO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.CustomPackageListVO;
import com.swd.ljdw.function.pack.entity.pojo.function.Function;
import com.swd.ljdw.function.pack.service.ClientPackageService;
import com.swd.ljdw.function.pack.service.ClientPackageFunctionRuleService;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.service.FunctionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * C端-自定义套餐表 前端控制器
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Api(tags = "C端APP-套餐设置")
@RestController
@RequestMapping("/packageConfig")
public class PackageController extends AbstractController {

    @Autowired
    private ClientPackageService clientPackageServiceImpl;

    @Autowired
    private FunctionService functionService;

    @Autowired
    private ClientPackageFunctionRuleService clientPackageFunctionRuleServiceImpl;


    @ApiOperation("套餐新增")
    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult create(@RequestBody ClientCustomPackageDTO customPackageDTO) {
        return clientPackageServiceImpl.create(customPackageDTO);
    }

    @ApiOperation("套餐编辑")
    @PostMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult update(@RequestBody ClientCustomPackageDTO customPackageDTO) {
        return JsonResponseUtil.succ(clientPackageServiceImpl.updateCustomPackageCondition(customPackageDTO));
    }

    @ApiOperation("套餐删除")
    @PostMapping(value = "/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult delete(@RequestBody ClientCustomPackageDelDTO clientCustomPackageDelDTO) {
        return JsonResponseUtil.succ(clientPackageServiceImpl.deleteCustomPackageById(clientCustomPackageDelDTO.getPackId()));
    }


    @ApiOperation("套餐查询")
    @PostMapping(value = "/select", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<CustomPackageListVO>> select(@RequestBody ClientCustomPackageListDTO customPackage) {
        JsonResult<List<CustomPackageListVO>> listJsonResult = clientPackageServiceImpl.selectCustomPackageList(customPackage);
        return listJsonResult;
    }


    @ApiOperation("套餐导出")
    @PostMapping(value = "/export", produces = MediaType.APPLICATION_JSON_VALUE)
    public void export(@RequestBody ClientCustomPackageExportDTO clientCustomPackage, HttpServletResponse response) {
        clientPackageServiceImpl.exportPackage(clientCustomPackage, response);
    }


    @ApiOperation("套餐详情")
    @GetMapping(value = "/detail", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<PackageVO> detail(@RequestParam Long packId) {
        PackageVO detail = clientPackageServiceImpl.detail(packId);
        return JsonResponseUtil.succ(detail);
    }

    @ApiOperation("增值功能下拉列表")
    @GetMapping(value = "/functionsSelector", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<Function>> clientFunctionsSelector() {
        LambdaQueryWrapper<Function> queryWrapper = Wrappers.lambdaQuery(Function.class)
                .eq(Function::getBuzType, FunctionBuzTypeConstant.toC)
                .eq(Function::getValueAdded, 1);
        queryWrapper.orderByAsc(Function::getSort);
        List<Function> list = functionService.list(queryWrapper);
        return JsonResponseUtil.succ(list);
    }

    @ApiOperation("套餐下拉列表")
    @GetMapping(value = "/getClientCustomPackageList", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "packName", value = "套餐名称", dataType = "string", dataTypeClass = String.class, required = false)})
    public JsonResult<List<ClientPackage>> selectClientCustomPackageList(@RequestParam(required = false) String packName,
                                                                         @RequestParam(required = false) Long serviceProviderId,
                                                                         @RequestParam(required = false) Integer onSale) {

        List<ClientPackage> list = clientPackageServiceImpl.selectCustomPackageByConditions(packName, serviceProviderId, onSale,null);
        return JsonResponseUtil.succ(list);
    }

    @ApiOperation("套餐功能规则详情")
    @GetMapping(value = "/selectRuleList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<PackageFunctionRuleVO>> selectRuleList(Long packId) {
        List<PackageFunctionRuleVO> packageFunctionRuleVOS = clientPackageFunctionRuleServiceImpl.selectRuleList(packId);
        return JsonResponseUtil.succ(packageFunctionRuleVOS);
    }

}
