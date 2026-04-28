package com.swd.ljdw.api.pojo.user.enterprise;

import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/8
 */
@Data
public class RemoteEnterpriseBriefInfoDto {
    private Long entId;
    private String entName;
    private Integer entType;
    private String parentLink;
    private Long parentId;
}
