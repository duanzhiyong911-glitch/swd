package com.swd.ljdw.user.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.HistoryTrajectoryDTO;
import com.swd.ljdw.user.entity.dto.req.*;
import com.swd.ljdw.user.entity.dto.res.HistoryShareResDto;
import com.swd.ljdw.user.entity.dto.res.ShareHistoryTrajectoryResDto;
import com.swd.ljdw.user.entity.pojo.HistoryShare;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 历史轨迹分享service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface HistoryShareService {  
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
	HistoryShare getByShareNO(String shareNO);
	
	/**
	 * 根据用户id查询总数
	 * @param userId
	 * @return
	 */
	Integer queryCountByUseId(Long userId);
	
	/**
	 * 根据用户id查询
	 * @param userId
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	List<HistoryShare> getByUserIdPage(Long userId,Integer rowCount,Integer pageNO);
	
	/**
	 * 
	 * @param shareNO
	 */
	void updateShareState(String shareNO ,Integer shareState);
	
	/**
	 * 根据card查询总数
	 * @param carId
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	Integer queryByCarId(Long carId,String startTime,String endTime);
	
	/**
	 * 根据carId分页查询数据
	 * @param carId
	 * @param rowCount
	 * @param pageNO
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	List<HistoryShare> getByCarIdPage(Long carId,Integer rowCount,Integer pageNO,String startTime,String endTime);

	ShareHistoryTrajectoryResDto getHistoryTrajectory(HistoryTrajectoryDTO historyTrajectoryDTO);

    String addNews(TokenUser tokenUser, AddNewsHistoryShareReqDto reqDto);

	IPage<HistoryShareResDto> getList(TokenUser tokenUser, GetHistoryShareListReqDto reqDto);

	void listExport(TokenUser tokenUser, GetHistoryShareListReqDto reqDto, HttpServletResponse response);

	String add(TokenUser tokenUser, AddHistoryShareReqDto reqDto);

    String addForTrack(TokenUser tokenUser, AddForTrackReqDto reqDto);

	String addForTrackShare(TokenUser tokenUser, AddForTrackShareReqDto reqDto);
}