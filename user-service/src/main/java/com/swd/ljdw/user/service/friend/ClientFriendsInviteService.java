package com.swd.ljdw.user.service.friend;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.user.friend.RemoteClientFriendsInviteVO;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.phone.ClientFriendsInvite;
import com.swd.ljdw.user.entity.pojo.phone.WeCharInvitationInfoVO;
import com.swd.ljdw.user.entity.pojo.phone.dto.FriendsInviteUpdateDto;
import com.swd.ljdw.user.entity.pojo.phone.vo.ClientFriendsInviteVO;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author ch
 * @since 2023-06-16
 */
public interface ClientFriendsInviteService extends IService<ClientFriendsInvite> {

    /**
     * 分页查询好友消息
     * @param pageIndex
     * @param pageSize
     * @param phoneNumber
     * @param user
     * @return
     */
    PageVO<ClientFriendsInviteVO> getFriendMsg(Integer pageIndex, Integer pageSize, String phoneNumber, ToClientUser user);

    /**
     * 邀请好友（1.4.0）
     * @param initiator 邀请人
     * @param phone 被邀请人手机号
     * @return
     */
    JsonResult<String> invite(ToClientUser initiator, String phone);


    /**
     * 短信邀请用户注册后修改好友邀请表
     * @param initiatorId 邀请人id
     * @param sendeeId 被邀请人id
     * @param phone 被邀请人手机号
     * @return 结果
     */
    int backfill(Long initiatorId, Long sendeeId, String phone);

    /**
     * 同意好友邀请后修改好友邀请表
     * @param id 邀请表id
     * @return
     */
    int accept(Long id);

    /**
     * 确认邀请，根据邀请表id和邀请人Id获取vo数据
     * @param id 邀请表id
     * @param inviteId 邀请人id
     * @return
     */
    ClientFriendsInviteVO getById(Long id, Long inviteId);

    /**
     * 解除好友绑定（1.4.0），插入好友邀请表
     * @param user 发起人
     * @param targetUser 接收人
     * @return int
     */
    int release(ToClientUser user, ToClientUser targetUser);

    /**
     * 短信邀请好友（1.4.0）
     * @param initiator 邀请人
     * @param phone 被邀请人手机号
     * @return
     */
    JsonResult<String> inviteByMsg(ToClientUser initiator, String phone);

    /**
     * 微信关联好友（1.4.0）
     * @param initiator 邀请人
     * @return
     */
    WeCharInvitationInfoVO inviteByWeChar(ToClientUser initiator);

    /**
     * 登录后判定发送邀请好友推动信息（1.4.0）
     * @param sendee 被邀请人登录
     * @return
     */
    JsonResult<String> sendInviteMsgByLogin(ToClientUser sendee);

    /**
     * 邀请码校验（1.4.0）
     * @param invitationCode 邀请码
     * @param sendee 被邀请人登录
     * @return
     */
    JsonResult<String> verifyInvitationCode(String invitationCode, ToClientUser sendee);


    /**
     * 检查好友位并更新好友状态
     * @param userId
     */
    void checkFriendNumAndUpdateStatus(Long userId);

    /**
     * 确认邀请（1.4.0）
     * @param id 邀请表id
     * @param initiator 邀请人
     * @param sendee 被邀请人
     * @return
     */
    ClientFriendsInviteVO confirmInvitation(Long id, ToClientUser initiator, ToClientUser sendee);

    /**
     * 根据手机号查询好友邀请表里邀请且未同意的数据
     * @param phone 手机号
     * @return 好友邀请列表
     */
    List<ClientFriendsInvite> getInviteByPhone(String phone);

    /**
     * 根据邀请人id和被邀请人手机号查询
     * @param inviteId 邀请人id
     * @param phone 手机号
     * @return 好友邀请
     */
    List<ClientFriendsInvite> getByIdAndPhone(Long inviteId, String phone);


    /**
     * 根据两个id查询好友邀请表里邀请且未同意的数据
     * @param inviteId 邀请人id
     * @param sendeeId 被邀请人id
     * @return 好友邀请列表
     */
    List<ClientFriendsInvite> getInviteByIds(Long inviteId, Long sendeeId);



    /**
     * 删除消息
     * @param updateDto
     * @return
     */
    Integer deleteFriendMsgByIds(FriendsInviteUpdateDto updateDto);

    /**
     * 更新消息为已读
     * @param updateDto
     * @return
     */
    Integer updateFriendMsgRead(FriendsInviteUpdateDto updateDto);


    /**
     * 更新全部消息为已读
     * @param userId
     * @return
     */
    Integer updateAllFriendMsgRead(Long userId);

    Long selectBysendeeId(Long userId);

    /**
     * 统计时间区间内邀请好友次数
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return Long
     */
    Long countInvitedFriend(Date startTime, Date endTime);

    /**
     * 获取时间区间内邀请好友的id
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return List<Long>
     */
    List<Long> getInvitedFriendUserIds(Date startTime, Date endTime);

    ClientFriendsInvite getByUserId(Long userId);

}
