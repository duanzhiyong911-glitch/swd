package com.swd.ljdw.multimedia.controller;

import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.entity.dto.CaptureCenterRespVo;
import com.swd.ljdw.multimedia.entity.dto.PageDto;
import com.swd.ljdw.multimedia.entity.dto.req.CaptureCenterReqVo;
import com.swd.ljdw.multimedia.service.CaptureCenterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author ljy
 */
@RestController
@RequestMapping("/captureCenter")
@Api(tags = "抓拍中心")
public class CaptureCenterController extends AbstractController{

    @Autowired
    private CaptureCenterService captureCenterService;

    @ApiOperation("抓拍中心分页查询")
    @PostMapping("/queryCaptureList")
//    @FunctionVersionCheck(functionId = 1046, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<CaptureCenterRespVo>> queryCaptureList(@RequestBody CaptureCenterReqVo captureCenterReqVo) {
        TokenUser user = getTokenUser();
        //默认目标用户为当前登录用户id
        if (captureCenterReqVo.getEntId() == null) {
            captureCenterReqVo.setEntId(user.getEntId());
        }
        PageDto pageDto = new PageDto();
        pageDto.setPageIndex(captureCenterReqVo.getPageIndex());
        pageDto.setPageSize(captureCenterReqVo.getPageSize());
        List<CaptureCenterRespVo> captureList = captureCenterService.getCaptureList(pageDto, captureCenterReqVo);
        return JsonResponseUtil.succ(captureList, pageDto.getTotal(),pageDto.getPageIndex(), pageDto.getPageSize());
    }


    @ApiOperation("删除附件")
    @PostMapping("/deleteAttachment")
    public JsonResult<Integer> deleteAttachment(@RequestBody List<String> attachmentIds){
        return JsonResponseUtil.succ(captureCenterService.deleteAttachment(attachmentIds));
    }

}



