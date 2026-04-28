package com.swd.ljdw.alarm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.req.DoorEventStatReq;
import com.swd.ljdw.alarm.entity.dto.res.DoorEventStatRes;
import com.swd.ljdw.alarm.service.DoorEventStatService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.feign.alarm.RemoteDoorContactService;
import com.swd.ljdw.api.pojo.alarm.RemoteDoorEventStatRes;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Objects;

/**
 * @author lrk
 * @date 2025/11/26
 */
@Slf4j
@RestController
@RequestMapping("doorContact")
public class DoorContactController implements RemoteDoorContactService {

    @Autowired
    private DoorEventStatService doorEventStatService;

    @PostMapping("/pageListStat")
    public JsonResult<List<DoorEventStatRes>> pageListStat(@RequestBody @Validated DoorEventStatReq doorEventStatReq,
                                                           @GetSassTokenUser TokenUser tokenUser) {
        if (Objects.isNull(doorEventStatReq.getCarId()) && Objects.isNull(doorEventStatReq.getEntId())) {
            doorEventStatReq.setEntId(tokenUser.getEntId());
        }
        Page<DoorEventStatRes> doorEventStatResPage = doorEventStatService.pageList(doorEventStatReq);
        return JsonResponseUtil.succ(doorEventStatResPage.getRecords(), (int) doorEventStatResPage.getTotal(),
                doorEventStatReq.getPageIndex(), doorEventStatReq.getPageSize());
    }

    @PostMapping("/exportStat")
    public JsonResult<Void> pageListStat(HttpServletResponse response,
                                         @RequestBody @Validated DoorEventStatReq doorEventStatReq,
                                         @RequestHeader("Accept-Language") String lang,
                                         @GetSassTokenUser TokenUser tokenUser) {
        if (Objects.isNull(doorEventStatReq.getCarId()) && Objects.isNull(doorEventStatReq.getEntId())) {
            doorEventStatReq.setEntId(tokenUser.getEntId());
        }
        doorEventStatService.exportStat(response, lang, doorEventStatReq, tokenUser);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/listDoorEventStat")
    public List<RemoteDoorEventStatRes> listDoorEventStat(@RequestParam("carIds") List<Long> carIds,
                                                @RequestParam("startTime") String startTime,
                                                @RequestParam("endTime") String endTime) {
        List<DoorEventStatRes> doorEventStatRes = doorEventStatService.listDoorEventStat(carIds, startTime, endTime);
        return BeanUtil.copyToList(doorEventStatRes, RemoteDoorEventStatRes.class);
    }
}
