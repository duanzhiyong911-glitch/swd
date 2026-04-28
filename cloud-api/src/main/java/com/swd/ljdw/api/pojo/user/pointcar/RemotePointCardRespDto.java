package com.swd.ljdw.api.pojo.user.pointcar;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/11/25
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemotePointCardRespDto {
    /** 客户id */
    private Long entId;
    /** 一年导入点数量 */
    private Integer annualImportCount;
    /** 终身导入点数量 */
    private Integer lifeImportCount;
    /** 一年续费卡数量 */
    private Integer annualRenewCardCount;
    /** 终身续费卡数量 */
    private Integer lifeRenewCardCount;
    /** 创建时间 */
    private String createTime;
    /** 更新时间 */
    private String updateTime;
}
