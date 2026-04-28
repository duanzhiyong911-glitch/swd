package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.Feedback;
import com.swd.ljdw.user.entity.pojo.business.ChartDto;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 反馈dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface FeedbackDao {
	/**
	 * 添加
	 * @param feedback
	 */
	void insert(Feedback feedback);
	
	/**
	 * 处理
	 * @param feedback
	 */
	void handle(Feedback feedback);
	
	/**
	 * 查找分页数目
	 * @param params
	 * @return
	 */
	Integer queryPageCount(Map<String,Object> params);
	
	/**
	 * 查找分页
	 * @param params
	 * @return
	 */
	List<Feedback> queryPage(Map<String,Object> params);

	/**
	 * 获取反馈信息
	 * @author: saiuna
	 * @Date: 2020/12/14  15:42
	 */
	Feedback selectById(@Param("feedbackId") Integer feedbackId);

	/**
	 * 获取分页
	 * @author: saiuna
	 * @Date: 2020/12/15  11:26
	 */
    List<Feedback> getList(Map<String, Object> params);

    /**
     * 分页数量
     * @author: saiuna
     * @Date: 2020/12/15  11:27
     */
	Integer getListCount(Map<String, Object> params);

	/**
	 * 获取平台类型统计
	 * @author: saiuna
	 * @Date: 2020/12/17  14:28
	 */
	List<ChartDto> getPlatformOverview();

	/**
	 * 状态统计
	 * @author: saiuna
	 * @Date: 2020/12/17  14:28
	 */
	List<ChartDto> getStateOverview();

	/**
	 * 反馈类型统计
	 * @author: saiuna
	 * @Date: 2020/12/17  14:38
	 */
	List<ChartDto> getFeedTypeOverview();
}