package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.function.pack.entity.pojo.phone.ClientUserRelate;

import java.util.List;

/**
 * @author zcone
 */
public interface ClientUserRelateService {

    ClientUserRelate selectByCarId(Long carId);

    ClientUserRelate selectUserIdByDeviceId(Long deviceId);

    List<Long> selectAllRelateIdByUserId(Long userId);

    int updateEffectiveness(List<Long> list, Integer status);

    ClientUserRelate selectByUserIdAndTargetUserId(Long userId, Long targetUserId);

    List<ClientUserRelate> selectFriendRelate(List<Long> lapseUserIdList);

    List<ClientUserRelate> getEffectiveRelate();

}
