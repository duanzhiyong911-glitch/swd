package com.swd.ljdw.device.service;


import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public interface CarFuntionService {

    /**
     * 返回这个组织下面有和这个功能ID的设备
     * @param functionId
     * @param entId
     * @param subFlag
     * @param groupId
     * @return
     */
    List<CarDto> listCarByVersionByMachineTypes(Long functionId, Long entId, Integer subFlag, Long groupId, Boolean active, List<Integer> machineTypes, String searchContent,Integer pageIndex,Integer pageSize );

    /**
     * 返回这个组织下面有和这个功能ID的设备
     * @param functionId
     * @param entId
     * @param subFlag
     * @param groupId
     * @return
     */
    JsonResult<List<CarDto>> listCarByVersionByMachineTypesPage(Long functionId, Long entId, Integer subFlag, Long groupId, Boolean active, List<Integer> machineTypes, String searchContent, Integer pageIndex, Integer pageSize );

    /**
     * 查询不符合这个功能的carId集合
     * @param remoteValidCarVersionReqDto
     * @return 返回不符合这个功能的carId集合
     */
    List<RemoteValidCarVersionRespDto> validCarVersion(RemoteValidCarVersionReqDto remoteValidCarVersionReqDto);

    /**
     * 返回有这个功能ID的车辆ID
     * @param remoteValidCarVersionReqDto
     * @return
     */
    List<Long> filterCarVersion(RemoteValidCarVersionReqDto remoteValidCarVersionReqDto);
    
    /**
     * 校验用户旗下是否包含该功能的设备
     * @param functionId
     * @param entId
     * @param subFlag
     * @param groupId
     * @return
     */
    Boolean checkEntVersionCar(Long functionId, Long entId, Integer subFlag, Long groupId);
}
