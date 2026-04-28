package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.pojo.user.usermsgdigestdto.*;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author yanzu
 * @description 用户摘要
 * @create 2023-08-17 17:14
 **/
@FeignClient(name = "user-service", path = "/user-service/userMsgDigest")
public interface RemoteUserMsgDigestService{

    /**
     * 用户摘要消息批量删除
     * @param dto
     * @return
     */
    @PostMapping("/deleteByDetailIds")
    JsonResult<Void> deleteByDetailIds(@RequestBody DeleteByDetailIdsDto dto);

    /**
     * 根据用户和消息类型删除用户摘要消息
     * @param dto
     * @return
     */
    @PostMapping("/deleteAllByUserAndKind")
    JsonResult<Integer> deleteAllByUserAndKind(@RequestBody DeleteAllByUserAndKindDto dto);

    /**
     * 用户摘要消息全部已读
     * @param dto
     * @return
     */
    @PostMapping("/updateReadAll")
    JsonResult updateReadAll(@RequestBody UpdateReadAllDto dto);

    /**
     * 根据消息详情id获取用户摘要消息列表
     * @param dto
     * @return
     */
    @GetMapping("/listByDetailIds")
    JsonResult<List<RemoteUserMsgDigest>> listByDetailIds(@SpringQueryMap ListByDetailIdsDto dto);

    /**
     * 用户摘要消息批量已读
     * @param dto
     * @return
     */
    @PostMapping("/updateReadBatch")
    JsonResult updateReadBatch(@RequestBody UpdateReadBatchDto dto);

    /**
     * 新增用户摘要消息
     * @param userMsgDigest
     * @return
     */
    @PostMapping("/insert")
    JsonResult<Integer> insert(@RequestBody RemoteUserMsgDigest userMsgDigest);

    /**
     * 批量新增用户摘要消息
     * @param userMsgDigests
     * @return
     */
    @PostMapping("/insertBatch")
    JsonResult<Integer> insertBatch(@RequestBody List<RemoteUserMsgDigest> userMsgDigests);


    /**
     * 更新消息摘要
     * @param dto
     * @return
     */
    @PostMapping("/updateAllReadByUserAndKind")
    JsonResult updateAllReadByUserAndKind(@RequestBody UpdateAllReadByUserAndKindDto dto);

    /**
     * 更新消息摘要
     * @param detailId
     * @return
     */
    @PostMapping("/deleteByDetailId")
    JsonResult deleteByDetailId(@RequestBody DeleteByDetailIdDto deleteByDetailIdDto);

    /**
     * 用户摘要消息全部删除
     * @param dto
     * @return
     */
    @PostMapping("/deleteAll")
    JsonResult deleteAll(@RequestBody DeleteAllDto dto);

    /**
     * 用户摘要消息批量删除
     * @param dto
     * @return
     */
    @PostMapping("/deleteBatch")
    JsonResult deleteBatch(@RequestBody UpdateReadBatchDto dto);


    @GetMapping("/listByUser")
    JsonResult<List<RemoteUserMsgDigest>> listByUser(@RequestParam("fkId") Long fkId, @RequestParam("fkIdType") Integer fkIdType);

    @PostMapping("/updateReadByIdsBatch")
    JsonResult<Integer> updateReadByIdsBatch(@RequestParam("ids") String ids,@RequestParam("fkId") Long fkId,@RequestParam("fkIdType") Integer fkIdType);

    @PostMapping("/deleteByIdsBatch")
    JsonResult<Integer> deleteByIdsBatch(@RequestParam("ids") String ids,@RequestParam("fkId") Long fkId,@RequestParam("fkIdType") Integer fkIdType);

    @PostMapping("/delete")
    void delete(@RequestParam("digestIds") String digestIds);
}
