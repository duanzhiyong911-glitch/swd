package com.swd.ljdw.user.service.friend.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.config.WeChatInviteUrl;
import com.swd.ljdw.user.constant.YseOrNoConstant;
import com.swd.ljdw.user.entity.pojo.Device;
import com.swd.ljdw.user.entity.pojo.Position;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.phone.ClientExpirePosition;
import com.swd.ljdw.user.entity.pojo.phone.ClientFriendsInvite;
import com.swd.ljdw.user.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.user.entity.pojo.phone.WeCharInvitationInfoVO;
import com.swd.ljdw.user.entity.pojo.phone.dto.FriendsInviteUpdateDto;
import com.swd.ljdw.user.entity.pojo.phone.vo.ClientFriendsInviteVO;
import com.swd.ljdw.user.entity.pojo.phone.vo.FriendsJPushVO;
import com.swd.ljdw.user.mapper.core.ClientFriendsInviteDao;
import com.swd.ljdw.user.mapper.core.ClientUserRelateDao;
import com.swd.ljdw.user.mapper.core.ClientUserRelateDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.friend.ClientFriendsInviteService;
import com.swd.ljdw.user.service.friend.ToClientFriendService;
import com.swd.ljdw.user.util.RandomGeneratorUtil;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author ch
 * @since 2023-06-16
 */
@Slf4j
@Service
public class ClientFriendsInviteServiceImpl extends ServiceImpl<ClientFriendsInviteDao, ClientFriendsInvite> implements ClientFriendsInviteService {

    /** 未注册app的接收人默认id */
    private static final Long SENDEEID_DEFAULT = -1L;

    @Autowired
    private WeChatInviteUrl weChatInviteUrl;

    @Autowired
    private ToClientFriendService toClientFriendService;
    @Autowired
    private ToClientUserService toClientUserService;
    @Autowired
    private ClientFriendsInviteDao clientFriendsInviteDao;

    @Autowired
    private JiGuangService jiGuangService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private UserImageService userImageService;

    @Autowired
    private ClientUserRelateDao clientUserRelateDao;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private ClientExpirePositionService clientExpirePositionService;

    @Override
    public PageVO<ClientFriendsInviteVO> getFriendMsg(Integer pageIndex, Integer pageSize, String phoneNumber, ToClientUser user) {
        Integer offset = (pageIndex - 1) * pageSize;
        List<ClientFriendsInviteVO> res = baseMapper.getFriendMsgByCondition(offset,  pageSize,  phoneNumber, user.getUserId());
        List<ClientFriendsInviteVO> result = res.stream().map(item -> {
            String userImageUrl = userImageService.getUserImageUrl(UserConstant.ACCOUNT_CLIENT_USER, item.getInitiatorId());
            item.setImageURL(userImageUrl);
            return item;
        }).collect(Collectors.toList());
        Integer total = baseMapper.getFriendMsgByConditionCount(phoneNumber, user.getUserId());
        PageVO<ClientFriendsInviteVO> pageVO = new PageVO<>();
        pageVO.setData(result);
        pageVO.setTotal(total);
        return pageVO;
    }

    @Override
    public JsonResult<String> invite(ToClientUser initiator, String phone) {
        Long initiatorId = initiator.getUserId();
        String lang = initiator.getLang();
        //手机号不能是当前用户的手机号
        if(phone.equals(initiator.getUserName())){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        //判断当前用户关联好友是否已经超过5位
        int friendsNum = toClientFriendService.getFriendsNum(initiatorId);
        Long totalRelateCount = toClientFriendService.getTotalRelateCount(initiatorId);
        if (friendsNum >= totalRelateCount){
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        //根据手机号查询用户是否已注册app
        ToClientUser sendee = toClientUserService.getByUserName(phone);
        if (null == sendee){
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        //是否已经是好友
        Long sendeeId = sendee.getUserId();
        ClientUserRelate clientUserRelate = toClientFriendService.getByIds(initiatorId, sendeeId);
        if(null != clientUserRelate){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        //1分钟内不能重复邀请
        //硬编码key todo 改用RedisUtil
        String key = String.format("%s:%s:%s","Friends2Id",initiatorId,sendeeId);
        String cache = redisService.get(key);
        if(StringUtil.isNotBlank(cache)){
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        //极光推送
        FriendsJPushVO friendsJPushVO = FriendsJPushVO.builder()
                .userType(sendee.getUserType())
                .userId(sendeeId)
                .name(initiator.getNickName())
                .phone(initiator.getUserName())
                .build();
        jiGuangService.invite(friendsJPushVO);
        //数据库是否有邀请未同意的记录
        List<ClientFriendsInvite> list = getInviteByIds(initiatorId, sendeeId);
        if (!list.isEmpty()){
            //覆盖之前的好友邀请
            ClientFriendsInvite clientFriendsInvite = list.get(0);
            clientFriendsInvite.setCreateTime(DateTimeUtil.getUTCDate());
            clientFriendsInvite.setUpdateTime(DateTimeUtil.getUTCDate());
            clientFriendsInviteDao.updateById(clientFriendsInvite);
            //添加到redis缓存保存1分钟
            String value = String.format("%s:%s",initiatorId,sendeeId);
            redisService.setAndLockIfAbsent(key, value,1, TimeUnit.MINUTES);
            return JsonResponseUtil.succ("已发送好友邀请");
        }
        //好友邀请表插入数据
        ClientFriendsInvite clientFriendsInvite = ClientFriendsInvite.builder()
                //发起人id
                .initiatorId(initiatorId)
                //接收人id
                .sendeeId(sendeeId)
                //邀请状态（0.待接受 1.同意 2.拒绝3.忽略）
                .inviteStatus(0)
                //是否有效（0.是 1.否）
                .effective(0)
                //消息类型（1.好友申请 2.好友提醒-确认好友关系 3.好友提醒-解除好友关系）
                .msgType(1)
                //被邀请人手机号码
                .sendeePhone(sendee.getUserName())
                //邀请方式（1.app 2.手机号 3.微信）
                .inviteType(1)
                //是否已极光推送（0.否 1.是）
                .pushJiGuang(1)
                //逻辑删除(0.未删除，1.已删除)
                .deleted(0)
                .build();
        clientFriendsInviteDao.insert(clientFriendsInvite);
        //添加到redis缓存保存1分钟
        String value = String.format("%s:%s",initiatorId,sendeeId);
        redisService.setAndLockIfAbsent(key, value,1, TimeUnit.MINUTES);
        return JsonResponseUtil.succ("已发送好友邀请");
    }

    @Override
    public int backfill(Long initiatorId, Long sendeeId, String phone) {
        LambdaUpdateWrapper<ClientFriendsInvite> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ClientFriendsInvite::getInitiatorId, initiatorId)
                .eq(ClientFriendsInvite::getSendeePhone, phone)
                .eq(ClientFriendsInvite::getEffective, 0);

        ClientFriendsInvite clientFriendsInvite = ClientFriendsInvite.builder()
                .sendeeId(sendeeId)
                .pushJiGuang(1)
                .build();

        return clientFriendsInviteDao.update(clientFriendsInvite, updateWrapper);
    }

    @Override
    public int accept(Long id) {
        LambdaUpdateWrapper<ClientFriendsInvite> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ClientFriendsInvite::getId, id);

        ClientFriendsInvite clientFriendsInvite = ClientFriendsInvite.builder()
                .inviteStatus(1)
                .readed(1)
                .pushJiGuang(1)
                .build();
        return clientFriendsInviteDao.update(clientFriendsInvite, updateWrapper);
    }

    @Override
    public ClientFriendsInviteVO getById(Long id, Long inviteId) {
        LambdaQueryWrapper<ClientFriendsInvite> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ClientFriendsInvite::getId, id)
                .eq(ClientFriendsInvite::getEffective, 0)
                .eq(ClientFriendsInvite::getDeleted, 0);
        ClientFriendsInvite clientFriendsInvite = clientFriendsInviteDao.selectOne(queryWrapper);
        ToClientUser initiator = toClientUserService.getByUserId(inviteId);
        ClientFriendsInviteVO clientFriendsInviteVO = new ClientFriendsInviteVO();
        clientFriendsInviteVO.setId(id);
        clientFriendsInviteVO.setInitiatorId(clientFriendsInvite.getInitiatorId());
        clientFriendsInviteVO.setSendeeId(clientFriendsInvite.getSendeeId());
        clientFriendsInviteVO.setInviteStatus(clientFriendsInvite.getInviteStatus());
        clientFriendsInviteVO.setMsgType(clientFriendsInvite.getMsgType());
        clientFriendsInviteVO.setSendeePhone(clientFriendsInvite.getSendeePhone());
        clientFriendsInviteVO.setInviteType(clientFriendsInvite.getInviteType());
        clientFriendsInviteVO.setCreateTime(clientFriendsInvite.getCreateTime());
        clientFriendsInviteVO.setUpdateTime(clientFriendsInvite.getUpdateTime());
        clientFriendsInviteVO.setInviterName(initiator.getNickName());
        clientFriendsInviteVO.setContent(clientFriendsInvite.getContent());
        clientFriendsInviteVO.setImageURL(initiator.getImageUrl());
        clientFriendsInviteVO.setInitiatorPhone(initiator.getUserName());
        clientFriendsInviteVO.setReaded(clientFriendsInvite.getReaded());
        return clientFriendsInviteVO;
    }

    @Override
    public int release(ToClientUser user, ToClientUser targetUser) {
        Long userId = user.getUserId();
        Long targetUserId = targetUser.getUserId();
        //修改好友关联表
        toClientFriendService.release(userId, targetUserId);
        //极光推送
        FriendsJPushVO friendsJPushVO = FriendsJPushVO.builder()
                .userType(targetUser.getUserType())
                .userId(targetUserId)
                .name(user.getNickName())
                .phone(user.getUserName())
                .build();
        jiGuangService.release(friendsJPushVO);
        //隐藏手机号中间4位
        String linkPhone = user.getPhone();
        String maskedPhone = linkPhone.substring(0, 3)+"****"+linkPhone.substring(7,11);
        String content = maskedPhone +"已经解绑你的好友关联关系，地图上将不会显示他的定位信息";
        // 查询我的好友数量上限
        Long totalRelateCount = toClientFriendService.getTotalRelateCount(userId);
        // 查询我当前已关联的好友
        List<ClientUserRelate> friends = toClientFriendService.listFriends(userId);
        // 判断好友有没有超过上限，没超过设置好友状态生效
        // 5个好友位，6个失效好友，手动解绑一个，剩下5为好友要设置生效
        if (totalRelateCount >= friends.size()){
            List<Long> targetUserIdList = friends.stream().map(ClientUserRelate::getTargetUserId).collect(Collectors.toList());
            toClientFriendService.retainFriends(userId, targetUserIdList);
        }
        //好友邀请表插入数据
        ClientFriendsInvite clientFriendsInvite = ClientFriendsInvite.builder()
                //发起人id
                .initiatorId(userId)
                //接收人id
                .sendeeId(targetUserId)
                //邀请状态（0.待接受 1.同意 2.拒绝3.忽略）
                .inviteStatus(1)
                //是否有效（0.是 1.否）
                .effective(0)
                //消息类型（1.好友申请 2.好友提醒-确认好友关系 3.好友提醒-解除好友关系）
                .msgType(3)
                //消息内容
                .content(content)
                //被邀请人手机号码
                .sendeePhone(targetUser.getUserName())
                //邀请码
                .invitationCode(targetUser.getInvitationCode())
                //是否已极光推送（0.否 1.是）
                .pushJiGuang(1)
                .deleted(0)
                .build();
        //查询最近的一条邀请数据
        LambdaQueryWrapper<ClientFriendsInvite> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ClientFriendsInvite::getEffective, 0)
                .orderByDesc(ClientFriendsInvite::getCreateTime)
                .last("LIMIT 1");
        ClientFriendsInvite friendsInvite = clientFriendsInviteDao.selectOne(queryWrapper);
        //获取邀请方式
        Integer inviteType = friendsInvite.getInviteType();
        clientFriendsInvite.setInviteType(inviteType);
        return clientFriendsInviteDao.insert(clientFriendsInvite);
    }

    @Override
    public JsonResult<String> inviteByMsg(ToClientUser initiator, String phone) {
        // 发起人id
        Long initiatorId = initiator.getUserId();
        //base64加密
        String encode = Base64.encode(String.valueOf(initiatorId));
        //是否7天内邀请过
        List<ClientFriendsInvite> list = getByIdAndPhone(initiatorId, phone);
        if (null != list){
            for (ClientFriendsInvite clientFriendsInvite: list) {
                //短信邀请
                if(clientFriendsInvite.getInviteType() == 2){
                    throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
                }
            }
        }
        //todo 限制发送短信条件

        //todo 发送短信,url中要包含邀请人id,需要做base64加密

        //好友邀请表插入数据
        ClientFriendsInvite clientFriendsInvite = ClientFriendsInvite.builder()
                //发起人id
                .initiatorId(initiator.getUserId())
                //接收人id
                .sendeeId(SENDEEID_DEFAULT)
                //邀请状态（0.待接受 1.同意 2.拒绝3.忽略）
                .inviteStatus(0)
                //是否有效（0.是 1.否）
                .effective(0)
                //消息类型（1.好友申请 2.好友提醒-确认好友关系 3.好友提醒-解除好友关系）
                .msgType(1)
                //被邀请人手机号码
                .sendeePhone(phone)
                //邀请码
                .invitationCode(null)
                //邀请方式（1.app 2.手机号 3.微信）
                .inviteType(2)
                //是否已极光推送（0.否 1.是）
                .pushJiGuang(0)
                //逻辑删除(0.未删除，1.已删除)
                .deleted(0)
                .build();
        clientFriendsInviteDao.insert(clientFriendsInvite);
        return JsonResponseUtil.succ("已发送短信邀请");
    }

    @Override
    public WeCharInvitationInfoVO inviteByWeChar(ToClientUser initiator) {
        Long initiatorId = initiator.getUserId();
        //判断当前用户关联好友是否已经超过5位
        int friendsNum = toClientFriendService.getFriendsNum(initiatorId);
        Long totalRelateCount = toClientFriendService.getTotalRelateCount(initiatorId);
        if (friendsNum >= totalRelateCount){
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        //邀请人id加密
        String encodeUserId = Base64.encode(String.valueOf(initiatorId));
        //获取or生成邀请码
        String invitationCode = initiator.getInvitationCode();
        if(null == invitationCode){
            //邀请码如果与数据库中其他用户邀请码重复就重新生成
            do {
                invitationCode = RandomGeneratorUtil.generateRandomString(8);
            } while(toClientUserService.isDuplicateInviteCode(invitationCode));
            //更新client_user表邀请码字段
            initiator.setInvitationCode(invitationCode);
            toClientUserService.updateSelective(initiator);
        }

        //微信邀请码格式前后缀
        String prefix = "cappcode^";
        String suffix = "$";
        invitationCode = prefix+invitationCode+suffix;
        //转义
        invitationCode = UriUtils.encode(invitationCode, StandardCharsets.UTF_8);
        String url = weChatInviteUrl.getInviteUrl()+"?u="+encodeUserId+"&c="+invitationCode;
        //返回微信邀请信息
        WeCharInvitationInfoVO weCharInvitationInfoVO = new WeCharInvitationInfoVO();
        weCharInvitationInfoVO.setTitle(initiator.getNickName()+"邀请你成为好友");
        weCharInvitationInfoVO.setName(initiator.getNickName());
        weCharInvitationInfoVO.setIconUrl(weChatInviteUrl.getIconUrl());
        weCharInvitationInfoVO.setUrl(url);
        weCharInvitationInfoVO.setMsg("下载在这儿APP，实时查看好友位置，了解好友信息");
        return weCharInvitationInfoVO;
    }

    @Override
    public JsonResult<String> sendInviteMsgByLogin(ToClientUser sendee) {
        Long sendeeId = sendee.getUserId();
        String phone = sendee.getUserName();
        //根据手机号查询用户是否被邀请
        List<ClientFriendsInvite> cfiList = getInviteByPhone(phone);
        if (cfiList.isEmpty()){
            //没被邀请
            return JsonResponseUtil.succ();
        }
        //当前用户可能被很多人通过手机号邀请
        for (ClientFriendsInvite clientFriendsInvite: cfiList) {
            Long initiatorId = clientFriendsInvite.getInitiatorId();
            //是否已经关联该好友
            ClientUserRelate clientUserRelate = toClientFriendService.getByIds(initiatorId, sendeeId);
            if(null != clientUserRelate){
                continue;
            }
            //邀请在7天内，不是微信邀请，且还没极光推送
            if(clientFriendsInvite.getPushJiGuang() == 0 && null == clientFriendsInvite.getInvitationCode()){
                //根据id获取用户信息
                ToClientUser initiator = toClientUserService.getByUserId(initiatorId);
                //邀请人关联好友数是否超过5
                int friendsNum = toClientFriendService.getFriendsNum(initiatorId);
                Long totalRelateCount = toClientFriendService.getTotalRelateCount(initiatorId);
                if(friendsNum >= totalRelateCount){
                    throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
                }
                //极光推送
                FriendsJPushVO friendsJPushVO = FriendsJPushVO.builder()
                        .userType(sendee.getUserType())
                        .userId(sendeeId)
                        .name(initiator.getNickName())
                        .phone(initiator.getUserName())
                        .build();
                jiGuangService.invite(friendsJPushVO);
                //更新好友邀请表
                backfill(initiatorId, sendeeId, phone);
                return JsonResponseUtil.succ("已发送好友申请");
            }
        }
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<String> verifyInvitationCode(String invitationCode, ToClientUser sendee) {
        //根据邀请码查询client_user表获取邀请人信息
        ToClientUser initiator = toClientUserService.getByInvitationCode(invitationCode);
        if(null == initiator){
            //邀请码查不到人
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long initiatorId = initiator.getUserId();
        //邀请人和被邀请人不能相同
        Long sendeeId = sendee.getUserId();
        if (initiatorId.equals(sendeeId)){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        int friendsNum = toClientFriendService.getFriendsNum(initiatorId);
        Long totalRelateCount = toClientFriendService.getTotalRelateCount(initiatorId);
        if (friendsNum >= totalRelateCount){
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        //是否已经关联该好友
        ClientUserRelate clientUserRelate = toClientFriendService.getByIds(initiatorId, sendeeId);
        if(null != clientUserRelate){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        //1分钟内不能重复邀请
        //硬编码key todo 改用RedisUtil
        String key = String.format("%s:%s:%s","Friends2Id",initiatorId,sendeeId);
        String cache = redisService.get(key);
        if(StringUtil.isNotBlank(cache)){
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        //极光推送
        FriendsJPushVO friendsJPushVO = FriendsJPushVO.builder()
                .userType(sendee.getUserType())
                .userId(sendeeId)
                .name(initiator.getNickName())
                .phone(initiator.getUserName())
                .build();
        jiGuangService.invite(friendsJPushVO);
        //数据库是否有邀请未同意的记录
        List<ClientFriendsInvite> list = getInviteByIds(initiatorId, sendeeId);
        if (!list.isEmpty()){
            //覆盖之前的好友邀请
            ClientFriendsInvite clientFriendsInvite = list.get(0);
            clientFriendsInvite.setCreateTime(DateTimeUtil.getUTCDate());
            clientFriendsInvite.setUpdateTime(DateTimeUtil.getUTCDate());
            clientFriendsInviteDao.updateById(clientFriendsInvite);
            //添加到redis缓存保存1分钟
            String value = String.format("%s:%s",initiatorId,sendeeId);
            redisService.setAndLockIfAbsent(key, value,1, TimeUnit.MINUTES);
            return JsonResponseUtil.succ("已发送好友邀请");
        }
        //好友邀请表插入数据
        ClientFriendsInvite clientFriendsInvite = ClientFriendsInvite.builder()
                //发起人id
                .initiatorId(initiatorId)
                //接收人id
                .sendeeId(sendeeId)
                //邀请状态（0.待接受 1.同意 2.拒绝3.忽略）
                .inviteStatus(0)
                //是否有效（0.是 1.否）
                .effective(0)
                //消息类型（1.好友申请 2.好友提醒-确认好友关系 3.好友提醒-解除好友关系）
                .msgType(1)
                //被邀请人手机号码
                .sendeePhone(sendee.getUserName())
                //邀请码
                .invitationCode(invitationCode)
                //邀请方式（1.app 2.手机号 3.微信）
                .inviteType(3)
                //是否已极光推送（0.否 1.是）
                .pushJiGuang(1)
                //逻辑删除(0.未删除，1.已删除)
                .deleted(0)
                .build();
        clientFriendsInviteDao.insert(clientFriendsInvite);
        //添加到redis缓存保存1分钟
        String value = String.format("%s:%s",initiatorId,sendeeId);
        redisService.setAndLockIfAbsent(key, value,1, TimeUnit.MINUTES);
        return JsonResponseUtil.succ("邀请码校验成功，已发送好友邀请");
    }

    /**
     * 检查好友位并更新好友状态
     * @param userId
     */
    @Override
    public void checkFriendNumAndUpdateStatus(Long userId){
        // 检查有效好友是否超过好友位
        boolean res = checkExceedFriendNumber(userId, true);
        // 超过更新主动关联好友状态为失效
        if (res){
            updateUserRelateStatusToInvalid(userId);
        }
    }

    /**
     * 判断好友是否超过好友位
     * @param userId 用户id
     * @param isValid 是否查询有效好友数量
     * @return
     */
    public boolean checkExceedFriendNumber(Long userId,boolean isValid) {
        //有效关联好友数量不超过5个
        int friendsNum;
        if (isValid){
             friendsNum = toClientFriendService.getValidFriendsNum(userId);
        } else {
            friendsNum = toClientFriendService.getFriendsNum(userId);
        }
        Long totalRelateCount = toClientFriendService.getTotalRelateCount(userId);
        // 海外版才会返回0
        if(totalRelateCount.equals(0L)){
            return false;
        }
        if (friendsNum > totalRelateCount){
            log.info("好友数：{}，超过可用好友位：{}",friendsNum,totalRelateCount);
            return true;
        }
        return false;
    }

    /**
     * 更新主动关联好友状态为失效
     * @param userId
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserRelateStatusToInvalid(Long userId){
        LambdaUpdateWrapper<ClientUserRelate> updateWrapper = Wrappers.lambdaUpdate(ClientUserRelate.class);
        updateWrapper.set(ClientUserRelate::getStatus,1);
        updateWrapper.eq(ClientUserRelate::getUserId,userId)
                .eq(ClientUserRelate::getInitiator,1)
                .eq(ClientUserRelate::getDeleted,0)
                .apply("targetUserId != userId");;
        clientUserRelateDao.update(null, updateWrapper);

        LambdaUpdateWrapper<ClientUserRelate> updateWrapper2 = Wrappers.lambdaUpdate(ClientUserRelate.class);
        updateWrapper2.set(ClientUserRelate::getStatus,1);
        updateWrapper2.eq(ClientUserRelate::getTargetUserId,userId)
                .eq(ClientUserRelate::getInitiator,0)
                .eq(ClientUserRelate::getDeleted,0)
                .apply("targetUserId != userId");
        clientUserRelateDao.update(null, updateWrapper2);


        // 获取所有失效的设备id
        LambdaQueryWrapper<ClientUserRelate> queryWrapper = Wrappers.lambdaQuery(ClientUserRelate.class);
        queryWrapper.eq(ClientUserRelate::getDeleted,0)
                .eq(ClientUserRelate::getEffectiveness,0)
                .and(wrapper->{
                    wrapper.eq(ClientUserRelate::getUserId,userId)
                            .or()
                            .eq(ClientUserRelate::getTargetUserId,userId);
                }).apply("targetUserId != userId");

        List<ClientUserRelate> clientUserRelates = clientUserRelateDao.selectList(queryWrapper);

        Map<Long, Long> relateIdToDeviceId = clientUserRelates.stream().collect(Collectors.toMap(ClientUserRelate::getId, ClientUserRelate::getDeviceId));

        // 获取所有失效的设备
        List<Device> devices = deviceService.selectByDeviceIds(new ArrayList<>(relateIdToDeviceId.values()));
        Map<Long, String> deviceToImei = devices.stream().collect(Collectors.toMap(Device::getId, Device::getImei));
        relateIdToDeviceId.forEach((key, value) -> {
            String imei = deviceToImei.get(value);
            String terHashId = RedisConstant.getTerHashId(imei);
            String pos = redisService.get(terHashId, RedisConstant.REDIS_TER_LAST_POS);
            Position position = JSON.parseObject(pos, Position.class);
            if(ObjectUtil.isNotEmpty(position)){
                ClientExpirePosition expirePosition = new ClientExpirePosition();
                expirePosition.setId(new Snowflake().nextId());
                expirePosition.setUserRelateId(key);
                expirePosition.setExpireLastLon(position.getLon());
                expirePosition.setExpireLastLat(position.getLat());
                expirePosition.setDeleted(0);
                expirePosition.setCreateTime(DateTimeUtil.getUTCNowTime());
                expirePosition.setUpdateTime(DateTimeUtil.getUTCNowTime());
                clientExpirePositionService.insert(expirePosition);
            } else {
                log.error("设备：{} 无点位，保存最后点位失败",imei);
            }
        });
    }

    /**
     * 修改当前用户关联的好友为可用状态
     * @param userId
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserRelateStatusToAvailable(Long userId){
        // 获取所有失效的设备id
        LambdaQueryWrapper<ClientUserRelate> queryWrapper = Wrappers.lambdaQuery(ClientUserRelate.class);
        queryWrapper.eq(ClientUserRelate::getDeleted,0)
                .eq(ClientUserRelate::getStatus,1)
                .eq(ClientUserRelate::getEffectiveness,0)
                .and(wrapper->{
                    wrapper.eq(ClientUserRelate::getTargetUserId,userId)
                            .or()
                            .eq(ClientUserRelate::getUserId,userId);
                });
        List<ClientUserRelate> clientUserRelates = clientUserRelateDao.selectList(queryWrapper);
        List<Long> userRelateIds = clientUserRelates.stream().map(ClientUserRelate::getId).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(userRelateIds)){
            // 删除所有生效好友关系设备最后一个点位
            clientExpirePositionService.delete(userRelateIds);
        }
        // 修改当前用户关联的好友为可用状态
        LambdaUpdateWrapper<ClientUserRelate> updateWrapper = Wrappers.lambdaUpdate(ClientUserRelate.class);
        updateWrapper.set(ClientUserRelate::getStatus,0);
        updateWrapper.eq(ClientUserRelate::getUserId,userId)
                .eq(ClientUserRelate::getInitiator,1);
        clientUserRelateDao.update(null, updateWrapper);

        LambdaUpdateWrapper<ClientUserRelate> updateWrapper2 = Wrappers.lambdaUpdate(ClientUserRelate.class);
        updateWrapper2.set(ClientUserRelate::getStatus,0);
        updateWrapper2.eq(ClientUserRelate::getTargetUserId,userId)
                .eq(ClientUserRelate::getInitiator,0);
        clientUserRelateDao.update(null, updateWrapper2);
    }

    @Override
    public ClientFriendsInviteVO confirmInvitation(Long id, ToClientUser initiator, ToClientUser sendee) {
        Long inviteUserId = initiator.getUserId();
        Long sendeeId = sendee.getUserId();
        //好友关联不超过默认+叠加
        int friendsNum = toClientFriendService.getFriendsNum(inviteUserId);
        Long totalRelateCount = toClientFriendService.getTotalRelateCount(inviteUserId);
        if (friendsNum >= totalRelateCount){
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        //是否已经关联该好友
        ClientUserRelate clientUserRelate = toClientFriendService.getByIds(inviteUserId, sendeeId);
        if(null != clientUserRelate){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        //极光推送
        FriendsJPushVO friendsJPushVO = FriendsJPushVO.builder()
                .userType(initiator.getUserType())
                .userId(initiator.getUserId())
                .name(sendee.getNickName())
                .phone(sendee.getUserName())
                .build();
        jiGuangService.accept(friendsJPushVO);
        //查询好友邀请表数据
        QueryWrapper<ClientFriendsInvite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id",id);
        ClientFriendsInvite oldData = clientFriendsInviteDao.selectOne(queryWrapper);
        //填充content
        String maskedPhone = sendee.getPhone().substring(0, 3)+"****"+sendee.getPhone().substring(7,11);
        String content = maskedPhone+"已同意成为你的好友，稍后可以在地图上看到Ta";
        //同意，修改原本的好友邀请表并插入新的一条数据
        accept(id);
        ClientFriendsInvite clientFriendsInvite = ClientFriendsInvite.builder()
                //发起人id
                .initiatorId(sendeeId)
                //接收人id
                .sendeeId(inviteUserId)
                //邀请状态（0.待接受 1.同意 2.拒绝3.忽略）
                .inviteStatus(1)
                //是否有效（0.是 1.否）
                .effective(0)
                //消息类型（1.好友申请 2.好友提醒-确认好友关系 3.好友提醒-解除好友关系）
                .msgType(2)
                //消息内容
                .content(content)
                //被邀请人手机号码
                .sendeePhone(initiator.getUserName())
                //邀请码
                .invitationCode(oldData.getInvitationCode())
                //邀请方式（1.app 2.手机号 3.微信）
                .inviteType(oldData.getInviteType())
                //是否已极光推送（0.否 1.是）
                .pushJiGuang(1)
                //逻辑删除(0.未删除，1.已删除)
                .deleted(0)
                .build();
        clientFriendsInviteDao.insert(clientFriendsInvite);
        //用户关联表插入两条数据
        //用手机号后4位作为默认的昵称
        String sendeeLinkPhone = sendee.getPhone();
        String initiatorLinkPhone = initiator.getPhone();
        sendeeLinkPhone = sendeeLinkPhone.substring(sendeeLinkPhone.length() - 4);
        initiatorLinkPhone = initiatorLinkPhone.substring(initiatorLinkPhone.length() - 4);
        //邀请人记录
        toClientFriendService.insert(inviteUserId, sendeeId, sendeeLinkPhone, 1);
        //被邀请人记录
        toClientFriendService.insert(sendeeId, inviteUserId, initiatorLinkPhone, 0);

        ClientFriendsInviteVO clientFriendsInviteVO = new ClientFriendsInviteVO();
        clientFriendsInviteVO.setId(id);
        clientFriendsInviteVO.setInitiatorId(oldData.getInitiatorId());
        clientFriendsInviteVO.setSendeeId(oldData.getSendeeId());
        clientFriendsInviteVO.setInviteStatus(1);
        clientFriendsInviteVO.setMsgType(oldData.getMsgType());
        clientFriendsInviteVO.setSendeePhone(oldData.getSendeePhone());
        clientFriendsInviteVO.setInviteType(oldData.getInviteType());
        clientFriendsInviteVO.setCreateTime(oldData.getCreateTime());
        clientFriendsInviteVO.setUpdateTime(DateTimeUtil.getUTCDate());
        clientFriendsInviteVO.setInviterName(initiator.getNickName());
        clientFriendsInviteVO.setContent(oldData.getContent());
        clientFriendsInviteVO.setImageURL(initiator.getImageUrl());
        clientFriendsInviteVO.setInitiatorPhone(initiator.getUserName());
        clientFriendsInviteVO.setReaded(1);

        return clientFriendsInviteVO;
    }

    @Override
    public List<ClientFriendsInvite> getInviteByPhone(String phone) {
        LambdaQueryWrapper<ClientFriendsInvite> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ClientFriendsInvite::getSendeePhone,phone)
                .eq(ClientFriendsInvite::getInviteStatus,0)
                .eq(ClientFriendsInvite::getEffective,0);
        return clientFriendsInviteDao.selectList(queryWrapper);
    }

    @Override
    public List<ClientFriendsInvite> getByIdAndPhone(Long inviteId, String phone) {
        LambdaQueryWrapper<ClientFriendsInvite> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ClientFriendsInvite::getInitiatorId,inviteId)
                .eq(ClientFriendsInvite::getSendeePhone,phone)
                .eq(ClientFriendsInvite::getEffective,0);

        return clientFriendsInviteDao.selectList(queryWrapper);
    }

    @Override
    public List<ClientFriendsInvite> getInviteByIds(Long inviteId, Long sendeeId) {
        LambdaQueryWrapper<ClientFriendsInvite> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ClientFriendsInvite::getInitiatorId,inviteId)
                .eq(ClientFriendsInvite::getSendeeId, sendeeId)
                .eq(ClientFriendsInvite::getInviteStatus,0)
                .eq(ClientFriendsInvite::getEffective,0)
                .orderByDesc(ClientFriendsInvite::getCreateTime);
        return clientFriendsInviteDao.selectList(queryWrapper);
    }

    @Override
    public Integer deleteFriendMsgByIds(FriendsInviteUpdateDto updateDto) {
        if (!CollectionUtils.isEmpty(updateDto.getIds())){
            return baseMapper.deleteBatchIds(updateDto.getIds());
        }
        return 0;
    }

    @Override
    public Integer updateFriendMsgRead(FriendsInviteUpdateDto updateDto) {
        AtomicInteger res = new AtomicInteger();
        if (!CollectionUtils.isEmpty(updateDto.getIds())){
            updateDto.getIds().forEach(id->{
                LambdaUpdateWrapper<ClientFriendsInvite> updateWrapper = Wrappers.lambdaUpdate(ClientFriendsInvite.class);
                updateWrapper.eq(ClientFriendsInvite::getSendeeId,updateDto.getSendeeId());
                updateWrapper.eq(ClientFriendsInvite::getReaded,0);
                updateWrapper.eq(ClientFriendsInvite::getId,id);

                ClientFriendsInvite clientFriendsInvite = new ClientFriendsInvite();
                clientFriendsInvite.setId(Long.valueOf(id));
                clientFriendsInvite.setReaded(1);
                int i = baseMapper.update(clientFriendsInvite,updateWrapper);
                res.getAndAdd(i);
            });
        }
        return res.get();
    }


    @Override
    public Integer updateAllFriendMsgRead(Long userId) {
        ClientFriendsInvite clientFriendsInvite = new ClientFriendsInvite();
        clientFriendsInvite.setReaded(1);
        LambdaUpdateWrapper<ClientFriendsInvite> updateWrapper = Wrappers.lambdaUpdate(ClientFriendsInvite.class);
        updateWrapper.eq(ClientFriendsInvite::getReaded,0);
        updateWrapper.eq(ClientFriendsInvite::getSendeeId,userId);
        return baseMapper.update(clientFriendsInvite, updateWrapper);
    }

    @Override
    public Long selectBysendeeId(Long userId) {
        LambdaQueryWrapper<ClientFriendsInvite> eq = Wrappers.lambdaQuery(ClientFriendsInvite.class)
                .eq(ClientFriendsInvite::getSendeeId, userId)
                .eq(ClientFriendsInvite::getDeleted, YseOrNoConstant.NO);
        return baseMapper.selectCount(eq);
    }

    @Override
    public Long countInvitedFriend(Date startTime, Date endTime) {
        LambdaQueryWrapper<ClientFriendsInvite> wrapper = Wrappers.lambdaQuery(ClientFriendsInvite.class)
                .eq(ClientFriendsInvite::getInviteStatus, YseOrNoConstant.YES)
                .eq(ClientFriendsInvite::getEffective, 0)
                .eq(ClientFriendsInvite::getMsgType, 1)
                .ge(ClientFriendsInvite::getUpdateTime, startTime)
                .le(ClientFriendsInvite::getUpdateTime, endTime);
        return baseMapper.selectCount(wrapper);
    }

    @Override
    public List<Long> getInvitedFriendUserIds(Date startTime, Date endTime) {
        LambdaQueryWrapper<ClientFriendsInvite> wrapper = Wrappers.lambdaQuery(ClientFriendsInvite.class)
                .eq(ClientFriendsInvite::getInviteStatus, YseOrNoConstant.YES)
                .eq(ClientFriendsInvite::getEffective, 0)
                .eq(ClientFriendsInvite::getMsgType, 1)
                .ge(ClientFriendsInvite::getUpdateTime, startTime)
                .le(ClientFriendsInvite::getUpdateTime, endTime);
        List<ClientFriendsInvite> clientFriendsInvites = baseMapper.selectList(wrapper);
        return Optional.ofNullable(clientFriendsInvites)
                .map(val -> val.stream()
                        .map(ClientFriendsInvite::getSendeeId)
                        .collect(Collectors.toList()))
                .orElse(Collections.emptyList());
    }

    @Override
    public ClientFriendsInvite getByUserId(Long userId) {
        LambdaQueryWrapper<ClientFriendsInvite> query = Wrappers.lambdaQuery(ClientFriendsInvite.class)
                .eq(ClientFriendsInvite::getSendeeId, userId)
                .eq(ClientFriendsInvite::getReaded, YesOrNoConstant.NO)
                .eq(ClientFriendsInvite :: getDeleted, YesOrNoConstant.NO)
                .last("limit 1");
        return getOne(query);
    }

}
