package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.Feedback;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.business.ChartDto;
import com.swd.ljdw.user.entity.pojo.vo.FeedbackVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 反馈service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface FeedbackService {  
	/**
	 * 添加
	 * @param feedback
	 */
	void insert(Feedback feedback);

	
	/**
	 * 查找分页数目
	 * @param params
	 * @return
	 */
	Integer queryPageCount(Integer state,String startTime,String endTime);
	
	/**
	 * 查找分页
	 * @param params
	 * @return
	 */
	List<Feedback> queryPage(Integer state,String startTime,String endTime,Integer rowCount,Integer pageNO);

	void addFeedback(Feedback feedback, MultipartFile[] imageFiles);

	Feedback selectById(Integer feedbackId);


	/**
	 * 获取分页
	 * @param params
	 * @author: saiuna
	 * @Date: 2020/12/15  11:25
	 */
    List<Feedback> getList(Map<String, Object> params);

	Integer getListCount(Map<String, Object> params);

	/**
	 * 获取平台类型概览统计
	 * @author: saiuna
	 * @Date: 2020/12/17  14:19
	 */
	List<ChartDto> getPlatformOverview();

	/**
	 * 状态统计
	 * @author: saiuna
	 * @Date: 2020/12/17  14:33
	 */
	List<ChartDto> getStateOverview();

	/**
	 * 反馈类型统计
	 * @author: saiuna
	 * @Date: 2020/12/17  14:38
	 */
	List<ChartDto> getFeedTypeOverview();

	/**
	 * 处理
	 * @param feedback
	 * @param user
	 */
	JsonResult handle(FeedbackVo feedback, TokenUser user);

	JsonResult addFeed(Feedback feedback);
}