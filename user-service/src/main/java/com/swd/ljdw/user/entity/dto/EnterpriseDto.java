package com.swd.ljdw.user.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2023/11/20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EnterpriseDto {
    private Long entId;
    private String entName;
    private Integer entType;
    private Long parentId;
    private Integer entLevel;
    private String parentLink;
    private Integer status;
    private Long accountManagerId;
    private String imageUrl;
    private Integer subAlarm;
    private Boolean deleted;
    private String phone;
    private String email;
    private String address;
    private String linkMan;
}
