package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteRelateIdListDto;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteUserIdListDto;
import com.swd.ljdw.user.entity.pojo.phone.ClientUserRelate;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
public interface ClientUserRelateService extends IService<ClientUserRelate> {

    ClientUserRelate selectByCarId(Long carId);

    ClientUserRelate selectUserIdByDeviceId(Long deviceId);

    List<Long> selectAllRelateIdByUserId(Long userId);

    int updateEffectiveness(RemoteRelateIdListDto remoteRelateIdListDto);

    ClientUserRelate selectByUserIdAndTargetUserId(Long userId, Long targetUserId);

    List<ClientUserRelate> selectFriendRelate(RemoteUserIdListDto remoteUserIdListDto);

    List<ClientUserRelate> getEffectiveRelate();

    List<ClientUserRelate> getByUerId(Long userId);

    ClientUserRelate selectByUserIdAndDeviceId(Long userId, Long deviceId);

}
