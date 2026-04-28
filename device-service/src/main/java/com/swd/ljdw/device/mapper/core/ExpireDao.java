package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.Expire;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Map;

@Mapper
public interface ExpireDao {

    int deleteById(Long expireId);
    /**
     * 报存
     * @param record 车辆到期统计
     * @return 成功数量
     */
    int insert(Expire record);

    Expire selectById(Long expireId);

    /**
     * 车辆到期统计修改
     * @param record 车辆到期统计
     * @return 修改成功数量
     */
    int updateById(Expire record);
    /**
     * 个人统计信息
     * @param map 筛选参数
     * @return Expire
     */
    Expire getByUser(Map<String, Object> map);

    Expire getById(@Param("expireId")Long expireId);

    Expire getByFkId(@Param("fkId") Long fkId, @Param("fkIdType") Integer fkIdType);
}