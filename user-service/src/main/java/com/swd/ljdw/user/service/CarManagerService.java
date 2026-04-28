package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.device.MutiError;
import com.swd.ljdw.api.pojo.device.RemoteCarAddReqDto;
import com.swd.ljdw.user.entity.pojo.User;

import java.util.List;

/**
 * @author zcone
 */
public interface CarManagerService {

    /**
     * 批量添加设备
     * @param remoteCarAddReqDto 添加设备入参
     * @return List<MutiError>
     */
//    List<MutiError> addBatch(RemoteCarAddReqDto remoteCarAddReqDto);

    void transferBatchFeign(User user, Long targetUserId, List<Long> carIds);

}
