package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.ProclamatRead;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;


/**
 * 公告
 * @author saiuna
 * @date 2020-12-18 15:19:19
 */
public interface ProclamatReadDao {

    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    List<ProclamatRead> getList(@Param("params" ) Map<String, Object> params);

    void update(ProclamatRead proclamatread);

    ProclamatRead selectById(@Param("readId" ) Long readId);

    ProclamatRead selectByProclamatId(@Param("params") Map<String, Object> params);

    void updateBatchReadOrDeleted(Map<String, Object> params);

    void insert(ProclamatRead proclamatread);

    void batchInsert(Map<String, Object> params);

    /**
     * 根据公告编号批量删除
     * @author: saiuna
     * @Date: 2020/12/22  15:38
     */
    void deleteByProclamatIds(@Param("array") List<Long> proclamatIds);

    void updateBatchRead(Map<String, Object> params);

    List<Long> getByUser(Map<String, Object> params);

    List<ProclamatRead> getListByUser(Map<String, Object> params);
}
