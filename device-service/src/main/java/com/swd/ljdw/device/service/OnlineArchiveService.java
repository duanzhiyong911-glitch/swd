package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.mid.OnlineArchiveDto;
import com.swd.ljdw.device.entity.po.OnlineArchive;
import com.swd.ljdw.device.entity.po.OnlineArchiveNoSub;
import com.swd.ljdw.device.entity.pojo.vo.OnlineListVo;

import java.util.List;
import java.util.Map;

/**
 *
 *
 * @author saiuna
 * @date 2021-01-20 18:41:26
 */
public interface OnlineArchiveService {


    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-01-20 18:41:26
     * @param params 请求参数
     * @return List<OnlineArchive>
     */
    List<OnlineArchive> getList(Map<String, Object> params);

    /**
     * 查询在线归档数据列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param objectIdList 对象列表
     * @param type 对象类型
     * @return List<OnlineArchiveDto>
     */
    OnlineListVo onLineListObject(String startTime, String endTime, Boolean includeSubFlag);

    Integer getListCount(Map<String, Object> params);


    void update(OnlineArchive onlineArchive);

    OnlineArchive selectById(Long onlineId);

//    void insert(OnlineArchive onlineArchive);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-01-20 18:41:26
     */
    void removeByIds(List<Long> onlineIds);

    void insertBatch(List<OnlineArchive> onlineArchives);

    void insertBatchNoSub(List<OnlineArchiveNoSub> onlineArchives);

    void deleteByTime(String entTime);

    void deleteByTimeNoSub(String entTime);
}

