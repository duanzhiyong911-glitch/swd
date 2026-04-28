package com.swd.ljdw.commons.pojo.sync;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2024/12/30
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyncEnterpriseJoinMsg {
    private List<EnterpriseJoin> insertList;
    private List<EnterpriseJoin> updateList;
    private List<EnterpriseJoin> deleteList;
    // 是否更新全部，是的话则清空表（慎用）
    private boolean updateAll;
    
    public SyncEnterpriseJoinMsg(List<EnterpriseJoin> insertList, List<EnterpriseJoin> updateList, List<EnterpriseJoin> deleteList) {
        this(insertList, updateList, deleteList, false);
    }
    
    public boolean getUpdateAll() {
        return updateAll;
    }
}
