package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author zcone
 */
public interface VoiceService {

    void updateDeleted(Long carId, Integer deleted);

}
