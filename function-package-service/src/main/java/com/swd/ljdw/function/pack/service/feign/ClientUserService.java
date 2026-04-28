package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;

import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
public interface ClientUserService {

    /**
     * 根据用户id查询
     * @param userId 用户id
     * @return ToClientUser
     */
    ToClientUser getByUserId(Long userId);

    List<Long> getUserIdByTime(Date time);

    List<ToClientUser> getListByPhone(List<String> phones);

}
