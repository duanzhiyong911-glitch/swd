package com.swd.ljdw.device.feign;

import com.swd.ljdw.api.pojo.user.cocr.RemoteCustomizeUserCarBoundVo;

import java.util.List;


/**
 * @author 20438
 */
public interface CustomizeUserCarBoundService {

    /***
     * 根据userId查询邮箱注册用户绑定设备
     * @param userId 用户id
     * @return List<RemoteCustomizeUserCarBoundVo>
     */
    List<RemoteCustomizeUserCarBoundVo> selectListByUserId(Long userId);
}
