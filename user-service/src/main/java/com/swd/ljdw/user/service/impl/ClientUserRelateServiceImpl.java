package com.swd.ljdw.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteRelateIdListDto;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteUserIdListDto;
import com.swd.ljdw.user.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.user.mapper.core.ClientUserRelateDao;
import com.swd.ljdw.user.service.ClientUserRelateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zcone
 */
@Service
public class ClientUserRelateServiceImpl extends ServiceImpl<ClientUserRelateDao, ClientUserRelate> implements ClientUserRelateService {

    @Autowired
    private ClientUserRelateDao clientUserRelateDao;

    @Override
    public ClientUserRelate selectByCarId(Long carId) {
        LambdaQueryWrapper<ClientUserRelate> queryWrapper = Wrappers.lambdaQuery(ClientUserRelate.class);
        queryWrapper.eq(ClientUserRelate::getDeviceId, carId)
                .eq(ClientUserRelate::getDeleted, 0)
                .apply("userId = targetUserId");
        return getOne(queryWrapper);
    }

    @Override
    public ClientUserRelate selectUserIdByDeviceId(Long deviceId) {
        return clientUserRelateDao.selectUserIdByDeviceId(deviceId);
    }

    @Override
    public List<Long> selectAllRelateIdByUserId(Long userId) {
        return clientUserRelateDao.selectAllRelateIdByUserId(userId);
    }

    @Override
    public int updateEffectiveness(RemoteRelateIdListDto remoteRelateIdListDto) {
        return clientUserRelateDao.updateEffectiveness(remoteRelateIdListDto.getRelateIds(), remoteRelateIdListDto.getStatus());
    }

    @Override
    public ClientUserRelate selectByUserIdAndTargetUserId(Long userId, Long targetUserId) {
        return clientUserRelateDao.selectByUserIdAndTargetUserId(userId, targetUserId);
    }

    @Override
    public List<ClientUserRelate> selectFriendRelate(RemoteUserIdListDto remoteUserIdListDto) {
        return clientUserRelateDao.selectFriendRelate(remoteUserIdListDto.getUserIds());
    }

    @Override
    public List<ClientUserRelate> getEffectiveRelate() {
        return clientUserRelateDao.getEffectiveRelate();
    }

    @Override
    public List<ClientUserRelate> getByUerId(Long userId) {
        return clientUserRelateDao.getByUserId(userId);
    }

    @Override
    public ClientUserRelate selectByUserIdAndDeviceId(Long userId, Long deviceId) {
        return clientUserRelateDao.selectByUserIdAndDeviceId(userId, deviceId);
    }

}
