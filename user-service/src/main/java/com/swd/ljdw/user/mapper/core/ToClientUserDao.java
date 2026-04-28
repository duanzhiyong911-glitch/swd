package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.swd.ljdw.api.pojo.user.userdto.GetPhoneByClientUserResDto;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.user.ClientUserListDto;
import com.swd.ljdw.user.entity.pojo.user.ToClientUserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/1/13 14:27
 */
@Mapper
public interface ToClientUserDao extends BaseMapper<ToClientUser> {

    /**
     * 根据帐号查询
     * @param userName 用户名称
     * @return ToClientUser
     */
    ToClientUser getByUserName(String userName);

    /**
     * 根据Id查询
     * @param userId 用户id
     * @return ToClientUser
     */
    ToClientUser getByUserId(Long userId);

    /**
     * 添加用户
     * @param user 用户
     */
    int insert(ToClientUser user);

    /**
     * 修改密码
     * @param user 用户
     */
    void updatePsw(ToClientUser user);

    /**
     * 删除用户
     * @param userId 用户id
     */
    void del(Long userId);

    /**
     * 按需更新用户
     * @param user 用户
     */
    void updateSelective(ToClientUser user);

    /**
     * 更新时区和语言
     * @param user 用户
     */
    void updateTimeAndLang(ToClientUser user);

    /**
     * 根据手机号获取用户名称
     * @param phone 手机号
     * @return C端用户
     */
    ToClientUser getUserByPhone(String phone);

    /**
     * 根据邀请码获取用户
     * @param invitationCode 微信邀请码
     * @return C端用户
     */
    ToClientUser getByInvitationCode(String invitationCode);

    /**
     * 通过用户id查询用户信息列表
     * @param userIds 用户id列表
     * @return 用户信息列表
     */
    List<ToClientUser> selectByUserIds(@Param("userIds") List<Long> userIds);

    /**
     * 1.4，查询用户列表
     * @param clientUserListDto
     * @return
     */
    List<ToClientUserVO> selectClientUserList(@Param("clientUserListDto") ClientUserListDto clientUserListDto);

    /**
     * 1.4，查询用户列表数据总条数
     * @param clientUserListDto
     * @return
     */
    Integer selectClientUserCount(@Param("clientUserListDto") ClientUserListDto clientUserListDto);

    /**
     * 更新C端用户服务商
     * @param tokenUser C端用户实体
     * @return 更新成功数量
     */
    int updateServiceUserId(ToClientUser tokenUser);

    /**
     * 查询某个时间前的用户id
     * @param time 时间
     * @return List<Long>
     */
    List<Long> getUserIdByTime(@Param("time") String time);

    List<GetPhoneByClientUserResDto> getPhoneByClientUser(List<Long> userIdList);
}
