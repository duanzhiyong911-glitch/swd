package com.swd.ljdw.function.pack.controller.function;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.api.feign.function.pack.RemoteSaasFunctionService;
import com.swd.ljdw.api.pojo.function.pack.RemoteFunctionVo;
import com.swd.ljdw.api.pojo.function.pack.RemoteSummaryOrderDeviceReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSummaryOrderDeviceVo;
import com.swd.ljdw.commons.constant.FunctionBuzTypeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.function.Function;
import com.swd.ljdw.function.pack.entity.pojo.function.FunctionVo;
import com.swd.ljdw.function.pack.entity.pojo.function.VersionFunctionTreeVo;
import com.swd.ljdw.function.pack.service.FunctionService;
import com.swd.ljdw.function.pack.service.LanguageTransService;
import com.swd.ljdw.function.pack.service.SaasOrderService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import com.swd.ljdw.function.pack.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Api(tags = "SaaS-功能")
@RestController
@RequestMapping(RemoteSaasFunctionService.PATH)
public class SaasFunctionController extends AbstractController implements RemoteSaasFunctionService {

    @Autowired
    private FunctionService functionService;

    @Autowired
    private LanguageTransService languageTransService;

    @ApiOperation("获取版本功能下拉列表")
    @GetMapping(value = "/getVersionAllFunctions")
    public JsonResult<List<VersionFunctionTreeVo>> getVersionAllFunctions() {
        TokenUser tokenUser = getTokenUser();

        LambdaQueryWrapper<Function> queryWrapper = Wrappers.lambdaQuery(Function.class)
                .eq(Function::getBuzType, FunctionBuzTypeConstant.toB)
                .orderByAsc(Function::getFuncId);
        List<Function> list = functionService.list(queryWrapper);

        List<Integer> transcodes = list.stream().map(Function::getFuncNameTranscode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(transcodes)){
            // 翻译
            Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.OTHER.getType(), transcodes, tokenUser.getLang());
            list.forEach(item->{
                Optional.ofNullable(item.getFuncNameTranscode())
                        .map(translateMap::get)
                        .filter(StringUtil::isNotBlank)
                        .ifPresent(item::setFuncName);
            });
        }

        Map<Long, VersionFunctionTreeVo> funcIdAndObjMap = list.stream()
                .collect(Collectors.toMap(Function::getFuncId, val -> BeanUtil.copyToEntity(val, VersionFunctionTreeVo.class)));

        // 创建根节点列表
        List<VersionFunctionTreeVo> rootFunctionTreeVoList = new ArrayList<>();
        for (Map.Entry<Long, VersionFunctionTreeVo> map : funcIdAndObjMap.entrySet()) {
            VersionFunctionTreeVo treeVo = map.getValue();
            if (treeVo.getParentId() == 0) {
                rootFunctionTreeVoList.add(treeVo);
            } else {
                Long parentId = treeVo.getParentId();
                // 将功能添加到其父功能的children列表中
                VersionFunctionTreeVo parentFunction = funcIdAndObjMap.get(parentId);
                if (parentFunction != null) {
                    List<VersionFunctionTreeVo> children = parentFunction.getChildren();
                    children.add(treeVo);
                }
            }
        }
        // 对根节点列表进行排序
        rootFunctionTreeVoList.sort(Comparator.comparingInt(VersionFunctionTreeVo::getSort));
        return JsonResponseUtil.succ(rootFunctionTreeVoList);
    }

    @ApiOperation("获取当前登录用户所属组织下的设备可用的功能")
    @GetMapping(value = "/getAvailableFuncByLogin", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Map<String, FunctionVo>> getAvailableFuncByLogin() {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(functionService.getAvailableFuncByLogin(tokenUser));
    }

    @ApiOperation("获取当前登录用户所属组织下的设备可用的功能")
    @Override
    public JsonResult<Map<String, RemoteFunctionVo>> getAvailableFuncByLoginFeign(TokenUser tokenUser) {
        return JsonResponseUtil.succ(functionService.getAvailableFuncByLoginFeign(tokenUser));
    }

    @Resource
    private SaasOrderService saasOrderService;

    @ApiOperation("统计订单已续费设备数量")
    @PostMapping ("/summaryOrderRenewedDeviceCount")
    public JsonResult<RemoteSummaryOrderDeviceVo> summaryOrderRenewedDeviceCount (@RequestBody RemoteSummaryOrderDeviceReqDto reqDto) {
        return JsonResponseUtil.succ(saasOrderService.summaryOrderRenewedDeviceCount(reqDto));
    }

}
