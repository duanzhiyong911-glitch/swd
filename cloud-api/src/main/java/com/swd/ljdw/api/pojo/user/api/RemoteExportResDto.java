package com.swd.ljdw.api.pojo.user.api;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2025/6/9
 */
@Data
public class RemoteExportResDto {
    String tableHeads;
    List<String[]> result;
}
