package com.swd.ljdw.general.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.feign.general.RemoteLanguageTransService;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.convertor.LanguageTransConvertor;
import com.swd.ljdw.general.entity.dto.AddOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.DeleteOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.GetOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.UpdateOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.req.DeleteLanguageTrans;
import com.swd.ljdw.general.entity.dto.req.LanguageTransDto;
import com.swd.ljdw.general.entity.dto.res.LanguageTransResDto;
import com.swd.ljdw.general.entity.po.LanguageTrans;
import com.swd.ljdw.general.service.LanguageTransService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "语言翻译")
@RestController
@RequestMapping(RemoteLanguageTransService.PATH)
public class LanguageTransController extends AbstractController implements RemoteLanguageTransService {

    @Autowired
    private LanguageTransService languageTransService;

    @ApiOperation("保存")
    @ApiImplicitParam(name = "languageTrans", value = "语言翻译")
    @PostMapping("/save")
    public JsonResult<Void> save(@RequestBody LanguageTransDto languageTrans){
//        User user = getUser();
//        TokenUser user = getTokenUser();
//        if(!UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())){
//            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//        }
        languageTransService.save(languageTrans);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新")
    @ApiImplicitParam(name = "languageTrans", value = "语言翻译")
    @PostMapping("/update")
    public JsonResult<Void> update(@RequestBody LanguageTransDto languageTrans) {
//        User user = getUser();
//        TokenUser user = getTokenUser();
//        if(!UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())){
//            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//        }
        languageTransService.update(languageTrans);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("删除")
    @ApiImplicitParam(name = "code", value = "翻译编码")
    @PostMapping("/delete")
    public JsonResult<Void> delete(@RequestBody DeleteLanguageTrans languageTrans){
//        User user = getUser();
        TokenUser user = getTokenUser();
        if(!UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())){
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        languageTransService.delete(languageTrans);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("根据语言刷新缓存")
    @PostMapping("/refreshCacheByLang")
    public JsonResult<Void> refreshCacheByLang(@RequestBody List<String> langList) {
        languageTransService.refreshCacheByLang(langList);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("根据编码刷新缓存")
    @PostMapping("/refreshCacheByCode")
    public JsonResult<Void> refreshCacheByCode(@RequestBody List<Integer> codeList) {
//        User user = getUser();
        TokenUser user = getTokenUser();
        // TODO 暂时只有内部使用，暂时去掉，这个也是以前老的权限代码，不满足现状
//        if(!UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())){
//            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//        }
        languageTransService.refreshCacheByCode(codeList);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/getLanguageByCode")
    public JsonResult<LanguageTransVo> getLanguageByCode(RemoteGetLanguageByCodeReqDto reqDto) {
        return JsonResponseUtil.succ(languageTransService.getLanguageByCode(reqDto));
    }

    @Override
    @PostMapping("/getLanguageByCodes")
    public JsonResult<List<LanguageTransVo>> getLanguageByCodes(RemoteGetLanguageByCodeReqDto reqDto) {
        return JsonResponseUtil.succ(languageTransService.getLanguageByCodes(reqDto));
    }

    @ApiOperation("从缓存获取翻译")
    @GetMapping("/getCache")
    public JsonResult<String> getCache(String type, String lang, Integer code) {
        return JsonResponseUtil.succ(languageTransService.getCache(type, lang, code));
    }

    @ApiOperation("指令翻译配置页面查询接口")
    @GetMapping("/getOrderTransPage")
    public JsonResult<List<LanguageTransResDto>> getOrderTransPage(GetOrderTransReqDto dto) {
        IPage<LanguageTrans> orderTransPage = languageTransService.getOrderTransPage(dto);
        return JsonResponseUtil.succ(LanguageTransConvertor.INSTANCE.toLanguageTransResDtoList(orderTransPage.getRecords()), Math.toIntExact(orderTransPage.getTotal()));
    }

    @ApiOperation("指令翻译新增接口")
    @OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.INSERT)
    @PostMapping("/addOrderTrans")
    public JsonResult<Integer> addOrderTrans(@Valid @RequestBody AddOrderTransReqDto dto) {
        return JsonResponseUtil.succ(languageTransService.addOrderTrans(dto));
    }

    @ApiOperation("指令翻译查询翻译接口")
    @GetMapping("/getOrderTransByCn")
    public JsonResult<List<LanguageTransResDto>> getOrderTransByCn(@RequestParam String cn) {
        if (StringUtils.isBlank(cn)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        return JsonResponseUtil.succ(LanguageTransConvertor.INSTANCE.toLanguageTransResDtoList(languageTransService.getOrderTransCodeByCn(cn)));
    }

    @ApiOperation("指令翻译删除接口")
    @OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.DELETE)
    @PostMapping("/deleteOrderTrans")
    public JsonResult<Void> deleteOrderTrans(@Valid @RequestBody DeleteOrderTransReqDto dto) {
        languageTransService.deleteOrderTrans(dto.getId());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("指令翻译编辑接口")
    @OperationLog(module = BusinessType.SYSTEM_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/updateOrderTrans")
    public JsonResult<Void> updateOrderTrans(@Valid @RequestBody UpdateOrderTransReqDto dto) {
        languageTransService.updateOrderTrans(dto);
        return JsonResponseUtil.succ();
    }
}
