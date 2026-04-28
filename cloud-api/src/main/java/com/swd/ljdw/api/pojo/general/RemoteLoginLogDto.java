package com.swd.ljdw.api.pojo.general;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/7/23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteLoginLogDto {

    private Integer fkIdType;

    private Long fkId;

    private Long entId;

    private String loginTime;

    private String ip;

    private String agent;

}
