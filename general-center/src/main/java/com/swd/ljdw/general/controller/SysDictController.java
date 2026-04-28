package com.swd.ljdw.general.controller;

import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.entity.dto.res.SysDictTreeResDto;
import com.swd.ljdw.general.service.SysDictService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * @author 20438
 */
@Api(tags = "系统字典")
@RestController
@RequestMapping("/dictionary")
public class SysDictController extends AbstractController {

    @Autowired
    private SysDictService sysDictService;

    @ApiOperation("根据groupCode+lang获取字典树")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "groupCode", value = "字典分组编码", required = true),
            @ApiImplicitParam(name = "lang", value = "语言代码", required = true)
    })
    @GetMapping("/getByGroupCode")
    public JsonResult<List<SysDictTreeResDto>> getByGroupCode(@RequestParam String groupCode,
                                                         @RequestParam String lang) {
        Assert.notNull(groupCode, DetailedErrorType.PARAM_IS_NULL);
        if (Objects.isNull(lang)) {
            lang = getLang();
        }
        return JsonResponseUtil.succ(sysDictService.getDictTree(groupCode, lang));
    }

    @ApiOperation("根据groupCode+code获取下一层字典")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "groupCode", value = "字典分组编码", required = true),
            @ApiImplicitParam(name = "code", value = "父级字典编码", required = true),
            @ApiImplicitParam(name = "lang", value = "语言代码", required = true)
    })
    @GetMapping("/getByCode")
    public JsonResult<List<SysDictTreeResDto>> getByCode(@RequestParam String groupCode,
                                                         @RequestParam String code,
                                                         @RequestParam String lang) {
        Assert.notNull(groupCode, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(code, DetailedErrorType.PARAM_IS_NULL);
        if (Objects.isNull(lang)) {
            lang = getLang();
        }
        return JsonResponseUtil.succ(sysDictService.getDictChildren(groupCode, code, lang));
    }
}

