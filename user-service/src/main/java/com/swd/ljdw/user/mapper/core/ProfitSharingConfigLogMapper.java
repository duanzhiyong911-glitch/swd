package com.swd.ljdw.user.mapper.core;


import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigLog;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigLogDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分账配置日志表 Mapper 接口
 *
 * @author icxxo
 * @version 1.0
 * @date 2023/01/28
 * @since 2023-01-26
 */
public interface ProfitSharingConfigLogMapper {
    /**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param offset            偏移量
     * @param pageSize          行数
     * @param entId             企业（服务商）id
     * @param type              类型
     * @param detail            细节
     * @return page
     */
    List<ProfitSharingConfigLogDTO> selectPage(@Param("offset") int offset, @Param("pageSize") int pageSize,
                                               @Param("entId") Long entId,
                                               @Param("type") Integer type,@Param("detail") String detail);

    /**
     * 分页查询，这里传输的实体时po，根据需要自行修改
     *
     * @param entId             企业（服务商）id
     * @param type              类型
     * @param detail            细节
     * @return page
     */
    Long selectPageCount(@Param("entId") Long entId,@Param("type") Integer type,@Param("detail") String detail);

    /**
     * 根据主键查询
     *
     * @param id 主键id
     * @return ProfitSharingConfinLog 对象
     */
    ProfitSharingConfigLogDTO selectById(Long id);

    /**
     * 插入记录
     *
     * @param profitSharingConfigLog 对象
     * @return int
     */
    int insert(ProfitSharingConfigLog profitSharingConfigLog);

    /**
     * 批量插入
     *
     * @param profitSharingConfigLogList 对象列表
     */
    void insertBatch(List<ProfitSharingConfigLog> profitSharingConfigLogList);

    /**
     * 批量删除
     *
     * @param ids 删除的id列表
     */
    void deleteByBatch(@Param("ids") List<Long> ids);
}
