package com.swd.ljdw.general.mapper.sharding;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.general.SysLogReqDto;
import com.swd.ljdw.general.entity.po.SysLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统日志
 * @author: saiuna
 * @Date: 2020/9/7  19:18
 */
@Mapper
public interface SysLogMapper extends BaseMapper<SysLog> {
    void save(SysLog sysLog);

    IPage<SysLog> getList(@Param("page") Page<SysLog> page, @Param("params") SysLogReqDto params, @Param("partition") List<List<Long>> partition);

    int clearInvalidLimit(@Param("invalidDateTime") String invalidDateTime, @Param("clearInvalidLimit") int clearInvalidLimit);
}
