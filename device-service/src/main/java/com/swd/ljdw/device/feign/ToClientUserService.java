package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.po.ToClientUser;

import java.util.List;

/**
 * @author zcone
 */
public interface ToClientUserService {

    ToClientUser getByUserId(Long userId);

    void insert(ToClientUser user);

    ToClientUser getByUserName(String userName);

    int updateServiceUserId(ToClientUser user);

    void updateSelective(ToClientUser user);

    void registerAfter(Long userId, String userName);

    ToClientUser getUserByPhone(String phone);

    List<ToClientUser> selectByUserIds(List<Long> userIds);

}
