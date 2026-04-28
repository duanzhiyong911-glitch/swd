package com.swd.ljdw.api.pojo.function.pack;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2024/5/27
 */
@Data
public class UpdateChildEntVersionReqDto {
    private Long parentEntId;
    private Long targetEntId;
    private Integer entLevel;
    private List<Long> childEntIdList;
}
