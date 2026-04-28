package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.pojo.user.ClientRelevanceVO;
import com.swd.ljdw.user.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.user.entity.pojo.phone.FriendInfoVO;
import com.swd.ljdw.user.entity.pojo.phone.vo.FriendListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName ClientUserRelateDao
 * @Description 好友关系Dao层
 * @Author Jaffer
 * @Date 2023/06/15 18:40
 **/
@Mapper
public interface ClientUserRelateDao extends BaseMapper<ClientUserRelate> {

    /**
     * 通过用户Id查询好友关联表
     * @param userId 用户id
     * @return 好友关系表
     */
     List<ClientUserRelate> getByUserId(@Param("userId") Long userId);

    /**
     * 通过用户Id查询好友关联信息
     * @param userId 用户id
     * @return 好友关系表
     */
    List<ClientRelevanceVO> getFriendByUserId(@Param("userId") Long userId);

    /**
     * 更新好友昵称
     *
     * @param userId       当前登录用户Id
     * @param targetUserId 目标用户Id
     * @param nickName 昵称
     * @return 结果
     */
    int updateNickName(@Param("userId") Long userId, @Param("targetUserId") Long targetUserId, @Param("nickName") String nickName);

    /**
     * 通过用户Id和设备id查询好友关联表
     * @param userId 用户id
     * @param deviceId 设备id
     * @return ClientUserRelate
     */
    ClientUserRelate selectByUserIdAndDeviceId(@Param("userId") Long userId, @Param("deviceId") Long deviceId);


    /**
     * 通过用户id和被绑定用户id查询用户信息
     * @param userId 用户id
     * @param targetUserId 被绑定用户id
     * @return ClientUserRelateUnionUserDto
     */
    FriendInfoVO selectUnionUserInfo(@Param("userId") Long userId, @Param("targetUserId") Long targetUserId);

    /**
     * 通过用户id和目标用户id查询好友关系表
     * @param userId 用户id
     * @param targetUserId 目标用户id
     * @return ClientUserRelate
     */
    ClientUserRelate selectByUserIdAndTargetUserId(@Param("userId") Long userId,@Param("targetUserId") Long targetUserId);
    /**
     * 查询所有userId = targetUserId(用户的手机)并且是有效的的关系列表
     * @return List<ClientUserRelate>
     */
    List<ClientUserRelate> getEffectiveRelate();

    /**
     * 查询关联好友关系列表 （主动关联的数据）
     * @param userIds 用户id列表
     * @return 好友关系列表id
     */
    List<ClientUserRelate> selectFriendRelate(@Param("userIds") List<Long> userIds);

    /**
     * 通过设备id获取对应的用户
     * @param deviceId
     * @return
     */
    ClientUserRelate selectUserIdByDeviceId(Long deviceId);

    /**
     * 通过用户id获取所有关联的用户id
     * @param userId
     * @return
     */
    List<Long> selectAllRelateIdByUserId(Long userId);

    /**
     * 更新好友关联状态
     * @param list
     * @param status
     */
    int updateEffectiveness(@Param("list") List<Long> list, @Param("status") Integer status);

    void deleteAllRelateAboutMe(Long userId);

    /**
     * 查询主动关联的失效的好友列表，昵称优先匹配client_user_relate的nickName，后匹配client_user的name
     * @param userId 当前登录用户id
     * @param search 搜索好友昵称和手机号，支持模糊查询
     * @return
     */
    List<FriendListVO> listFailureFriends(Long userId, String search);

    /**
     * 查询myId主动邀请userIdList的数据
     * @param myId
     * @param userIdList
     * @return
     */
    List<ClientUserRelate> listByMyIdAndIdList(Long myId, List<Long> userIdList);
}
