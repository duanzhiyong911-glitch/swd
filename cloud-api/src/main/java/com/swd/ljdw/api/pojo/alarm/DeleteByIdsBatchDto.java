package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Data
public class DeleteByIdsBatchDto {
    private List<String> kindAndIds;
    private Long userId;
    private Integer userType;
}
