package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasMachineReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasMachineRespDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasVersionReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasVersionVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteSaasVersionService.PATH)
public interface RemoteSaasVersionService {

    String PATH = "/saas/versionManage";

    /**
     * 根据版本id查询列表
     * @param reqDto 入参
     * @return List<RemoteSaasVersion>
     */
    @PostMapping("/getListByIds")
    JsonResult<List<RemoteSaasVersionVo>> getListByIds(@RequestBody RemoteSaasVersionReqDto reqDto);


    /**
     * 根据版本id查询列表
     * @param reqDto 入参
     * @return List<RemoteSaasVersion>
     */
    @PostMapping("/getBoundMachineTypeByVersionId")
    JsonResult<List<RemoteSaasMachineRespDto>> getBoundMachineTypeByVersionId(@RequestBody RemoteSaasMachineReqDto reqDto);

}
