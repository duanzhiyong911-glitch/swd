package com.swd.ljdw.user.constant;

import java.util.*;

/**
 * 帮助中心菜单白名单常量
 * 按父子层级结构定义，避免同名菜单误判
 *
 * @author xJh
 * @since  2026/1/28
 */
public class HelpCenterMenuConstant {

    private HelpCenterMenuConstant() {
    }

    /**
     * 一级菜单白名单
     */
    public static final Set<String> LEVEL_ONE_MENUS = new HashSet<>(Arrays.asList(
            "账号设置", "账号首页", "定位监控", "视频监控", "我的业务", "财务中心", "统计报表", "组织管理", "系统管理"
    ));

    /**
     * 二级菜单白名单，key为一级菜单名称，value为该一级菜单下允许的二级菜单
     */
    public static final Map<String, Set<String>> LEVEL_TWO_MENUS = new HashMap<>();

    static {
        LEVEL_TWO_MENUS.put("账号设置", new HashSet<>(Collections.singletonList("个人中心")));

        LEVEL_TWO_MENUS.put("视频监控", new HashSet<>(Arrays.asList(
                "监控大屏", "实时视频", "视频回放", "事件中心", "下载任务"
        )));

        LEVEL_TWO_MENUS.put("我的业务", new HashSet<>(Arrays.asList(
                "我的客户", "设备记录", "保养记录", "分享管理"
        )));

        LEVEL_TWO_MENUS.put("财务中心", new HashSet<>(Arrays.asList(
                "资产管理", "订单管理", "财务管理", "续费升级"
        )));

        LEVEL_TWO_MENUS.put("统计报表", new HashSet<>(Arrays.asList(
                "运行统计", "报警统计", "温湿度统计", "行业统计", "区域统计", "打卡统计", "报表任务", "数据导出"
        )));

        LEVEL_TWO_MENUS.put("组织管理", new HashSet<>(Arrays.asList(
                "成员管理", "部门管理", "角色管理", "客户类型"
        )));

        LEVEL_TWO_MENUS.put("系统管理", new HashSet<>(Arrays.asList(
                "版本设置", "Geokey", "配置管理", "自定义型号", "反馈管理", "日志管理", "更换IMEI", "公告管理", "定制应用"
        )));
    }

    /**
     * 判断一级菜单是否在白名单中
     */
    public static boolean isLevelOneAllowed(String menuName) {
        return menuName != null && LEVEL_ONE_MENUS.contains(menuName);
    }

    /**
     * 判断二级菜单是否在白名单中
     * @param parentName 父级菜单名称
     * @param menuName 当前菜单名称
     */
    public static boolean isLevelTwoAllowed(String parentName, String menuName) {
        if (parentName == null || menuName == null) {
            return false;
        }
        Set<String> children = LEVEL_TWO_MENUS.get(parentName);
        return children != null && children.contains(menuName);
    }
}
