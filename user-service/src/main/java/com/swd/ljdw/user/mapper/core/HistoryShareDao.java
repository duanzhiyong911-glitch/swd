package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.user.entity.dto.mid.GetHistoryShareListDto;
import com.swd.ljdw.user.entity.pojo.HistoryShare;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 历史轨迹分享dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface HistoryShareDao {
	/**
	 * 添加
	 * @param feedback
	 */
	void insert(HistoryShare historyShare);
	
	/**
	 * 根据分享id查询
	 * @param shareNO
	 * @return
	 */
	HistoryShare getByShareNO(@Param("shareNO")String shareNO);
	
	/**
	 * 根据用户id查询总数
	 * @param params
	 * @return
	 */
	Integer queryCountByUserId(Map<String, Object> params);
	
	/**
	 * 根据用户id批量查询
	 * @param userId
	 * @return
	 */
	List<HistoryShare> getByUserIdPage(Map<String, Object> params);
	
	/**
	 * 根据分享id更新分享状态
	 * @param shareNO
	 */
	void updateShareState(Map<String, Object> params);
	
	/**
	 * 根据carId查询总数
	 * @param params
	 * @return
	 */
	Integer queryCountByCarId(Map<String, Object> params);
	
	/**
	 * 根据carId分页查询数据
	 * @param params
	 * @return
	 */
	List<HistoryShare> queryByCarIdPage(Map<String, Object> params);

	IPage<HistoryShare> getList(@Param("page") Page<HistoryShare> page, @Param("params") GetHistoryShareListDto dto);
}