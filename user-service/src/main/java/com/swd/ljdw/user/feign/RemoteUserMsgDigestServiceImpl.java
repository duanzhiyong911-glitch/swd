package com.swd.ljdw.user.feign;

import com.swd.ljdw.api.feign.user.RemoteUserMsgDigestService;
import com.swd.ljdw.api.pojo.user.usermsgdigestdto.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.UserConvertor;
import com.swd.ljdw.user.entity.pojo.UserMsgDigest;
import com.swd.ljdw.user.service.UserMsgDigestService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author yanzu
 * @description 用户摘要
 * @create 2023-08-17 17:18
 **/
@RestController
@RequestMapping("/user-service/userMsgDigest")
public class RemoteUserMsgDigestServiceImpl implements RemoteUserMsgDigestService {

    @Autowired
    private UserMsgDigestService userMsgDigestService;

    @Override
    @ApiOperation("用户摘要消息批量删除")
    @ApiImplicitParam(name = "dto", value = "dto")
    @PostMapping("/deleteByDetailIds")
    public JsonResult<Void> deleteByDetailIds(@RequestBody DeleteByDetailIdsDto dto){
        userMsgDigestService.deleteByDetailIds(dto.getMaintainMsgIds(), dto.getFkId(),dto.getFkIdType());
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("根据用户和消息类型删除用户摘要消息")
    @ApiImplicitParam(name = "dto", value = "dto")
    @PostMapping("/deleteAllByUserAndKind")
    public JsonResult<Integer> deleteAllByUserAndKind(@RequestBody DeleteAllByUserAndKindDto dto){
        Integer i = userMsgDigestService.deleteAllByUserAndKind(dto.getPrimaryKind(),
                dto.getFkId(),
                dto.getFkIdType(),
                dto.getReadFlag(),
                dto.getMinorKind());
        return JsonResponseUtil.succ(i);
    }

    @Override
    @ApiOperation("用户摘要消息全部已读")
    @ApiImplicitParam(name = "dto", value = "dto")
    @PostMapping("/updateReadAll")
    public JsonResult updateReadAll(@RequestBody UpdateReadAllDto dto){
        userMsgDigestService.updateReadAll(dto.getPrimaryKind(),
                dto.getFkId(),
                dto.getFkIdType(),
                dto.getMinorKind());
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("根据消息详情id获取用户摘要消息列表")
    @ApiImplicitParam(name = "dto", value = "dto")
    @GetMapping("/listByDetailIds")
    public JsonResult<List<RemoteUserMsgDigest>> listByDetailIds(ListByDetailIdsDto dto){
        List<UserMsgDigest> userMsgDigests = userMsgDigestService.listByDetailIds(dto.getDetailIds(),
                dto.getFkId(), dto.getFkIdType());
        return JsonResponseUtil.succ(UserConvertor.INSTANCE.userMsgDigestsToRemotes(userMsgDigests));
    }

    @Override
    @ApiOperation("用户摘要消息批量已读")
    @ApiImplicitParam(name = "dto", value = "dto")
    @PostMapping("/updateReadBatch")
    public JsonResult updateReadBatch(@RequestBody UpdateReadBatchDto dto){
        userMsgDigestService.updateReadBatch(dto.getIds(),
                dto.getKindAndIds(),
                dto.getFkId(),
                dto.getFkIdType());
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("新增用户摘要消息")
    @ApiImplicitParam(name = "userMsgDigest", value = "userMsgDigest")
    @PostMapping("/insert")
    public JsonResult<Integer> insert(@RequestBody RemoteUserMsgDigest remoteUserMsgDigest){
        UserMsgDigest userMsgDigest = UserConvertor.INSTANCE.remoteUserMsgDigestToMsgDigest(remoteUserMsgDigest);
        Integer i = userMsgDigestService.insert(userMsgDigest);
        return JsonResponseUtil.succ(i);
    }

    @Override
    @ApiOperation("批量新增用户摘要消息")
    @ApiImplicitParam(name = "userMsgDigests", value = "userMsgDigests")
    @PostMapping("/insertBatch")
    public JsonResult<Integer> insertBatch(@RequestBody List<RemoteUserMsgDigest> remoteUserMsgDigests){
        List<UserMsgDigest> userMsgDigests = UserConvertor.INSTANCE.remoteUserMsgDigestsToMsgDigests(remoteUserMsgDigests);
        Integer i = userMsgDigestService.insertBatch(userMsgDigests);
        return JsonResponseUtil.succ(i);
    }

    @Override
    @PostMapping("/updateAllReadByUserAndKind")
    public JsonResult updateAllReadByUserAndKind(@RequestBody UpdateAllReadByUserAndKindDto dto) {
        userMsgDigestService.updateAllReadByUserAndKind(dto.getPrimaryKind(),
                dto.getUserId(),dto.getUserType(),dto.getMinorKind());
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/deleteByDetailId")
    public JsonResult deleteByDetailId(@RequestBody DeleteByDetailIdDto deleteByDetailIdDto) {
        userMsgDigestService.deleteByDetailId(deleteByDetailIdDto);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/deleteAll")
    public JsonResult deleteAll(@RequestBody DeleteAllDto dto) {
        userMsgDigestService.deleteAll(dto.getPrimaryKinds(),dto.getFkId(),dto.getFkIdType(),dto.getReadFlag(),dto.getAlarmType());
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/deleteBatch")
    public JsonResult deleteBatch(@RequestBody UpdateReadBatchDto dto) {
        userMsgDigestService.deleteBatch(dto.getIds(),dto.getKindAndIds(),dto.getFkId(),dto.getFkIdType());
        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping("/listByUser")
    public JsonResult<List<RemoteUserMsgDigest>> listByUser(@RequestParam("fkId") Long fkId,@RequestParam("fkIdType") Integer fkIdType) {
        List<UserMsgDigest> userMsgDigests = userMsgDigestService.listByUser(fkId, fkIdType);
        return JsonResponseUtil.succ(UserConvertor.INSTANCE.userMsgDigestsToRemotes(userMsgDigests));
    }

    @Override
    @PostMapping("/updateReadByIdsBatch")
    public JsonResult<Integer> updateReadByIdsBatch(String ids, Long fkId, Integer fkIdType) {
        Integer integer = userMsgDigestService.updateReadByIdsBatch(ids, fkId, fkIdType);
        return JsonResponseUtil.succ(integer);
    }

    @Override
    @PostMapping("/deleteByIdsBatch")
    public JsonResult<Integer> deleteByIdsBatch(String ids, Long fkId, Integer fkIdType) {
        Integer integer = userMsgDigestService.deleteByIdsBatch(ids, fkId, fkIdType);
        return JsonResponseUtil.succ(integer);
    }

    @Override
    public void delete(String digestIds) {
        userMsgDigestService.delete(digestIds);
    }
}
