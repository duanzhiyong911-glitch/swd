package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.mapper.core.MenuDao;
import com.swd.ljdw.user.mapper.core.UserDao;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.service.ShiroService;
import com.swd.ljdw.user.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service("shiroServiceImpl")
public class ShiroServiceImpl implements ShiroService {
    @Autowired
    private MenuDao menuDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private TokenService tokenService;

    /**
     * 仅供 新虚拟和实体用户 获取权限
     * @author: saiuna
     * @Date: 2020/9/16  11:46
     */
    @Override
    public Set<String> getUserPermissions(User user) {
        List<String> permsList = new ArrayList<>();

        //虚拟用户
//        if (user.getUserFic() != null) {
//            Integer userFicId = user.getUserFic().getUserFicId();
//            permsList =  userDao.queryAllPerms(new HMapUtils().put("userId", userFicId).put("userType", UserConstant.ACCOUNT_VIRTUAL));
//        }else if(UserConstant.ADMIN_PARENT_ID.equals(user.getParentId())){
//            //系统管理员，拥有最高权限
//            List<SysMenu> menuList = sysMenuDao.getAll();
//            permsList = new ArrayList<>(menuList.size());
//            for(SysMenu menu : menuList){
//                permsList.add(menu.getPerms());
//            }
//        }else{
//            //实体用户
//            Integer userType = CommomUtil.getRoleUserType(user);
//            permsList = userDao.queryAllPerms(new HMapUtils().put("userId", user.getUserId()).put("userType", userType));
//        }
//
//        //用户权限列表
        Set<String> permsSet = new HashSet<>((int)(permsList.size()/0.75) + 10);
//        for(String perms : permsList){
//            if(StringUtil.isBlank(perms)){
//                continue;
//            }
//            permsSet.addAll(Arrays.asList(perms.trim().split(",")));
//        }
        return permsSet;
    }

    @Override
    public User queryByToken(String token) {
        return tokenService.getUser(token);
    }

    @Override
    public User queryUser(Long userId) {
        return userDao.getByUserId(userId);
    }

    // todo shiro
//    @Override
//    public JSONObject getUserByBizModel(String bizModel) {
//        User user = (User) SecurityUtils.getSubject().getPrincipal();
//        JSONObject result = new JSONObject();
//        if (bizModel.equals(BizModelConstant.toC)) {
//            ToClientUser toClientUser = BeanUtil.copyToEntity(user, ToClientUser.class);
//            result.put(BizModelConstant.toCUser, toClientUser);
//        } else {
//            result.put(BizModelConstant.toBUser, user);
//        }
//        return result;
//    }

//    @Override
//    public User getToBizUser() {
//        JSONObject jsonObject = getUserByBizModel(BizModelConstant.toB);
//        if (Objects.isNull(jsonObject)) {
//            throw new BaseException(UserErrorType.USER_IS_NOT_BELONG_TO_TOB_USER);
//        }
//        return (User) jsonObject.get(BizModelConstant.toBUser);
//    }

//    @Override
//    public ToClientUser getToClientUser() {
//        JSONObject jsonObject = getUserByBizModel(BizModelConstant.toC);
//        if (Objects.isNull(jsonObject)) {
//            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//        }
//        return (ToClientUser) jsonObject.get(BizModelConstant.toCUser);
//    }

}
