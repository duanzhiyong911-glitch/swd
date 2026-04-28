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
public class SyncCarJoinMsg {
    private List<CarJoin> insertList;
    private List<CarJoin> updateList;
    private List<CarJoin> deleteList;
    // 是否更新全部，是的话则清空表（慎用）
    private boolean updateAll;
    
    public SyncCarJoinMsg(List<CarJoin> insertList, List<CarJoin> updateList, List<CarJoin> deleteList) {
        this(insertList, updateList, deleteList, false);
    }
    
    public boolean getUpdateAll() {
        return updateAll;
    }
}
