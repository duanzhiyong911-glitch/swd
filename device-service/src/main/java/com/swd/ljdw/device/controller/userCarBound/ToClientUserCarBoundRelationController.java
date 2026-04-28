package com.swd.ljdw.device.controller.userCarBound;

import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.controller.AbstractController;
import com.swd.ljdw.device.entity.dto.ClientUserCarBoundRelationDto;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.service.ClientUserCarBoundRelationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@Api(tags = "C端APP-用户绑定关系设备")
@RestController
@RequestMapping("/toClient/userCarBoundRelation")
@Slf4j
public class ToClientUserCarBoundRelationController extends AbstractController {


    @Autowired
    private ClientUserCarBoundRelationService clientUserCarBoundRelationService;



    @ApiOperation(value = "单号管理-新增")
    @PostMapping("/amazonOrderInsert")
    public JsonResult amazonOrderInsert(@RequestBody ClientUserCarBoundRelationDto clientUserCarBoundRelationDto){
        ToClientUser userToken = getToClientUser();
        boolean b = clientUserCarBoundRelationService.insertOne(clientUserCarBoundRelationDto.getAmazonOrder());
        if (b){
            return JsonResponseUtil.succ();
        }
        return JsonResponseUtil.fail(SourceErrorType.SERVICE);
    }

    @ApiOperation(value = "单号管理-excel导入")
    @PostMapping("/amazonOrderExcelImport")
    public JsonResult amazonOrderExcelImport(@RequestParam MultipartFile file){
        ToClientUser userToken = getToClientUser();
        boolean b = clientUserCarBoundRelationService.insertByExcel(file);
        if (b){
            return JsonResponseUtil.succ();
        }
        return JsonResponseUtil.fail(SourceErrorType.SERVICE);
    }

    @ApiOperation(value = "单号管理-列表查询")
    @GetMapping("/amazonOrderSelect")
    public JsonResult amazonOrderSelect(ClientUserCarBoundRelationDto clientUserCarBoundRelationDto){
        JsonResult jsonResult = clientUserCarBoundRelationService.selectList(clientUserCarBoundRelationDto);
        return jsonResult;
    }

    @ApiOperation(value = "单号管理-编辑")
    @PostMapping("/amazonOrderUpdate")
    public JsonResult amazonOrderUpdate(@RequestBody ClientUserCarBoundRelationDto clientUserCarBoundRelationDto){
        ToClientUser userToken = getToClientUser();
        int update = clientUserCarBoundRelationService.updateAmazonOrder(clientUserCarBoundRelationDto);
        if (update <= 0){
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "单号管理-删除")
    @PostMapping("/amazonOrderDelete")
    public JsonResult amazonOrderDelete(@RequestBody ClientUserCarBoundRelationDto clientUserCarBoundRelationDto){
        ToClientUser userToken = getToClientUser();
        boolean b = clientUserCarBoundRelationService.delete(clientUserCarBoundRelationDto.getAmazonOrderList());
        if (b){
            return JsonResponseUtil.succ();
        }
        return JsonResponseUtil.fail(SourceErrorType.SERVICE);
    }

}
