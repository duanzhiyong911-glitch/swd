package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.constant.translate.VersionNameTranslate;
import com.swd.ljdw.device.convertor.CarImportConvertor;
import com.swd.ljdw.device.entity.dto.CarImportDetailReqDto;
import com.swd.ljdw.device.entity.dto.CarImportDetailResDto;
import com.swd.ljdw.device.entity.dto.res.CarImportResDto;
import com.swd.ljdw.device.entity.po.CarImport;
import com.swd.ljdw.device.entity.pojo.query.CarImportReq;
import com.swd.ljdw.device.service.CarImportDetailService;
import com.swd.ljdw.device.service.CarImportService;
import com.swd.ljdw.device.service.LanguageTransService;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 导入批次
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Api(tags = "导入批次")
@RestController
@RequestMapping("/car/import")
public class CarImportController extends AbstractController {

    @Autowired
    private CarImportService carImportService;
    @Autowired
    private CarImportDetailService carImportDetailService;
    @Autowired
    private LanguageTransService languageTransService;
    /**
     * 导入批次
     * @date 2021-01-29 21:51:02
     */
    @ApiOperation("获取车辆导入批次")
    @PostMapping("/list")
    // @RequiresPermissions("device:import:record:list")
    public JsonResult<List<CarImportResDto>> list(@RequestBody CarImportReq req){
        IPage<CarImport> carImportIPage = carImportService.getList(getTokenUser(), req);
        List<CarImportResDto> carImportResDtoList = CarImportConvertor.INSTANCE.toCarImportResDtoList(carImportIPage.getRecords());
        TokenUser tokenUser = getTokenUser();
        Map<Integer, String> VersionNameTranslateMap = languageTransService.translate(TranslationTypeEnum.OTHER, VersionNameTranslate.TRANS_CODE_LIST, tokenUser.getLang());
        carImportResDtoList.forEach(item->{
            Integer code = VersionNameTranslate.TRANS_CODE_MAP.get(item.getFuncPackName());
            String versionName = VersionNameTranslateMap.get(code);
            if(StringUtil.isNotBlank(versionName)){
                item.setFuncPackName(versionName);
            }
        });
        return JsonResponseUtil.succ(carImportResDtoList, Math.toIntExact(carImportIPage.getTotal()));
    }

    /**
     * 导入总数
     * @Date: 2021/2/1  13:47
     */
    @ApiOperation("获取车辆导入总数")
    @PostMapping("/importCount")
    // @RequiresPermissions("device:import:record:list")
    public JsonResult<Long> count(@RequestBody CarImportReq req){
        return JsonResponseUtil.succ(carImportService.getImportCount(getTokenUser(), req));
    }

    /**
     * 导入详情
     * @Date: 2021/2/1  9:38
     */
    @ApiOperation("获取车辆导入批次详情")
    @PostMapping("/detail")
    public JsonResult<List<CarImportDetailResDto>> detail(@RequestBody CarImportDetailReqDto req){
        Assert.notNull(req.getImportId(), DetailedErrorType.PARAM_IS_NULL);
        IPage<CarImportDetailResDto> resPage = carImportDetailService.getList(getTokenUser(), req);
        return JsonResponseUtil.succ(resPage.getRecords(), Math.toIntExact(resPage.getTotal()));
    }

}
