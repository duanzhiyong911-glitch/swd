package com.swd.ljdw.user.service;

//import com.swd.ljdw.user.entity.pojo.S711LApi.S711LAlarmDto;
//import com.swd.ljdw.user.entity.pojo.S711LApi.S711LMileageDto;
//import com.swd.ljdw.user.entity.pojo.S711LApi.S711LMileageTestVo;
//import com.swd.ljdw.user.entity.pojo.S711LApi.S711LMileageVo;
//import com.swd.ljdw.user.entity.pojo.S722LApi.S722LCarDTO;
//import com.swd.ljdw.user.entity.pojo.S722LApi.S722LCarInfoVO;
import com.swd.ljdw.user.entity.pojo.User;
//import com.swd.ljdw.user.entity.pojo.gxTelecom.GXTelecomCarStatusDTO;
//import com.swd.ljdw.user.entity.pojo.gxTelecom.GXTelecomCarStatusVO;
//import com.swd.ljdw.user.entity.pojo.openApi.zison.ZiSonCarDTO;
//import com.swd.ljdw.user.entity.pojo.openApi.zison.ZiSonCarVO;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * @Description 对外api
 * @Author ZCone
 * @Since 2022/9/19 17:05
 */
public interface ApiService {
    // todo 待定服务
//    /**
//     * S711L对外api-获取车辆里程
//     */
//    List<S711LMileageVo> getCarMileages(S711LMileageDto s711LMileageDto);
//
//    /**
//     * S711L对外api-获取车辆里程（调试专用）
//     */
//    List<S711LMileageTestVo> getCarMileagesTest(S711LMileageDto dto);
//
//    /**
//     * S711L对外api-获取断电/拆机报警记录
//     */
//    Map<String, Object> getCarAlarmRecord(S711LAlarmDto s711LAlarmDto);
//
//    /**
//     * S722L对外API-获取车辆定位信息、vin码、电量
//     */
//    List<S722LCarInfoVO> getCarInfoByS722L(S722LCarDTO dto);
//
//    /**
//     * 广西电信对外api-大批量获取车辆状态
//     * @param carStatusDTO 车辆状态DTO
//     * @return 车辆状态VO
//     */
//    List<GXTelecomCarStatusVO> getCarStatusByGXTelecom(GXTelecomCarStatusDTO carStatusDTO) throws ExecutionException, InterruptedException;
//
//    /**
//     * 长沙智尚对外api-统计总里程+今日里程
//     * @param ziSonCarDTO 接口入参
//     * @param tokenUser   用户
//     * @return ZiSonCarVO
//     */
//    List<ZiSonCarVO> getMileageStaByZiSon(ZiSonCarDTO ziSonCarDTO, User tokenUser) throws ExecutionException, InterruptedException;
}
