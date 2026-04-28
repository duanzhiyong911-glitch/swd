package com.swd.ljdw.api.pojo.user.usermsgdigestdto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author yanzu
 * @description 用户摘要消息批量已读入参
 * @create 2023-08-18 09:46
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateReadBatchDto {

    private String ids;

    private Map<Integer, String> kindAndIds;

    private Long fkId;

    private Integer fkIdType;
}
