package com.swd.ljdw.api.pojo.general;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2022/12/29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LanguageTransVo {
    private Integer code;
    private String trans;
}
