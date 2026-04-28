package com.swd.ljdw.general.entity.openapi.pojo;

import lombok.Data;

import java.util.Date;

@Data
public class OAuth2User {

    private Long id ;
    /** 用户id */
    private String employeeId ;
    /** 用户名 */
    private String username ;
    /** 用户是否有效：-1无效，1有效 */
    private Integer useful ;
    /** 关联的客户端id */
    private String clientId ;
    /** 用户和客户端的层级关系：1表示客户端在资源服务器中既是该用户，其他表示该用户的下级 */
    private Integer level ;
    /** 备注 */
    private String remark ;
    /** 创建时间 */
    private Date createTime ;
    /** 更新时间 */
    private Date updateTime ;

}
