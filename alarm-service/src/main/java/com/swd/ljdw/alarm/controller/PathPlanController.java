package com.swd.ljdw.alarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanAddDto;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanQueryDto;
import com.swd.ljdw.alarm.entity.dto.req.PathPlanUpdateDto;
import com.swd.ljdw.alarm.entity.dto.res.PathPlanVo;
import com.swd.ljdw.alarm.service.PathPlanService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.feign.alarm.RemotePathPlanService;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/7
 */
@Api(tags = "路径规划")
@RequestMapping(RemotePathPlanService.PATH)
@RestController
public class PathPlanController extends AbstractController implements RemotePathPlanService {
    @Autowired
    private PathPlanService pathPlanService;

    /**
     * 查询路线
     * */
    @ApiOperation("查询路线")
    @PostMapping("/query")
    public JsonResult<List<PathPlanVo>> query(@RequestBody PathPlanQueryDto dto){
        TokenUser tokenUser = getTokenUser();
        IPage<PathPlanVo> pathPlanVoPage = pathPlanService.query(dto, tokenUser);
        return JsonResponseUtil.succ(pathPlanVoPage.getRecords(), Math.toIntExact(pathPlanVoPage.getTotal()));
    }

    /**
     * 删除路线
     * */
    @ApiOperation("删除路线")
    @ApiImplicitParam(name = "id", value = "id")
    @OperationLog(module = BusinessType.PATH, action = OperationType.DELETE)
    @DeleteMapping("/delete")
    public JsonResult<Void> delete(Long id){
        pathPlanService.deleteById(id, getTokenUser());
        return JsonResponseUtil.succ();
    }

    /**
     * 新增路线
     * */
    @ApiOperation("新增路线")
    @ApiImplicitParam(name = "pathPlanAddDto", value = "添加规划路线dto")
    @OperationLog(module = BusinessType.PATH, action = OperationType.INSERT)
    @PostMapping("/add")
    public JsonResult<Void> add(@RequestBody PathPlanAddDto pathPlanAddDto){
        TokenUser tokenUser = getTokenUser();
        pathPlanAddDto.checkParam(tokenUser.getLang());
        pathPlanService.add(pathPlanAddDto, getTokenUser());
        return JsonResponseUtil.succ();
    }

    /**
     * 更新路线
     */
    @ApiOperation("更新路线")
    @ApiImplicitParam(name = "dto", value = "更新路线dto")
    @OperationLog(module = BusinessType.PATH, action = OperationType.UPDATE)
    @PutMapping("/update")
    public JsonResult<Void> update(@RequestBody PathPlanUpdateDto dto){
        dto.checkParam();
        pathPlanService.update(dto, getTokenUser());
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<List<RemotePathPlanVo>> queryApi(RemotePathPlanQueryReqDto queryReqDto) {
        RemotePathPlanQueryDto dto = queryReqDto.getDto();
        TokenUser user = queryReqDto.getUser();
        IPage<PathPlanVo> pathPlanVoPage = pathPlanService.query(BeanUtil.copyToEntity(dto, PathPlanQueryDto.class), user);
        return JsonResponseUtil.succ(BeanUtil.copyToList(pathPlanVoPage.getRecords(), RemotePathPlanVo.class));
    }

    @Override
    public JsonResult<Void> deleteByIdApi(RemotePathPlanDeleteReqDto deleteReqDto) {
        Long id = deleteReqDto.getId();
        TokenUser user = deleteReqDto.getUser();
        pathPlanService.deleteById(id, user);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> addApi(RemotePathPlanAddReqDto addReqDto) {
        RemotePathPlanAddDto pathPlanAddDto = addReqDto.getDto();
        TokenUser user = addReqDto.getUser();
        pathPlanAddDto.checkParam(user.getLang());
        pathPlanService.add(BeanUtil.copyToEntity(pathPlanAddDto, PathPlanAddDto.class), getTokenUser());
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> updateApi(RemotePathPlanUpdateReqDto updateReqDto) {
        RemotePathPlanUpdateDto dto = updateReqDto.getDto();
        dto.checkParam();
        pathPlanService.update(BeanUtil.copyToEntity(dto, PathPlanUpdateDto.class), getTokenUser());
        return JsonResponseUtil.succ();
    }

}
