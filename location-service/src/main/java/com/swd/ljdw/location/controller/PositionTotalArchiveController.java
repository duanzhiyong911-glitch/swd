package com.swd.ljdw.location.controller;

import com.swd.ljdw.api.feign.location.RemotePositionTotalArchiveService;
import com.swd.ljdw.api.pojo.location.position.PositionTotalArchiveDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.convertor.PositionTotalArchiveConvertor;
import com.swd.ljdw.location.entity.po.PositionTotalArchive;
import com.swd.ljdw.location.service.PositionTotalArchiveService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "归档数据-总数")
@RestController
@RequestMapping("/positionTotalArchive")
public class PositionTotalArchiveController implements RemotePositionTotalArchiveService {

    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;


    @Override
    @PostMapping("/insert")
    public JsonResult<Integer> insert(@RequestBody PositionTotalArchiveDto dto) {
        PositionTotalArchive positionTotalArchive = PositionTotalArchiveConvertor.INSTANCE.dtoToPo(dto);
        positionTotalArchiveService.insert(positionTotalArchive);
        return JsonResponseUtil.succ(1);
    }

    @Override
    @GetMapping("/selectById")
    public JsonResult<PositionTotalArchiveDto> selectById(@RequestParam Long carId){
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
        PositionTotalArchiveDto positionTotalArchiveDto = PositionTotalArchiveConvertor.INSTANCE.poToDto(positionTotalArchive);
        return JsonResponseUtil.succ(positionTotalArchiveDto);
    }

    @Override
    @GetMapping("/deleteByImei")
    public JsonResult<Integer> deleteByImei(@RequestParam String imei){
        positionTotalArchiveService.deleteByImei(imei);
        return JsonResponseUtil.succ(1);
    }

    @Override
    @PostMapping("/selectByIds")
    public JsonResult<List<PositionTotalArchiveDto>> selectByIds(@RequestBody List<Long> carIds){
        List<PositionTotalArchive> positionTotalArchives = positionTotalArchiveService.selectByIds(carIds);
        List<PositionTotalArchiveDto> positionTotalArchiveDtos = PositionTotalArchiveConvertor.INSTANCE.toDtoList(positionTotalArchives);
        return JsonResponseUtil.succ(positionTotalArchiveDtos);
    }

    @Override
    public JsonResult<Void> delByImeiList(List<String> imeiList) {
        positionTotalArchiveService.delByImeiList(imeiList);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> delByImeiStr(String imeiStr) {
        positionTotalArchiveService.delByImeiStr(imeiStr);
        return JsonResponseUtil.succ();
    }
}
