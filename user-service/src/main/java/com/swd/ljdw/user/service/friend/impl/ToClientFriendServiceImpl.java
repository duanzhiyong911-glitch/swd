package com.swd.ljdw.user.service.friend.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import com.swd.ljdw.api.feign.device.RemoteCarStatusService;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.user.constant.FunctionIdConstant;
import com.swd.ljdw.user.constant.YseOrNoConstant;
import com.swd.ljdw.user.entity.pojo.*;
import com.swd.ljdw.user.entity.pojo.phone.ClientExpirePosition;
import com.swd.ljdw.user.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.user.entity.pojo.phone.FriendInfoVO;

import com.swd.ljdw.user.entity.pojo.phone.vo.FriendListVO;
import com.swd.ljdw.user.entity.pojo.phone.vo.UserRelateInfoVo;
import com.swd.ljdw.user.mapper.core.ClientUserRelateDao;
import com.swd.ljdw.user.mapper.core.ToClientUserDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.friend.ToClientFriendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author admin
 */
@Service
@Slf4j
public class ToClientFriendServiceImpl implements ToClientFriendService {

    @Autowired
    private ClientUserRelateDao clientUserRelateDao;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private RemoteCarStatusService remoteCarStatusService;
    @Autowired
    private ToClientUserDao toClientUserDao;
    @Autowired
    private ClientCarFunctionService clientCarFunctionService;
//    @Autowired
//    private ClientExpirePositionDao clientExpirePositionDao;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private ClientExpirePositionService clientExpirePositionService;
//    @Autowired
//    private ToClientCarService toClientCarService;
    @Autowired
    private UserImageService userImageService;
    @Autowired
    private ClientFunctionServerTimeService functionServerTimeDao;
    @Autowired
    private ClientFunctionAddService clientFunctionAddService;
    @Autowired
    private RedisService redisService;

    private Long initRelateCount = 5L;

    @Override
    public int updateNickName(Long userId, Long targetUserId, String nickName) {
        return clientUserRelateDao.updateNickName(userId, targetUserId, nickName);
    }

    @Override
    public int getFriendsNum(Long userId) {
        QueryWrapper<ClientUserRelate> queryWrapper = new QueryWrapper<>();
        //排除自己关联自己的数据
        queryWrapper.eq("userId",userId)
                .ne("targetUserId",userId)
                .eq("initiator", YseOrNoConstant.YES)
                .eq("deleted",0);
        List<ClientUserRelate> list = clientUserRelateDao.selectList(queryWrapper);
        return list.size();
    }

    @Override
    public int getValidFriendsNum(Long userId) {
        QueryWrapper<ClientUserRelate> queryWrapper = new QueryWrapper<>();
        //排除自己关联自己的数据
        queryWrapper.eq("userId",userId)
                .ne("targetUserId",userId)
                .eq("initiator",YseOrNoConstant.YES)
                .eq("status",0)
                .eq("deleted",0);
        List<ClientUserRelate> list = clientUserRelateDao.selectList(queryWrapper);
        return list.size();
    }

    @Override
    public FriendInfoVO getFriendInfoByTargetUserId(Long userId, Long targetUserId, Integer mapType) {
        FriendInfoVO friendInfoVO = clientUserRelateDao.selectUnionUserInfo(userId, targetUserId);
        String userImageUrl = userImageService.getUserImageUrl(UserConstant.ACCOUNT_CLIENT_USER, targetUserId);
        friendInfoVO.setImageURL(userImageUrl);
        ClientExpirePosition expirePosition = clientExpirePositionService.getPosition(userId, targetUserId);
        //补充好友位置信息
        if(Objects.nonNull(expirePosition)){
            friendInfoVO.setLon(expirePosition.getExpireLastLon());
            friendInfoVO.setLat(expirePosition.getExpireLastLat());
            Coordinate coordinate = calibrateService.calCoordinate(friendInfoVO.getLat(), friendInfoVO.getLon(), mapType);
            friendInfoVO.setLonc(coordinate.getLonc());
            friendInfoVO.setLatc(coordinate.getLatc());
        }
        return friendInfoVO;
    }


    @Override
    public int insert(Long userId, Long targetUserId, String nickName, Integer initiator) {
        ClientUserRelate clientUserRelate = new ClientUserRelate();
        //C端用户id
        clientUserRelate.setUserId(userId);
        //被绑定的C端用户id
        clientUserRelate.setTargetUserId(targetUserId);
        //被绑定的C端用户对应的设备id
        clientUserRelate.setDeviceId(getMySelf(targetUserId).getDeviceId());
        //昵称
        clientUserRelate.setNickName(nickName);
        //是否绑定发起方（1.是 0.不是）
        clientUserRelate.setInitiator(initiator);
        //是否删除（1.是 0.否）
        clientUserRelate.setDeleted(0);
        return clientUserRelateDao.insert(clientUserRelate);
    }

    @Override
    public int release(Long userId, Long targetUserId) {
        UpdateWrapper<ClientUserRelate> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("deleted", 0)
                .and(wrapper -> wrapper.eq("userId", userId).eq("targetUserId", targetUserId)
                        .or().eq("userId", targetUserId).eq("targetUserId", userId));
        ClientUserRelate clientUserRelate = new ClientUserRelate();
        clientUserRelate.setDeleted(1);
        return clientUserRelateDao.update(clientUserRelate, updateWrapper);
    }

    @Override
    public ClientUserRelate getMySelf(Long userId) {
        QueryWrapper<ClientUserRelate> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId)
                .eq("targetUserId", userId)
                .eq("deleted", 0)
                .orderByDesc("updateTime")
                .last("LIMIT 1");
        return clientUserRelateDao.selectOne(queryWrapper);
    }

    @Override
    public ClientUserRelate getByIds(Long userId, Long targetUserId) {
        QueryWrapper<ClientUserRelate> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", userId)
                .eq("targetUserId", targetUserId)
                .eq("deleted", 0)
                .orderByDesc("updateTime")
                .last("LIMIT 1");
        return clientUserRelateDao.selectOne(queryWrapper);
    }

    @Override
    public UserRelateInfoVo getRelatedInfo(ToClientUser toClientUser) {
        //获取服务过期时间
        Date expireTime = getRelatedServiceExpireTime(toClientUser.getUserId());
        if (Objects.isNull(expireTime)){
            return null;
        }
        //获取已关联的好友数量
        Long relatedCount = getInitiativeRelateFriends(toClientUser.getUserId());
        //获取可关联好友总数
        Long totalRelateCount = getTotalRelateCount(toClientUser.getUserId());
        UserRelateInfoVo userRelateInfoVo = UserRelateInfoVo.builder()
                .expireTime(expireTime)
                .relatedCount(relatedCount)
                .totalRelatedCount(totalRelateCount)
                .build();
        return userRelateInfoVo;
    }

    @Override
    public Long getTotalRelateCount(Long userId) {
        ClientUserRelate userRelate = clientUserRelateDao.selectByUserIdAndTargetUserId(userId, userId);
        if (Objects.isNull(userRelate)){
            return 0L;
        }
        Long deviceId = userRelate.getDeviceId();
        Long funcId = FunctionIdConstant.phone_service_addFriends_count;
        // todo car_function获取 -> 待改造
        ToClientCarFunction carFunction = clientCarFunctionService.getCarFunctionByCarIdAndFuncId(deviceId, funcId);
        if (Objects.isNull(carFunction)){
            return initRelateCount;
        }else {
            List<ClientFunctionAdd> list = clientFunctionAddService.selectFuncList(carFunction.getCarId(), carFunction.getFuncId());
            if (CollUtil.isEmpty(list)){
                return initRelateCount;
            }
            return list.stream().mapToLong(ClientFunctionAdd::getParam).sum() + initRelateCount;
        }
    }

    @Override
    public Date getRelatedServiceExpireTime(Long userId) {
        ClientUserRelate userRelate = clientUserRelateDao.selectByUserIdAndTargetUserId(userId, userId);
        Integer effectiveness = userRelate.getEffectiveness();
        if (YseOrNoConstant.YES.equals(effectiveness)){
            return null;
        }
        List<ClientFunctionServerTime> times = functionServerTimeDao.selectByDeviceId(userRelate.getDeviceId(), FunctionIdConstant.phone_service_relate);
        if (CollUtil.isNotEmpty(times)){
            return times.get(0).getExpireTime();
        }
        return null;
    }

    @Override
    public Long getInitiativeRelateFriends(Long userId) {
        LambdaQueryWrapper<ClientUserRelate> eq = Wrappers.lambdaQuery(ClientUserRelate.class)
                .eq(ClientUserRelate::getDeleted, YseOrNoConstant.NO)
                .eq(ClientUserRelate::getInitiator, 1)
                .ne(ClientUserRelate::getTargetUserId, userId)
                .eq(ClientUserRelate::getUserId, userId);
        return clientUserRelateDao.selectCount(eq);
    }

    @Override
    public List<FriendListVO> listFailureFriends(Long userId, String search) {
        List<FriendListVO> list = clientUserRelateDao.listFailureFriends(userId, search);
        if (CollUtil.isEmpty(list)){
            return Collections.emptyList();
        }
        // 远程调用查头像
        for (FriendListVO vo : list) {
            String userImageUrl = userImageService.getUserImageUrl(UserConstant.ACCOUNT_CLIENT_USER, vo.getUserId());
            vo.setImageUrl(userImageUrl);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer retainFriends(Long myId, List<Long> userIdList) {
        if (CollUtil.isEmpty(userIdList)){
            return 0;
        }
        // 要保留的好友，状态恢复有效，两条记录都恢复
        LambdaUpdateWrapper<ClientUserRelate> updateWrapper = Wrappers.lambdaUpdate(ClientUserRelate.class)
            .eq(ClientUserRelate::getDeleted, YseOrNoConstant.NO)
            .and(w -> w
                .or(w1 -> w1
                    .eq(ClientUserRelate::getUserId, myId)
                    .in(ClientUserRelate::getTargetUserId, userIdList)
                    .eq(ClientUserRelate::getInitiator, 1)
                )
                .or(w2 -> w2
                    .in(ClientUserRelate::getUserId, userIdList)
                    .eq(ClientUserRelate::getTargetUserId, myId)
                    .eq(ClientUserRelate::getInitiator, 0)
                )
            )
            .set(ClientUserRelate::getStatus, 0);
        int update = clientUserRelateDao.update(null, updateWrapper);
        // 删除这些用户失效时记录的最后一个点位
        deleteExpirePosition(myId, userIdList);
        return update;
    }

    @Override
    @Transactional(rollbackFor =  Exception.class)
    public void deleteExpirePosition(Long myId, List<Long> userIdList) {
        // 查询myId主动关联userIdList的数据
        List<ClientUserRelate> relateList = clientUserRelateDao.listByMyIdAndIdList(myId, userIdList);
        // 获取关系表主键id
        List<Long> idList = relateList.stream().map(ClientUserRelate::getId).collect(Collectors.toList());
        clientExpirePositionService.delete(idList);
    }

    @Override
    public Long countFailureFriends(Long myId) {
        LambdaQueryWrapper<ClientUserRelate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ClientUserRelate::getUserId, myId)
                .ne(ClientUserRelate::getTargetUserId, myId)
                .eq(ClientUserRelate::getStatus, 1)
                .eq(ClientUserRelate::getDeleted, YseOrNoConstant.NO);
        return clientUserRelateDao.selectCount(queryWrapper);
    }

    @Override
    public Long countValidFriends(Long myId) {
        LambdaQueryWrapper<ClientUserRelate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ClientUserRelate::getUserId, myId)
                .ne(ClientUserRelate::getTargetUserId, myId)
                .eq(ClientUserRelate::getStatus, 0)
                .eq(ClientUserRelate::getDeleted, YseOrNoConstant.NO);
        return clientUserRelateDao.selectCount(queryWrapper);
    }

    @Override
    public List<ClientUserRelate> listFriends(Long myId) {
        LambdaQueryWrapper<ClientUserRelate> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ClientUserRelate::getUserId, myId)
                .ne(ClientUserRelate::getTargetUserId, myId)
                .eq(ClientUserRelate::getInitiator, 1)
                .eq(ClientUserRelate::getDeleted, 0);
        return clientUserRelateDao.selectList(queryWrapper);
    }
}
