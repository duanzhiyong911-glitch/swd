package com.swd.ljdw.api.pojo.user.enterprise;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author LSY
 * @since 2024/10/30
 */
@Data
public class RemoteEntAuthConfigResDto {
    private Long id;

    private Long entId;

    private String entName;

    private List<Integer> configItem;

    private Boolean isChild;

    private String remark;

    private Date createTime;

    private Date updateTime;
}
