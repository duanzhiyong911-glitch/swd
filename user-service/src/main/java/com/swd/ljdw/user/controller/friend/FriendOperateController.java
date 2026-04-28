package com.swd.ljdw.user.controller.friend;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.api.feign.user.RemoteClientFriendService;
import com.swd.ljdw.api.pojo.user.friend.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.config.WeChatInviteUrl;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.phone.FriendInfoVO;
import com.swd.ljdw.user.entity.pojo.phone.WeCharInvitationInfoVO;
import com.swd.ljdw.user.entity.pojo.phone.dto.FriendsInviteUpdateDto;
import com.swd.ljdw.user.entity.pojo.phone.vo.ClientFriendsInviteVO;
import com.swd.ljdw.user.entity.pojo.phone.vo.FriendListVO;
import com.swd.ljdw.user.entity.pojo.phone.vo.UserRelateInfoVo;
import com.swd.ljdw.user.service.ToClientUserService;
import com.swd.ljdw.user.service.friend.ClientFriendsInviteService;
import com.swd.ljdw.user.service.friend.ToClientFriendService;
import com.swd.ljdw.user.util.BeanUtil;
import com.swd.ljdw.user.util.PhoneNumberUtil;
import com.swd.ljdw.user.util.StringUtil;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 好友操作
 *
 * @author icxx
 * @version 1.4.0
 * @since 2023-06-15 17:09:18
 */
@Api(tags = "C端APP-好友操作")
@RestController
@RequestMapping(RemoteClientFriendService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
@Validated
public class FriendOperateController extends AbstractController implements RemoteClientFriendService {


    @Autowired
    private ToClientUserService toClientUserService;

    @Autowired
    private ToClientFriendService toClientFriendService;

    @Autowired
    private ClientFriendsInviteService clientFriendsInviteServiceImpl;

    @Autowired
    private WeChatInviteUrl weChatInviteUrl;

    @ApiOperation("好友详情（1.4.0）")
    @GetMapping("/friendInfo")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(required = true, name = "targetUserId", value = "目标用户id", dataType = "Long"),
            @ApiImplicitParam(required = true, name = "mapType", value = "地图类型", dataType = "Integer"),
    })
    public JsonResult<RemoteFriendInfoVO> friendInfo(Long targetUserId,Integer mapType) {
        ToClientUser toClientUser = getToClientUser();
        FriendInfoVO friendInfoVO = toClientFriendService.getFriendInfoByTargetUserId(toClientUser.getUserId(), targetUserId, mapType);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(friendInfoVO, RemoteFriendInfoVO.class));
    }

    @ApiOperation("查看指定用户信息，用户id已经编码（1.4.0）")
    @GetMapping("/friendInfoByEncodeUserId")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(required = true, name = "encodeUserId", value = "编码后的userId", dataType = "Long"),
            @ApiImplicitParam(required = true, name = "mapType", value = "地图类型", dataType = "Integer"),
    })
    public JsonResult<RemoteFriendInfoVO> friendInfoByEncodeUserId(String encodeUserId,Integer mapType) {
        String decode = UriUtils.decode(encodeUserId, StandardCharsets.UTF_8);
        String decodeStr = Base64.decodeStr(decode);
        long targetUserId = Long.parseLong(decodeStr);
        //查询自己关联自己的数据
        FriendInfoVO friendInfoVO = toClientFriendService.getFriendInfoByTargetUserId(targetUserId, targetUserId, mapType);
        //名称重新设置，不能是“自己”
        ToClientUser toClientUser = toClientUserService.getByUserId(targetUserId);
        friendInfoVO.setNickName(toClientUser.getNickName());
        // 如果头像为null就设置默认的
        if (null == friendInfoVO.getImageURL() || "" == friendInfoVO.getImageURL()){
            friendInfoVO.setImageURL(weChatInviteUrl.getDefaultAvatarUrl());
        }
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(friendInfoVO, RemoteFriendInfoVO.class));
    }

    @ApiOperation("邀请好友（1.4.0）")
    @GetMapping("/invite")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(required = true, name = "phone", value = "手机号码", dataType = "String"),
    })
    public JsonResult<String> invite(String phone) {
        ToClientUser toClientUser = getToClientUser();
        String lang = toClientUser.getLang();
        //手机号不能为空
        if(null == phone){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        //校验手机号是否合法
        if(!PhoneNumberUtil.checkPhoneNumber(phone)){
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        ToClientUser initiator = getToClientUser();
        return clientFriendsInviteServiceImpl.invite(initiator, phone);
    }

    @ApiOperation("解除好友绑定（1.4.0）")
    @GetMapping("/release")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(required = true, name = "targetUserId", value = "解绑目标用户", dataType = "Long"),
    })
    public JsonResult<String> release(Long targetUserId) {
        ToClientUser user = getToClientUser();
        Long userId = user.getUserId();
        String lang = user.getLang();
        ToClientUser  targetUser = toClientUserService.getByUserId(targetUserId);
        //targetUserId不能是自己
        if (userId.equals(targetUserId)){
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        clientFriendsInviteServiceImpl.release(user, targetUser);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新好友昵称（1.4.0）")
    @GetMapping("/updateNickName")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(required = true, name = "targetUserId", value = "解绑目标用户", dataType = "Long"),
            @ApiImplicitParam(required = true, name = "newName", value = "新的名称,长度1~15个字符", dataType = "String"),
    })
    public JsonResult<String> updateNickName(Long targetUserId, String newName) {
        ToClientUser toClientUser = getToClientUser();
        if(StringUtil.isEmpty(newName) || newName.length() < 1 || newName.length() > 15){
            return  JsonResponseUtil.fail(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        //更新
        int res = toClientFriendService.updateNickName(toClientUser.getUserId(), targetUserId, newName);
        if(res == 0){
            return JsonResponseUtil.fail(DetailedErrorType.NO_DATA_PERMISSION);
        }
        return JsonResponseUtil.succ();
    }

    @ApiOperation("短信邀请好友（1.4.0）")
    @GetMapping("/inviteByMsg")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(required = true, name = "phone", value = "手机号码", dataType = "String"),
    })
    public JsonResult<String> inviteByMsg(String phone) {
        ToClientUser toClientUser = getToClientUser();
        String lang = toClientUser.getLang();
        //手机号不能为空
        if(null == phone){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        //校验手机号是否合法
        if(!PhoneNumberUtil.checkPhoneNumber(phone)){
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        ToClientUser initiator = getToClientUser();
        return clientFriendsInviteServiceImpl.inviteByMsg(initiator, phone);
    }

    @ApiOperation("微信关联好友（1.4.0）")
    @GetMapping("/inviteByWeChar")
    public JsonResult<RemoteWeCharInvitationInfoVO> inviteByWeChar() {
        ToClientUser initiator = getToClientUser();
        Long initiatorId = initiator.getUserId();
        //getToClientUser获取不到用户邀请码，用id重新查一次并覆盖
        initiator = toClientUserService.getByUserId(initiatorId);
        WeCharInvitationInfoVO weCharInvitationInfoVO = clientFriendsInviteServiceImpl.inviteByWeChar(initiator);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(weCharInvitationInfoVO, RemoteWeCharInvitationInfoVO.class));
    }

    @ApiOperation("登录后判定发送邀请好友推动信息（1.4.0）")
    @GetMapping("/sendInviteMsgByLogin")
    public JsonResult<String> sendInviteMsgByLogin() {
        ToClientUser sendee = getToClientUser();
        clientFriendsInviteServiceImpl.sendInviteMsgByLogin(sendee);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("邀请码校验（1.4.0）")
    @GetMapping("/verifyInvitationCode")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(required = true, name = "invitationCode", value = "邀请码", dataType = "String"),
    })
    public JsonResult<String> verifyInvitationCode(String invitationCode) {
        ToClientUser toClientUser = getToClientUser();
        String lang = toClientUser.getLang();
        //邀请码不能为空
        if(null == invitationCode){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        ToClientUser sendee = getToClientUser();
        return clientFriendsInviteServiceImpl.verifyInvitationCode(invitationCode, sendee);
    }

    @ApiOperation("确认邀请（1.4.0）（v1.7修改）")
    @GetMapping("/confirmInvitation")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(required = true, name = "id", value = "邀请表id", dataType = "Long"),
            @ApiImplicitParam(required = true, name = "inviteUserId", value = "邀请人用户id", dataType = "Long"),
    })
    public JsonResult<RemoteClientFriendsInviteVO> confirmInvitation(Long id, Long inviteUserId) {
        ToClientUser sendee = getToClientUser();
        ToClientUser initiator = toClientUserService.getByUserId(inviteUserId);
        ClientFriendsInviteVO clientFriendsInviteVO = clientFriendsInviteServiceImpl.confirmInvitation(id, initiator, sendee);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(clientFriendsInviteVO, RemoteClientFriendsInviteVO.class));
    }

    @ApiOperation("查询好友消息（1.4.0）")
    @GetMapping("/getFriendMsg")
    public JsonResult<PageVO<RemoteClientFriendsInviteVO>> getFriendMsg(@RequestParam Integer pageIndex,
                                                                @RequestParam Integer pageSize,
                                                                @RequestParam(required = false) String phoneNumber) {
        ToClientUser toClientUser = getToClientUser();
        PageVO<ClientFriendsInviteVO> pageVO = clientFriendsInviteServiceImpl.getFriendMsg(pageIndex, pageSize, phoneNumber, toClientUser);
        PageVO<RemoteClientFriendsInviteVO> resultVo = new PageVO<>();
        resultVo.setData(BeanUtil.copyToList(pageVO.getData(), RemoteClientFriendsInviteVO.class));
        resultVo.setTotal(pageVO.getTotal());
        return JsonResponseUtil.succ(resultVo);
    }

//    @ApiOperation("查询关联服务状态")
//    @PostMapping("/serviceStatus")
//    //todo 查询关联服务状态
//    public JsonResult<ToClientCarFunctionUnionServerTimeDto> serviceStatus(){
//        ToClientUser toClientUser = null;
////        ToClientUser toClientUser = getToClientUser();
//        return null;
//    }

    @ApiOperation("删除好友消息（1.4.0）")
    @PostMapping("/deleteFriendMsgByIds")
    public JsonResult<Integer> deleteFriendMsgByIds(@RequestBody RemoteFriendsInviteUpdateDto updateDto) {
        Integer res = clientFriendsInviteServiceImpl.deleteFriendMsgByIds(BeanUtil.copyToEntity(updateDto, FriendsInviteUpdateDto.class));
        return JsonResponseUtil.succ(res);
    }

    @ApiOperation("更新消息为已读（1.4.0）")
    @PostMapping("/updateFriendMsgRead")
    public JsonResult<Integer> updateFriendMsgRead(@RequestBody RemoteFriendsInviteUpdateDto updateDto) {
        Long userId = getToClientUserId();
        updateDto.setSendeeId(userId);
        Integer res = clientFriendsInviteServiceImpl.updateFriendMsgRead(BeanUtil.copyToEntity(updateDto, FriendsInviteUpdateDto.class));
        return JsonResponseUtil.succ(res);
    }

    @ApiOperation("更新全部消息为已读（1.4.0）")
    @PostMapping("/updateAllFriendMsgRead")
    public JsonResult<Integer> updateAllFriendMsgRead() {
        Long userId = getToClientUserId();
        Integer res = clientFriendsInviteServiceImpl.updateAllFriendMsgRead(userId);
        return JsonResponseUtil.succ(res);
    }

    @ApiOperation("app端-查询关联服务有效期、可关联人数")
    @PostMapping(value = "/getRelatedInfo", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<RemoteUserRelateInfoVo> getRelatedInfo() {
        ToClientUser toClientUser = getToClientUser();
        UserRelateInfoVo relatedInfo = toClientFriendService.getRelatedInfo(toClientUser);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(relatedInfo, RemoteUserRelateInfoVo.class));
    }

    @ApiOperation("查询主动关联的失效的好友列表")
    @ApiImplicitParam(name = "search", value = "搜索好友昵称和手机号，支持模糊查询", dataType = "String")
    @GetMapping(value = "/listFailureFriends", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<RemoteFriendListVO>> listFailureFriends(String search){
        // 获取当前登录用户id
        Long userId = getToClientUser().getUserId();
        List<FriendListVO> list = toClientFriendService.listFailureFriends(userId, search);
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteFriendListVO.class));
    }

    @ApiOperation("选择保留的好友设置状态生效")
    @ApiParam(name = "req", value = "保留好友列表请求体")
    @PostMapping(value = "/retainFriends", consumes = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<Integer> retainFriends(@RequestBody RemoteRetainFriendsReq req){
        List<Long> userIdList = req.getUserIdList();
        // 可以不选择好友调用该接口
        if (CollUtil.isEmpty(userIdList)){
            return JsonResponseUtil.succ();
        }
        // 获取当前登录用户id
        Long myId = getToClientUser().getUserId();
        Integer integer = toClientFriendService.retainFriends(myId, userIdList);
        if (integer > 0){
            return JsonResponseUtil.succ();
        }else {
            return JsonResponseUtil.fail(AbbreviatedErrorType.OPERATING_ERROR);
        }
    }

    @Override
    @GetMapping("/getInitiativeRelateFriends")
    public JsonResult<Long> getInitiativeRelateFriends(@RequestParam("userId") Long userId) {
        return JsonResponseUtil.succ(toClientFriendService.getInitiativeRelateFriends(userId));
    }

    @Override
    @GetMapping("/getTotalRelateCount")
    public JsonResult<Long> getTotalRelateCount(@RequestParam("userId") Long userId) {
        return JsonResponseUtil.succ(toClientFriendService.getTotalRelateCount(userId));
    }

    @Override
    @GetMapping("/countValidFriends")
    public JsonResult<Long> countValidFriends(@RequestParam("userId") Long userId) {
        return JsonResponseUtil.succ(toClientFriendService.countValidFriends(userId));
    }

    @Override
    @GetMapping("/countFailureFriends")
    public JsonResult<Long> countFailureFriends(@RequestParam("userId") Long userId) {
        return JsonResponseUtil.succ(toClientFriendService.countFailureFriends(userId));
    }

}
