package com.swd.ljdw.general.entity.dto.mq;

import lombok.Data;

import java.util.List;

/**
 * @Description CanalMsgDto
 * @Author wangyi
 * @Date 2025-01-23
 */
@Data
public class CanalMsgDto {
    private String data;
    private String database;
    private Long es;
    private Long id;
    private Boolean isDdl;
    private String mysqlType;
    private String old;
    private List<String> pkNames;
    private String sql;
    private String sqlType;
    private String table;
    private Long ts;
    private String type;
}
