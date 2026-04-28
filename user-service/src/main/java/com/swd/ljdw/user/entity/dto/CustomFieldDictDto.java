package com.swd.ljdw.user.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * @author lrk
 * @date 2025/12/10
 */
@Data
public class CustomFieldDictDto {

    private Integer id;

    private List<Integer> displayLocation;

    private String fieldName;

    private String fieldDesc;

    private String valueExample;

    private String iconUrl;

}
