package com.swd.ljdw.function.pack.controller.version;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.feign.function.pack.RemoteSaasVersionAgentConfigService;
import com.swd.ljdw.api.pojo.function.pack.RemoteEntDeleteReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteEntUpdateReqDto;
import com.swd.ljdw.api.pojo.function.pack.UpdateChildEntVersionReqDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.entity.dto.versionAgent.VersionAgentConfigDeleteDTO;
import com.swd.ljdw.function.pack.entity.dto.versionAgent.VersionAgentConfigQueryDTO;
import com.swd.ljdw.function.pack.entity.dto.versionAgent.VersionAgentConfigSaveDTO;
import com.swd.ljdw.function.pack.entity.dto.versionAgent.VersionAgentConfigUpdateDTO;
import com.swd.ljdw.function.pack.entity.vo.versionAgent.VersionAgentConfigVO;
import com.swd.ljdw.function.pack.service.VersionAgentConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "SaaS-价格管理-版本代理配置")
@RestController
@RequestMapping(RemoteSaasVersionAgentConfigService.PATH)
public class VersionAgentConfigController implements RemoteSaasVersionAgentConfigService {

    @Autowired
    private VersionAgentConfigService versionAgentConfigService;

    @ApiOperation("新增版本代理配置")
    @PostMapping(value = "/save", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> save(@RequestBody VersionAgentConfigSaveDTO reqDto) {
        if (CollUtil.isEmpty(reqDto.getAgentConfigDetailSaveDTOs())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        versionAgentConfigService.save(reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新版本代理配置")
    @PostMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> update(@RequestBody VersionAgentConfigUpdateDTO versionAgentConfigUpdateDTO) {
        if (CollUtil.isEmpty(versionAgentConfigUpdateDTO.getAgentConfigDetailUpdateDTOs())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        Assert.notNull(versionAgentConfigUpdateDTO.getId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(versionAgentConfigUpdateDTO.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        versionAgentConfigService.update(versionAgentConfigUpdateDTO);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("删除自身及其下级的代理配置")
    @PostMapping(value = "/deleteSelfAndChildAgentConfig", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Void> deleteSelfAndChildAgentConfig(@RequestBody VersionAgentConfigDeleteDTO versionAgentConfigDeleteDTO) {
        versionAgentConfigService.deleteSelfAndChildAgentConfig(versionAgentConfigDeleteDTO);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("通过主键查询版本代理配置")
    @GetMapping(value = "/queryById")
    public JsonResult<VersionAgentConfigVO> queryById(@RequestParam Long id) {
        return JsonResponseUtil.succ(versionAgentConfigService.queryById(id));
    }

    /**
     * TODO 这个接口超级慢
     * @param versionAgentConfigQueryDTO
     * @return
     */
    @ApiOperation("分页查询版本代理配置列表")
    @PostMapping(value = "/getList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<VersionAgentConfigVO>> getList(@RequestBody VersionAgentConfigQueryDTO versionAgentConfigQueryDTO) {
        Page<VersionAgentConfigVO> pageResult = versionAgentConfigService.getList(versionAgentConfigQueryDTO);
        return JsonResponseUtil.succ(pageResult.getRecords(), (int) pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    public JsonResult<Void> updateChildEntVersionConfig(UpdateChildEntVersionReqDto reqDto) {
        Assert.notNull(reqDto.getParentEntId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getTargetEntId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getEntLevel(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notEmptyCollect(reqDto.getChildEntIdList(), DetailedErrorType.PARAM_IS_NULL);
        versionAgentConfigService.updateChildEntVersionConfig(reqDto);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Boolean> checkSaasVersionAgentConfigExists(Long entId, Long versionId) {
        Assert.notNull(entId, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(versionId, DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(versionAgentConfigService.checkSaasVersionAgentConfigExists(entId, versionId));
    }

    @Override
    public JsonResult<Void> updateEnt(@RequestBody RemoteEntUpdateReqDto entUpdateReqDto) {
        Assert.notNull(entUpdateReqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(entUpdateReqDto.getEntName(), DetailedErrorType.PARAM_IS_NULL);
        versionAgentConfigService.updateEnt(entUpdateReqDto);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> deleteEnt(@RequestBody RemoteEntDeleteReqDto entDeleteReqDto) {
        Assert.notNull(entDeleteReqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        versionAgentConfigService.deleteEnt(entDeleteReqDto);
        return JsonResponseUtil.succ();
    }

}
