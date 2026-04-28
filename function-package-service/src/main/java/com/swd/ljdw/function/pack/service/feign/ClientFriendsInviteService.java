package com.swd.ljdw.function.pack.service.feign;

import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
public interface ClientFriendsInviteService {

    Long countInvitedFriend(Date startTime, Date endTime);

    List<Long> getInvitedFriendUserIds(Date startTime, Date endTime);

    Long selectBySenderId(Long senderId);

}
