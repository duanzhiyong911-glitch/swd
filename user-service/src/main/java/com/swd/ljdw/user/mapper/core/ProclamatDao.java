package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.Proclamat;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 公告
 *
 * @author saiuna
 * @date 2020-12-18 15:19:19
 */
public interface ProclamatDao {

    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    List<Proclamat> getList(Map<String, Object> params);

   Integer getListCount(Map<String, Object> params);

    void update(Proclamat proclamat);

    Proclamat selectById(@Param("proclamatId" ) Long proclamatId);

    void insert(Proclamat proclamat);

    void removeByIds(@Param("array") List<Long> proclamatIds);


    /**
     * 获取总数
     */
    Integer getTotal();

    /**
     * 获取已读数量
     */
    Integer getReadCount(Map<String, Object> map);

    /**
     * 获取已发布公告
     */
    List<Proclamat> popUp(Map<String, Object> map);

    void batchUpdate(Map<String, Object> params);

    /**
     * 获取已读未删除数量
     */
    Integer getReadUnDelCount(Map<String, Object> map);

 List<Proclamat> getListByIds(@Param("proclamationIds") List<Long> proclamatIds);
}
