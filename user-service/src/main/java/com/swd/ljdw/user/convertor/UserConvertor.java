package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.feedbackreplydto.FeedbackReplyResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.api.pojo.user.usermsgdigestdto.RemoteUserMsgDigest;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.res.UserBaseInfoResDto;
import com.swd.ljdw.user.entity.po.SaasUser;
import com.swd.ljdw.user.entity.pojo.FeedbackReply;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.UserMsgDigest;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author yanzu
 * @description 用户实体转换器
 * @create 2023-08-18 11:05
 **/
@Mapper
public interface UserConvertor {

    UserConvertor INSTANCE = Mappers.getMapper(UserConvertor.class);

    List<RemoteUserResDto> userToRemoteUser(List<User> users);

    User remoteUserToUser(RemoteUserResDto dto);

    RemoteUserResDto userToRemoteUser(User user);

    FeedbackReplyResDto feedBackReplyToDto(FeedbackReply feedbackReply);

    List<RemoteUserMsgDigest> userMsgDigestsToRemotes(List<UserMsgDigest> userMsgDigests);

    List<UserMsgDigest> remoteUserMsgDigestsToMsgDigests(List<RemoteUserMsgDigest> remoteUserMsgDigests);

    UserMsgDigest remoteUserMsgDigestToMsgDigest(RemoteUserMsgDigest remoteUserMsgDigest);

    UserBaseInfoResDto tokenUserToUserBaseInfoResDto(TokenUser tokenUser);

    com.swd.ljdw.api.pojo.user.api.User toUser(SaasUser user);
}
