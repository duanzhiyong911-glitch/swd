package com.swd.ljdw.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.feign.user.RemoteEntAuthConfigService;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntAuthConfigResDto;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.EntAuthConfigConvertor;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigInsertReqDto;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigSearchReqDto;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigUpdateReqDto;
import com.swd.ljdw.user.entity.dto.res.EntAuthConfigResDto;
import com.swd.ljdw.user.service.EntAuthConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * @Description 客户权限配置
 * @Author ZCone
 * @Since 2023/2/17 9:46
 */
@Api(tags = "客户权限配置")
@RestController
@RequestMapping(RemoteEntAuthConfigService.PATH)
public class EntAuthConfigController extends AbstractController implements RemoteEntAuthConfigService {

    @Autowired
    private EntAuthConfigService entAuthConfigService;

    @ApiOperation("新增配置")
    @OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.INSERT)
    @PostMapping("/insert")
    public JsonResult<Void> insert(@Valid @RequestBody EntAuthConfigInsertReqDto entAuthConfigInsertReqDto) {
        entAuthConfigService.insert(entAuthConfigInsertReqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新配置")
    @OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/update")
    public JsonResult<Void> update(@Valid @RequestBody EntAuthConfigUpdateReqDto entAuthConfigUpdateReqDto) {
        entAuthConfigService.update(entAuthConfigUpdateReqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("根据主键id删除")
    @OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.DELETE)
    @PostMapping("/deleteById")
    public JsonResult<Void> deleteById(@RequestParam Long id) {
        entAuthConfigService.deleteById(id);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("根据条件列表查询")
    @PostMapping("/getListByCondition")
    public JsonResult<List<EntAuthConfigResDto>> getListByCondition(@RequestBody EntAuthConfigSearchReqDto entAuthConfigSearchReqDto) {
        IPage<EntAuthConfigResDto> entAuthConfigVOS = entAuthConfigService.getListByCondition(entAuthConfigSearchReqDto);
        return JsonResponseUtil.succ(entAuthConfigVOS.getRecords(), Math.toIntExact(entAuthConfigVOS.getTotal()));
    }

    @ApiOperation("获取当前用户配置项，用于校验")
    @GetMapping("/getInfo")
    public JsonResult<EntAuthConfigResDto> getInfo(@ApiIgnore @GetSassTokenUser TokenUser user) {
        if (Objects.equals(user.getUserType(), UserConstant.USER_TYPE_CAR)) {
            return JsonResponseUtil.succ();
        }
        return JsonResponseUtil.succ(entAuthConfigService.getByEntId(user.getEntId()));
    }

    @Override
    public JsonResult<RemoteEntAuthConfigResDto> getByEntId(Long entId) {
        EntAuthConfigResDto entAuthConfigResDto = entAuthConfigService.getByEntId(entId);
        return JsonResponseUtil.succ(EntAuthConfigConvertor.INSTANCE.entAuthConfigResDtoToRemoteEntAuthConfigResDto(entAuthConfigResDto));
    }
}
