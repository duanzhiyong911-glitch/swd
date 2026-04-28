package com.swd.ljdw.general.entity.openapi.pojo;

import lombok.Data;

import java.util.Date;

@Data
public class OAuth2Client {

    private Long id ;
    /** 客户端名称 */
    private String clientName ;
    /** 客户端id */
    private String clientId ;
    /** 客户端安全key */
    private String clientSecret ;
    /** 授权用户id（资源端用户） */
    private String entId ;
    /** 是否有效：-1无效；1有效 */
    private Integer useful ;
    /** 备注 */
    private String remark ;
    /** 创建时间 */
    private Date createTime ;
    /** 更新时间 */
    private Date updateTime ;

}
