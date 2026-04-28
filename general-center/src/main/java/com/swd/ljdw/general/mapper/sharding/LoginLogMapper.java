package com.swd.ljdw.general.mapper.sharding;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.general.SysLogReqDto;
import com.swd.ljdw.general.entity.po.LoginLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
/**
 * 登录dao
 * @author Leon
 * 2017年2月24日 下午4:02:36
 */
@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {
	/**
	 * 添加
	 * @param loginLog
	 */
	int insert(LoginLog loginLog);
	
	/**
	 * 查询分页数据
	 * @param params
	 * @return
	 */
	IPage<LoginLog> queryPage(Page<LoginLog> page, @Param("params") Map<String,Object> params);

	IPage<LoginLog> queryCrossPage(Page<LoginLog> page, @Param("params") SysLogReqDto logReq, @Param("partition") List<List<Long>> partition);

    int clearInvalidLimit(@Param("invalidDateTime") String invalidDateTime, @Param("clearInvalidLimit") int clearInvalidLimit);

	List<LoginLog> queryByLoginTime(@Param("loginTime") String loginTime);
}