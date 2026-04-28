package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.req.ProclamationReadReq;
import com.swd.ljdw.user.entity.pojo.ProclamatRead;

import java.util.List;
import java.util.Map;

/**
 * 公告-用户已读
 *
 * @author saiuna
 * @date 2020-12-18 15:19:19
 */
public interface ProclamatReadService {

    /**
     * 获取公告列表
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    List<ProclamatRead> getList(Map<String, Object> params);

    void batchInsert(Map<String, Object> params);

    void update(ProclamatRead proclamatread);

    /**
     * 批量已读或删除
     * @author: saiuna
     * @Date: 2020/12/18  18:33
     */
    void updateBatchReadOrDeleted(Map<String, Object> params);

    ProclamatRead selectById(Long readId);

    ProclamatRead selectByProclamatId(Map<String, Object> params);

    void insert(ProclamatRead proclamatread);


    void removeByIds(List<Long> asList);

    List<ProclamatRead> getListByUser(Map<String, Object> params);

    /**
     * 批量已读
     * @author: saiuna
     * @Date: 2020/12/18  18:33
     */
    void updateBatchRead(Map<String, Object> params);

    void updateBatchRead(TokenUser user, List<Long> proclamatIds, String clientType, String appVersion);

    /**
     * 根据公告批量删除
     * @author: saiuna
     * @Date: 2020/12/22  15:37
     */
    void deleteByProclamatIds(List<Long> list);

    List<Long> getByUser(Map<String, Object> params);

    void updateReadAll(TokenUser user, ProclamationReadReq readReq);

    void deleteUserMsg(TokenUser user, List<Long> proclamatIds);

    void cancelRemind(TokenUser user, Long proclamatId);
}

