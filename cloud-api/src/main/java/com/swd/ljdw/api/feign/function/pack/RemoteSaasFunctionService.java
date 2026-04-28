package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteFunctionVo;
import com.swd.ljdw.api.pojo.function.pack.RemoteSummaryOrderDeviceReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSummaryOrderDeviceVo;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteSaasFunctionService.PATH)
public interface RemoteSaasFunctionService {

    String PATH = "/saas/function";

    /**
     * 根据版本id查询列表
     * @param TokenUser 入参
     * @return Map<String, RemoteFunctionVo>
     */
    @PostMapping("/getAvailableFuncByLoginFeign")
    JsonResult<Map<String, RemoteFunctionVo>> getAvailableFuncByLoginFeign(@RequestBody TokenUser tokenUser);

	/**
	 * 统计订单续费设备数量
	 * @return RemoteSummaryOrderDeviceVo
	 */
	@PostMapping("/summaryOrderRenewedDeviceCount")
	JsonResult<RemoteSummaryOrderDeviceVo> summaryOrderRenewedDeviceCount (@RequestBody RemoteSummaryOrderDeviceReqDto reqDto);
}
