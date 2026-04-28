package com.swd.ljdw.api.pojo.user.userdto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/4/26
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteFkIdResDto {
    private Integer fkIdType;
    private Long fkId;
}
