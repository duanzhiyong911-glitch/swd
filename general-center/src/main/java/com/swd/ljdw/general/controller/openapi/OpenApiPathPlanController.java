package com.swd.ljdw.general.controller.openapi;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.feign.alarm.RemotePathPlanService;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.location.business.RemoteTrancePathDto;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "开放api路径规划")
@RequestMapping("openapi/pathPlan")
@RestController
public class OpenApiPathPlanController extends AbstractController {

    @Autowired
    private RemotePathPlanService pathPlanService;
    @Autowired
    private RemotePositionService remotePositionService;

    /**
     * 查询路线
     * */
    @ApiOperation("查询路线")
    @PostMapping("/query")
    public JsonResult<List<PathPlanVo>> query(@RequestBody PathPlanQueryDto dto){
        TokenUser tokenUser = getTokenUser();
        JsonResult<List<RemotePathPlanVo>> jsonResult = pathPlanService.queryApi(new RemotePathPlanQueryReqDto(BeanUtil.copyToEntity(dto, RemotePathPlanQueryDto.class), tokenUser));
        List<RemotePathPlanVo> list = jsonResult.getData();
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, PathPlanVo.class), Math.toIntExact(list.size()));
    }

    /**
     * 删除路线
     * */
    @ApiOperation("删除路线")
    @ApiImplicitParam(name = "id", value = "id")
    @OperationLog(module = BusinessType.PATH, action = OperationType.DELETE)
    @DeleteMapping("/delete")
    public JsonResult<Void> delete(Long id){
        pathPlanService.deleteByIdApi(new RemotePathPlanDeleteReqDto(id, getTokenUser()));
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
        pathPlanService.addApi(new RemotePathPlanAddReqDto(BeanUtil.copyToEntity(pathPlanAddDto, RemotePathPlanAddDto.class), getTokenUser()));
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
        pathPlanService.updateApi(new RemotePathPlanUpdateReqDto(BeanUtil.copyToEntity(dto, RemotePathPlanUpdateDto.class), getTokenUser()));
        return JsonResponseUtil.succ();
    }


    /**
     * 轨迹绘制获取线路
     * */
    @ApiOperation("轨迹绘制获取线路")
    @ApiImplicitParam(name = "dto", value = "轨迹绘制dto")
    @PostMapping("/getTracePath")
    public JsonResult<List<Position>> getTracePath(@RequestBody TrancePathDto dto){
        JsonResult<List<PositionDto>> jsonResult = remotePositionService.getTracePath(BeanUtil.copyToEntity(dto, RemoteTrancePathDto.class));
        List<Position> positions = BeanUtil.copyToList(jsonResult.getData(), Position.class);
        return JsonResponseUtil.succ(positions);
    }

}
