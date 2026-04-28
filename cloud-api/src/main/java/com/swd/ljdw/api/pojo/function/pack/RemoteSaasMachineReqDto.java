package com.swd.ljdw.api.pojo.function.pack;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteSaasMachineReqDto {

    /** 版本id列表 */
    private List<Long> versionIds;

}
