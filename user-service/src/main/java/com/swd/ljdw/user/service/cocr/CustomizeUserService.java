package com.swd.ljdw.user.service.cocr;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.user.entity.po.SaasUser;
import com.swd.ljdw.user.entity.pojo.business.EmailUser;
import com.swd.ljdw.user.entity.pojo.cocr.*;
import com.swd.ljdw.user.entity.vo.AccountEmailVo;
import org.apache.ibatis.annotations.Param;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * ICustomizeUserService : 定制用户表 服务接口
 *
 * @author : icxx
 * @since 2023-08-22
 * @version 1.0
 */
public interface CustomizeUserService extends IService<CustomizeUser> {

	/**
	 * 发送邮箱验证码
	 * @param sendEmailDTO
	 * @return
	 */
	EmailUser sendEmailCode(SendEmailDTO sendEmailDTO);


	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return CustomizeUser 对象
	 */
	CustomizeUser selectById(Long id);

	/**
	 * 根据条件查询
	 *
	 * @param customizeUser 对象
	 * @return CustomizeUser
	 */
	CustomizeUser selectOne(CustomizeUser customizeUser);

	/**
	 * 根据邮箱查询定制化注册用户
	 * @param email
	 * @return
	 */
	CustomizeUser getByEmail(String email);

	/**
	 * 注册
	 *
	 * @param customizeUserRegisterDTO 对象
	 * @return int
	 */
	CustomizeUserDTO register(CustomizeUserRegisterDTO customizeUserRegisterDTO);

	/**
	 * 登录
	 * @param customizeUserLoginDTO
	 * @param request
	 * @return
	 */
	SaasUser login(CustomizeUserLoginDTO customizeUserLoginDTO, HttpServletRequest request);

	/**
	 * 忘记密码
	 * @param userNameOrImei
	 * @return
	 */
	AccountEmailVo findAccount(String userNameOrImei);

	/**
	 * 重置密码
	 * @param customizeUserRegisterDTO
	 * @return
	 */
	void resetPwdByEmail(CustomizeUserRegisterDTO customizeUserRegisterDTO);

	/**
	 * 新增记录
	 * @param email
	 * @param password
	 * @return
	 */
	CustomizeUser insert(String email, String password);

	/**
	 * 修改记录
	 *
	 * @param customizeUser 对象
	 * @return int
	 */
	int update(CustomizeUser customizeUser);

	/**
	 * 更新时区和语言
	 * @param customizeUser
	 * @return
	 */
	int updateTimeAndLang(CustomizeUser customizeUser);

	/**
	 * 批量插入
	 *
	 * @param customizeUserList 对象列表
	 *
	 */
	void insertBatch(List<CustomizeUser> customizeUserList);

	/**
	 * 根据邮箱批量查询定制化注册用户
	 * @param emailList 邮箱列表
	 * @return
	 */
	List<CustomizeUser> getByEmailList(@Param("list") List<String> emailList);

}
