package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.api.pojo.device.RemoteUpdateSassCarVersionDto;
import com.swd.ljdw.function.pack.entity.dto.feign.SaasCarVersion;

import java.util.List;

/**
 * @author zcone
 */
public interface SaasCarVersionService {

    SaasCarVersion getByCarId(Long carId);

    SaasCarVersion getByCarIdAndVersionId(Long carId, Long versionId);

    Boolean exist(Long versionId);

    List<Long> getCarIdsByEntId(Long entId);

    void updateSassCarVersionId(RemoteUpdateSassCarVersionDto dto);
}
