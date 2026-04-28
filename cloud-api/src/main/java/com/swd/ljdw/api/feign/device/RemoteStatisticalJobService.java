package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.commons.result.AjaxResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author Mayn
 */
@FeignClient (name = ServiceName.DEVICE_SERVICE, path = RemoteStatisticalJobService.PATH)
public interface RemoteStatisticalJobService {

	String PATH = "/statistical";

	/**
	 * 手动触发 统计定时器任务
	 * @param jobType 定时器类型 参考枚举 ManuallyJobType
	 */
	@GetMapping ("/executeJobByJobType")
	AjaxResult executeTaskByJobType (@RequestParam ("jobType") Integer jobType, @RequestParam (value = "date", required = false) String date, @RequestParam (value = "statisticalType", required = false) String statisticalType);
}
