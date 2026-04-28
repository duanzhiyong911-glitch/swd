package com.swd.ljdw.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.feign.user.RemoteCustomAppService;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.customapp.CustomAppDTO;
import com.swd.ljdw.user.entity.dto.customapp.CustomAppListQueryDTO;
import com.swd.ljdw.user.entity.vo.CustomAppInfoVO;
import com.swd.ljdw.user.entity.vo.CustomAppListVO;
import com.swd.ljdw.user.service.CustomAppService;
import com.swd.ljdw.user.util.validator.ValidatorUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;

/**
 * @author 20438
 */
@Api("定制应用管理")
@RestController
@RequestMapping("/customApp")
public class CustomAppController extends AbstractController implements RemoteCustomAppService {

    @Autowired
    private CustomAppService customAppService;

    @ApiOperation("保存定制应用")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "dto", value = "定制应用数据传输对象", required = true, dataType = "CustomAppDTO", paramType = "body")
    })
    @PostMapping("/save")
    public JsonResult<Void> save(@RequestBody CustomAppDTO dto) {
        Assert.notNull(dto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(dto.getAppName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(dto.getCustomScope(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(dto.getDomainName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notEmptyCollect(dto.getCustomAppSslList(), DetailedErrorType.PARAM_IS_NULL);
        customAppService.save(dto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新定制应用")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "dto", value = "定制应用数据传输对象", required = true, dataType = "CustomAppDTO", paramType = "body")
    })
    @PostMapping("/update")
    public JsonResult<Void> update(@RequestBody CustomAppDTO dto) {
        Assert.notNull(dto.getId(), DetailedErrorType.PARAM_IS_NULL);
        customAppService.update(dto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("发布/撤回定制应用")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "dto", value = "定制应用数据传输对象", required = true, dataType = "CustomAppDTO", paramType = "body")
    })
    @PostMapping("/publish")
    public JsonResult<Void> publish(@RequestBody CustomAppDTO dto) {
        Assert.notNull(dto.getId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(dto.getStatus(), DetailedErrorType.PARAM_IS_NULL);
        customAppService.publish(dto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("删除定制应用")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "定制应用ID", required = true, dataType = "Long", paramType = "query")
    })
    @GetMapping("/delete")
    public JsonResult<Void> delete(@RequestParam("id") Long id) {
        customAppService.removeById(id);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("查询定制应用列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "query", value = "查询条件", required = true, dataType = "CustomAppListQueryDTO", paramType = "body")
    })
    @PostMapping("/list")
    public JsonResult<List<CustomAppListVO>> list(@RequestBody CustomAppListQueryDTO query) {
        TokenUser user = getTokenUser();
        if(Objects.isNull(query.getEntId())){
            query.setEntId(user.getEntId());
        }
        if(Objects.isNull(query.getSubFlag())){
            query.setSubFlag(Boolean.TRUE);
        }
        Page<CustomAppListVO> page = customAppService.listCustomApps(query);
        return JsonResponseUtil.succ(page.getRecords(), (int) page.getTotal(), (int) page.getCurrent(), (int) page.getSize());
    }

    @ApiOperation("获取定制应用详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "定制应用ID", required = true, dataType = "Long", paramType = "query")
    })
    @GetMapping("/info")
    public JsonResult<CustomAppInfoVO> info(@RequestParam("id") Long id) {
        return JsonResponseUtil.succ(customAppService.getInfo(id));
    }

    @ApiOperation("根据企业ID获取定制应用信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "entId", value = "企业ID", required = true, dataType = "Long", paramType = "query")
    })
    @GetMapping("/appInfo")
    public JsonResult<CustomAppInfoVO> appInfo(@RequestParam("entId") Long entId) {
        return JsonResponseUtil.succ(customAppService.getAppInfo(entId));
    }

    @ApiOperation("根据域名获取PC端定制应用信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "domainName", value = "域名", required = true, dataType = "String", paramType = "query")
    })
    @GetMapping("/pcInfo")
    public JsonResult<CustomAppInfoVO> appInfo(@RequestParam("domainName") String domainName) {
        return JsonResponseUtil.succ(customAppService.getPcInfo(domainName));
    }

    @ApiOperation("上传文件")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "file", value = "上传的文件", required = true, dataType = "MultipartFile", paramType = "form"),
            @ApiImplicitParam(name = "uploadType", value = "上传类型(1:SSL证书, 2:SSL私钥, 3:PC端图片, 4:APP端图片)", required = true, dataType = "Integer", paramType = "form")
    })
    @PostMapping(value = "/uploadFile",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public JsonResult<String> uploadFile(@RequestParam("file") MultipartFile file, Integer uploadType) {
        Assert.notNull(file, DetailedErrorType.PARAM_IS_NULL);
        if (!ValidatorUtils.checkFileSize(file.getSize(), 10, "M")) {
            throw new BaseException(DetailedErrorType.FILE_SIZE_ERROR);
        }
        return JsonResponseUtil.succ(customAppService.uploadFile(file, uploadType));
    }

    @ApiOperation("根据企业ID获取定制域名")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "entId", value = "企业ID", required = true, dataType = "Long", paramType = "query")
    })
    @Override
    @GetMapping("/getAppDomainName")
    public JsonResult<String> getAppDomainName(@RequestParam("entId") Long entId) {
        String domainName = PlatformConstant.interiorDomain;
        CustomAppInfoVO appInfo = customAppService.getAppInfo(entId);
        if (Objects.nonNull(appInfo)) {
            domainName = "https://" + appInfo.getCustomApp().getDomainName();
        }
        return JsonResponseUtil.succ(domainName);
    }
}


