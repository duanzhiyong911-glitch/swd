package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.user.userdto.GetPhoneByClientUserResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.business.EmailUser;
import com.swd.ljdw.user.entity.pojo.user.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/12 11:10
 */
public interface ToClientUserService extends IService<ToClientUser> {

    /**
     * C端用户登录
     * @param toClientLoginDto 登录入参
     * @param request 请求
     * @return User
     */
    ToClientUser toClientLogin(ToClientLoginDto toClientLoginDto, HttpServletRequest request);

    /**
     * 发送短信验证码
     * @param smsDto 发送短信入参
     */
    void sendSmsMsg(ToClientSmsDto smsDto);

    /**
     * 发送邮箱验证码
     * @param toClientEmailDto 邮箱入参
     * @param lang 语言
     * @return 邮箱用户
     */
     EmailUser sendEmailMsg(ToClientEmailDto toClientEmailDto, String lang);

    /**
     * 注册用户
     * @param userDto C端用户入参
     * @return ToClientUser
     */
    ToClientUser register(ToClientUserDto userDto);

    void registerAfter(Long userId, String phone);

    String generateImei(String phone);

    /**
     * 忘记密码
     * @param userDto C端用户入参
     * @return ToClientUser
     */
    ToClientUser forgetPwd(ToClientUserDto userDto);

    /**
     * 根据用户名称获取C端用户
     * @param userName 用户名称
     * @return ToClientUser
     */
    ToClientUser getByUserName(String userName);

    /**
     * 根据用户id获取C端用户
     * @param userId 用户id
     * @return ToClientUser
     */
    ToClientUser getByUserId(Long userId);

    /**
     * 根据邀请码获取C端用户
     * @param invitationCode 邀请码
     * @return
     */
    ToClientUser getByInvitationCode(String invitationCode);

    /**
     * 通过用户id查询用户信息列表
     * @param userIds 用户id列表
     * @return 用户信息列表
     */
    List<ToClientUser> selectByUserIds(List<Long> userIds);

    /**
     * 添加C端用户
     * @param user C端用户
     */
    void insert(ToClientUser user);

    /**
     * 更新密码
     * @param user 用户
     */
    void updatePsw(ToClientUser user);

    /**
     * 删除用户
     * @param userId 用户id
     */
    void del(Long userId);

    /**
     * 更新用户
     * @param user 用户
     */
    void updateSelective(ToClientUser user);

    /**
     * 更新时区和语言
     * @param user 用户
     */
    void updateTimeAndLang(ToClientUser user);

    /**
     * 根据车辆id获取所绑定的用户信息
     * @param carId 车辆id
     * @return ToClientUser
     */
    ToClientUser getBoundUserByCarId(Long carId);

    /**
     * 注销用户
     * @param userDto 用户入参
     * @param tokenUser C端登录用户
     */
    void logout(ToClientUserDto userDto, ToClientUser tokenUser);

    /**
     * 获取用户信息
     * @param toClientUser C端用户
     * @return ToClientUser
     */
    ToClientUser getUserInfo(ToClientUser toClientUser);

    /**
     * C端1.4,获取用户列表
     * @param clientUserListDto
     * @return
     */
    JsonResult<List<ToClientUserVO>> list(ClientUserListDto clientUserListDto, ToClientUser toClientUser);

    /**
     * C端1.4,用户禁用/启用
     * @param toClientUserEnableDto
     * @return
     */
    int enable(ToClientUserEnableDto toClientUserEnableDto);

    /**
     * C端1.4,设备查询
     * @param userId
     * @return
     */
    JsonResult<List<DeviceListVO>> listDevice(Long serviceProviderId,Long userId);

    /**
     * 登出清除用户信息缓存
     * @param tokenUser
     */
    void exitClearInfo(ToClientUser tokenUser);

    /**
     * 更新C端用户服务商
     * @param tokenUser C端用户实体
     * @return 更新成功数量
     */
    int updateServiceUserId(ToClientUser tokenUser);

    void initUserInfo();


    void initServiceUserId();

    /**
     * 更新C端用户最后登录时间
     * @param toClientUser C端用户实体
     */
    public void updateLastLoginTime(ToClientUser toClientUser);

    /**
     * 判断当前邀请码在数据库中是否有重复
     * @param invitationCode 邀请码
     * @return 是否
     */
    boolean isDuplicateInviteCode(String invitationCode);

    /**
     * 更新用户新老用户状态标记（v1.7）
     * @param userToken
     * @return
     */
    int updateUserFlag(ToClientUser userToken);

    /**
     * 查询新老用户状态标记（v1.7）
     * @param userToken
     * @return
     */
    UserFlagVo getUserFlag(ToClientUser userToken);

    /**
     * 查询某个时间前的用户id
     * @param time 时间
     * @return List<Long>
     */
    List<Long> getUserIdByTime(Date time);

    /**
     * 查询用户列表信息(国际1.0)
     * @param toClientAbroadUserListDto
     * @return
     */
    JsonResult<List<ToClientUserVO>> abroadList(ClientAbroadUserListDto toClientAbroadUserListDto);

    /**
     * 用户绑定设备列表(国际1.0)
     * @param serviceProviderId
     * @param userId
     * @return
     */
    JsonResult<List<DeviceListVO>> abroadListDevice(Long serviceProviderId, Long userId);

    List<ToClientUser> getListByPhone(List<String> phones);

    ToClientUser getUserByPhone(String phone);

    List<GetPhoneByClientUserResDto> getPhoneByClientUser(List<Long> userIdList);
}
