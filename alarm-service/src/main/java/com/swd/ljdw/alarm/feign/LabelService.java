package com.swd.ljdw.alarm.feign;

import com.swd.ljdw.api.pojo.device.RemoteLabelResDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.base.core.annotation.validate.Range;

import java.util.List;

/**
 * 账户service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface LabelService {

		/**
	 * 根据车辆id查找
	 * @param carId
	 * @return
	 */
	List<RemoteLabelResDto> checkLabels(List<Long> labelIds);

	/**
	 * 根据车辆id查找
	 * @param carId
	 * @return
	 */
	RemoteLabelResDto getLabelByTagId(String tagId);
	
	/**
	 * 根据标签id查找
	 * @param labelId
	 * @return
	 */
	RemoteLabelResDto getLabelById(Long labelId);
	
}