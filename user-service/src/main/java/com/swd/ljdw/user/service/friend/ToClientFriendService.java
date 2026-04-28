package com.swd.ljdw.user.service.friend;



import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.car.ToClientCarStatusVo;
import com.swd.ljdw.user.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.user.entity.pojo.phone.FriendInfoVO;
import com.swd.ljdw.user.entity.pojo.phone.vo.DeviceAndStatusVO;
import com.swd.ljdw.user.entity.pojo.phone.vo.FriendListVO;
import com.swd.ljdw.user.entity.pojo.phone.vo.UserRelateInfoVo;

import java.util.Date;
import java.util.List;

/**
 * C端APP-好友业务
 * @author admin
 */
public interface ToClientFriendService {

    /**
     * 更新好友昵称
     *
     * @param userId       当前登录用户id
     * @param targetUserId 目标用户id
     * @param nickName 昵称
     * @return 结果
     */
    int updateNickName(Long userId, Long targetUserId, String nickName);

    /**
     * 查询关联好友数量
     * @param userId 当前登录用户id
     * @return 好友数量
     */
    int getFriendsNum(Long userId);

    /**
     * 查询有效关联好友数量
     * @param userId
     * @return
     */
    int getValidFriendsNum(Long userId);

    /**
     * 好友关联表中插入数据
     * @param userId C端用户id
     * @param targetUserId 被绑定的C端用户id
     * @param nickName 昵称
     * @param initiator 是否绑定发起方（1.是 0.不是）
     * @return
     */
    int insert(Long userId, Long targetUserId, String nickName, Integer initiator);

    /**
     * 解绑好友绑定
     * @param userId C端用户id
     * @param targetUserId 被绑定的C端用户id
     * @return 结果
     */
    int release(Long userId, Long targetUserId);

    /**
     * 获取好友关联表中自己的数据（好友关联表中会有自己关联自己的一条数据）
     * @param userId C端用户id（自己的id）
     * @return 好友关联实体
     */
    ClientUserRelate getMySelf(Long userId);

    /**
     * 根据2个id查询好友关联
     * @param userId C端用户id
     * @param targetUserId 被绑定的C端用户id
     * @return
     */
    ClientUserRelate getByIds(Long userId, Long targetUserId);
    /**
     * 通过被绑定的C端
     *
     * @param userId       当前登录用户Id
     * @param targetUserId 被绑定的C端用户Id
     * @param mapType 地图类型
     * @return FriendInfoVO
     */
    FriendInfoVO getFriendInfoByTargetUserId(Long userId, Long targetUserId, Integer mapType);

    /**
     * 获取可关联人数，已关联人数，套餐到期时间
     * @param toClientUser
     * @return
     */
    UserRelateInfoVo getRelatedInfo(ToClientUser toClientUser);

    /**
     * 一共可以关联人数
     * @param userId
     * @return
     */
    Long getTotalRelateCount(Long userId);

    Date getRelatedServiceExpireTime(Long userId);

    /**
     * 已关联的人数
     * @param userId
     * @return
     */
    Long getInitiativeRelateFriends(Long userId);

    /**
     * 查询主动关联的失效的好友列表
     * @param userId 当前登录用户id
     * @param search 搜索好友昵称和手机号，支持模糊查询
     */
    List<FriendListVO> listFailureFriends(Long userId, String search);

    /**
     * 选择保留的好友设置状态生效
     * @param myId
     * @param userIdList
     * @return
     */
    Integer retainFriends(Long myId, List<Long> userIdList);

    /**
     * 删除失效好友记录的最后一个点位
     * @param myId
     * @param userIdList
     * @return
     */
    void deleteExpirePosition(Long myId, List<Long> userIdList);


    /**
     * 查询失效好友数量
     * @param myId
     * @return
     */
    Long countFailureFriends(Long myId);

    /**
     * 查询有效好友数量
     * @param myId
     * @return
     */
    Long countValidFriends(Long myId);

    /**
     * 查询myId主动关联的好友列表
     * @param myId
     * @return
     */
    List<ClientUserRelate> listFriends(Long myId);
}
