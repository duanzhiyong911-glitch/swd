package com.swd.ljdw.api.feign.device;

import com.sun.org.apache.xpath.internal.operations.Bool;
import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteSaasCarBatchProcessDto;
import com.swd.ljdw.api.pojo.device.RemoteSaasCarVersion;
import com.swd.ljdw.api.pojo.device.RemoteUpdateSassCarVersionDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteSaasCarVersionService.PATH)
public interface RemoteSaasCarVersionService {

    String PATH = "/saas/carVersion";

    /**
     * 根据车辆id查询
     * @param carId 车辆id
     * @return RemoteSaasCarVersion
     */
    @GetMapping(value = "/getByCarId")
    JsonResult<RemoteSaasCarVersion> getByCarId(@RequestParam("carId") Long carId);

    /**
     * 根据车辆id和版本id查询
     * @param carId 车辆id
     * @param versionId 版本id
     * @return RemoteSaasCarVersion
     */
    @GetMapping(value = "/getByCarIdAndVersionId")
    JsonResult<RemoteSaasCarVersion> getByCarIdAndVersionId(@RequestParam("carId") Long carId,
                                                            @RequestParam("versionId") Long versionId);

    @GetMapping(value = "/listCarVersionByCarId")
    JsonResult<List<RemoteSaasCarVersion>> listCarVersionByCarId(@RequestParam("carId") Long carId);

    /**
     * 判断是否有关联版本的设备
     * @param versionId 版本id
     * @return Boolean
     */
    @GetMapping(value = "/exist")
    JsonResult<Boolean> exist(@RequestParam("versionId") Long versionId);

    /**
     * 查询组织下的所有carIds
     * @param entId
     * @return
     */
    @GetMapping(value = "/getCarIdsByEntId")
    JsonResult<List<Long>> getCarIdsByEntId(@RequestParam("entId")Long entId);

    /**
     * 更新car版本
     * @param orderCarIds
     * @return
     */
    @PostMapping(value = "/updateSassCarVersionId")
    JsonResult<Void> updateSassCarVersionId(@RequestBody RemoteUpdateSassCarVersionDto dto);
}
