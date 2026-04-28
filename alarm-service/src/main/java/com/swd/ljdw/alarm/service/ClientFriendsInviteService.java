package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mid.ClientFriendsInvite;

/**
 * @author zcone
 */
public interface ClientFriendsInviteService {

    ClientFriendsInvite getByUserId(Long userId);

}
