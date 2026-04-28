package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.pojo.vo.DeviceAndStatusVO;
import com.swd.ljdw.device.entity.pojo.vo.ToClientCarStatusVo;

import java.util.List;

/**
 * @author zcone
 */
public interface ToClientFriendService {

    List<DeviceAndStatusVO> getToClientFriendAndStatusList(Long userId, Integer userType, Integer mapType);

    List<ToClientCarStatusVo> getToClientFriendStatusList(Long userId, Integer mapType);

    DeviceAndStatusVO getToClientFriendAndStatus(Long userId, Long deviceId, Integer mapType);

}
