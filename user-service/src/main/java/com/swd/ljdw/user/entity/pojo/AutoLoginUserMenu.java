package com.swd.ljdw.user.entity.pojo;

import lombok.Data;

import java.util.Date;

/**
 * 免登录用户定制化菜单显示
 * @author LiuYadai
 */
@Data
public class AutoLoginUserMenu {

    /**
     * 主键id
     */
    private Integer id ;
    /**
     * 用户id
     */
    private Long userId ;
    /**
     * 菜单id
     */
    private Long menuId ;
    /**
     * 备注
     */
    private String remark ;
    /**
     * 创建时间
     */
    private Date createTime ;
    /**
     * 修改时间
     */
    private Date updateTime ;

}
