package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.pojo.phone.ClientFriendsInvite;
import com.swd.ljdw.user.entity.pojo.phone.vo.ClientFriendsInviteVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author ch
 * @since 2023-06-16
 */
public interface ClientFriendsInviteDao extends BaseMapper<ClientFriendsInvite> {

    List<ClientFriendsInviteVO> getFriendMsgByCondition(@Param("offset") Integer offset,
                                                        @Param("pageSize") Integer pageSize,
                                                        @Param("phoneNumber") String phoneNumber,
                                                        @Param("userId") Long userId);

    Integer getFriendMsgByConditionCount(@Param("phoneNumber") String phoneNumber,
                                         @Param("userId") Long userId);
}
