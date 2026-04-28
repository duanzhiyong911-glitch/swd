package com.swd.ljdw.api.feign.general;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/29
 */
@FeignClient(name = ServiceName.GENERAL_SERVICE, path = RemoteLanguageTransService.PATH)
public interface RemoteLanguageTransService {
    String PATH = "/base/lang";


    @PostMapping("/refreshCacheByCode")
    JsonResult<Void> refreshCacheByCode(@RequestBody List<Integer> codeList);


    @PostMapping("/getLanguageByCode")
    JsonResult<LanguageTransVo> getLanguageByCode(@RequestBody RemoteGetLanguageByCodeReqDto reqDto);

    @PostMapping("/getLanguageByCodes")
    JsonResult<List<LanguageTransVo>> getLanguageByCodes(@RequestBody RemoteGetLanguageByCodeReqDto reqDto);


}
