
package com.swd.ljdw.user.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zcone
 */
public class MenuConstant {

    @Getter
    @AllArgsConstructor
    public enum ClientType {
        /** PC端 */
        PC(1),
        /** APP端 */
        APP(2),

        SAAS_PCB(1),
        SAAS_PCC(2),
        SAAS_APP(3),
        ;
        private Integer clientType;

    }

    /**
    * 菜单类型
    * @Author  saiuna
    * @Date   2020/9/2 11:43
    *
    */
    public enum MenuType {
        /**
         * 目录
         */
        CATALOG(0),
        /**
         * 菜单
         */
        MENU(1),
        /**
         * 按钮
         */
        BUTTON(2);

        private int value;

        MenuType(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    /**
     * 视频监控菜单
     * String 菜单授权码
     * String 菜单名称
     */
    public static final Map<String, String> MENU_MAP = new HashMap<>();

    /**
     * 视频监控菜单
     */
    public static class VideoMenu {
        /**
         * 菜单授权码
         */
        private final String perms;

        /**
         * 菜单名称
         */
        private final String name;

        private VideoMenu(String perms, String name) {
            this.perms = perms;
            this.name = name;
        }

        public String getPerms() {
            return perms;
        }

        public String getName() {
            return name;
        }
    }

    // 使用静态初始化块填充Map
    static {
        MENU_MAP.put("Video", "视频监控");
        MENU_MAP.put("VideoRealTime", "实时视频");
        MENU_MAP.put("VideoPlayback", "视频回放");
        MENU_MAP.put("VideoEventCenter", "事件中心");
        MENU_MAP.put("Video:VideoTask", "下载任务");
        MENU_MAP.put("Finance", "财务中心");
        MENU_MAP.put("AssetManagement", "资产管理");
        MENU_MAP.put("2071", "视频");
        MENU_MAP.put("2072", "回放");
        MENU_MAP.put("2213", "事件中心");
    }

}
