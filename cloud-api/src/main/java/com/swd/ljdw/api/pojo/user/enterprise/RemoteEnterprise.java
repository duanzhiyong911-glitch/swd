package com.swd.ljdw.api.pojo.user.enterprise;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2023/11/20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RemoteEnterprise {
    private Long entId;
    private String entName;
    private Integer entType;
    private Long parentId;
    private Integer entLevel;
    private String parentLink;
    private Integer status;
    private Long accountManagerId;
    private String imageUrl;
    private Boolean subAlarm;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
