package com.swd.ljdw.function.pack.entity.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2023/11/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Enterprise {
    private Long entId;
    private String entName;
    private Integer entType;
    private Long parentId;
    private Integer entLevel;
    private String parentLink;
    private Integer status;
    private Long accountManagerId;
    private Boolean deleted;
    private String createTime;
    private String updateTime;
}
