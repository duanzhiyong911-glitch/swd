package com.swd.ljdw.device.config.mp.ext;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Repository;

import java.util.Collection;

/**
 * @author xJh
 * @date 2025/7/8
 * 基于MP的 BaseMapper 新增方法： insertBatchSomeColumn/updateAllById
 **/
@Repository
public interface SuperMapper<T>  extends BaseMapper<T> {

    /**
     * 批量插入 仅适用于  mysql 其他数据库有可能有问题
     *
     * @param entityList 实体列表
     * @return 影响行数
     */
    int insertBatchSomeColumn(Collection<?> entityList);


    /**
     * 批量修改 仅适用于  mysql 其他数据库有可能有问题
     *
     * @param entityList 实体列表
     * @return 影响行数
     */
    int updateBatchSomeColumnById(Collection<?> entityList);

}
