package com.swd.ljdw.function.pack.util;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.function.pack.entity.pojo.User;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;

/**
 * 通用工具类
 *
 * @author: saiuna
 * @Date: 2020/9/7  17:08
 */
@Slf4j
public class CommomUtil {

    /**
     * 未知
     */
    private static final String UN_KONW = "unknown";


    /**
     * 获取访问IP
     *
     * @Author saiuna
     * @Date 2020/9/8 9:05
     * @Param
     */
    public static String getIpAddr(HttpServletRequest request) {
        String ip = request.getHeader("X-Real-IP");
        if (CharSequenceUtil.isBlank(ip) || UN_KONW.equalsIgnoreCase(ip)) {
            ip = request.getHeader("x-forwarded-for");
        }
        if (CharSequenceUtil.isBlank(ip) || UN_KONW.equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Forward-For");
        }
        if (CharSequenceUtil.isBlank(ip) || UN_KONW.equalsIgnoreCase(ip)) {
            ip = request.getHeader("x-forward-for");
        }
        if (CharSequenceUtil.isBlank(ip) || UN_KONW.equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (CharSequenceUtil.isBlank(ip) || UN_KONW.equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (CharSequenceUtil.isBlank(ip) || UN_KONW.equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (CharSequenceUtil.isBlank(ip) || UN_KONW.equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (CharSequenceUtil.isBlank(ip) || UN_KONW.equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }


    /**
     * 防止sql 注入 部分
     *
     * @Author saiuna
     * @Date 2020/9/9 14:02
     * @Param
     * @Return
     * @Exception
     */
    public static String FormatErrorMsg(String str, int maxLen) {
        String[] arr = str.split("\n");
        StringBuilder sb = new StringBuilder();
        for (String  va : arr) {
            if (CharSequenceUtil.isNotBlank(va)){
                String replaceAll = va.replaceAll("#", "");
                if (replaceAll.length() > maxLen){
                    sb.append(replaceAll, 0, maxLen);
                    break;
                }
            }
        }

        return sb.length() > maxLen ? sb.toString().substring(0, maxLen) : sb.toString();
    }

    /**获取数据库批处理最大的请求数量*/
    public static int getHandleBatchSize(Class<?> clazz) {
        return 2000 / clazz.getDeclaredFields().length - 1;
    }


    /**
     *
     * 获取用户类型， 弱化用户类型， 主要区分 虚拟用户 和 实体用户 及管理员
     * <br/>
     * <pre>
     *  实体用户中统一userType ,
     *  管理员为 0
     *  虚拟用户为 999
     *  其余为 1
     *  特殊 单车用户 5
     * <pre/>
     *
     *
     * @author: saiuna
     * @Date: 2020/9/16  11:04
     */
//    public static Integer getRoleUserType(User user) {
//        //管理员
//        if (UserConstant.ADMIN_PARENT_ID.equals(user.getParentId())) {
//            return UserConstant.ROLE_ADMIN_TYPE;
//        }
//        //虚拟用户
//        if (user.getUserFic() != null) {
//            return UserConstant.ROLE_VIRTUAL_TYPE;
//        }
//
//        Boolean isImei= ImeiUtil.isImei(user.getUserName());
//        if (isImei) {
//            //单车用户
//           return UserConstant.ACCOUNT_CAR;
//        }
//        return UserConstant.ROLE_NORMAL_TYPE;
//    }



    /**
     *
     * 获取用户类型， 弱化用户类型， 主要区分 虚拟用户 和 实体用户 及管理员
     * <br/>
     * <pre>
     *  管理员为 0
     *  虚拟用户为 999
     *  其余为 1
     * <pre/>
     *
     * @author: saiuna
     * @Date: 2020/9/16  11:04
     */
    public static Integer getRoleUserType(User user) {
        //管理员
        if (UserConstant.ADMIN_PARENT_ID.equals(user.getParentId())) {
            return UserConstant.ROLE_ADMIN_TYPE;
        }
//        //虚拟用户
//        if (user.getUserFic() != null) {
//            return UserConstant.ROLE_VIRTUAL_TYPE;
//        }
        return UserConstant.ROLE_NORMAL_TYPE;
    }
//
//    /**
//     * 根据用户类型返回 权限标识符
//     * <br/>
//     * 返回null则为虚拟用户
//     * @author: saiuna
//     * @Date: 2020/9/16  14:08
//     */
//    public static Set<String> getRoleUserTypeWitoutVirtual(User user, int i) {
//
//        //必须先处理虚拟用户    虚拟用户
//        if (user.getUserFic() != null) {
//            //旧虚拟用户 默认给经销商权限
//            if (CharSequenceUtil.isNotBlank(user.getUserFic().getFunctions())) {
//                return PermissionBuffer.getInstance().getOldVirtualPermission();
//            }
//            return null;
////            return PermissionBuffer.getInstance().getOldVirtualPermission();
//        }
//
//        Boolean isImei = ImeiUtil.isImei(user.getUserName());
//        //单车用户（终端）
//        if (isImei) {
//            if (i == 1){
//                return PermissionBuffer.getInstance().getVideoPermission();
//            }else {
//                return PermissionBuffer.getInstance().getDefaultPermission();
//            }
//        }
//
//        //系统管理员
//        if (UserConstant.ADMIN_PARENT_ID.equals(user.getParentId())) {
//            return PermissionBuffer.getInstance().getAdminPermission();
//        }
//
//        //普通管理员
//        if (user.getUserType() == 0) {
//            return PermissionBuffer.getInstance().getManagerPermission();
//        }
//        //经销商
//        if (user.getUserType() == 1) {
//            return PermissionBuffer.getInstance().getBussinessPermission();
//        }
//        //汽车金融用户
//        if (user.getUserType() == 7) {
//            // 产品需求：request header中clientType为null或者是app端的，则汽车金融用户的权限是经销商的权限
//            if (CharSequenceUtil.isBlank(user.getClientType()) || ClientTypeConstant.APP.contains(user.getClientType())) {
//                return PermissionBuffer.getInstance().getBussinessPermission();
//            }
//            return PermissionBuffer.getInstance().getCarFinancePermission();
//        }
//        //C端服务商
//        if (user.getUserType() == 8) {
//            return PermissionBuffer.getInstance().getClientPermission();
//        }
//
//        //其余均为 普通用户处理
//        return PermissionBuffer.getInstance().getNormalPermission();
//    }



    public static void main(String[] args) {

    }
}
