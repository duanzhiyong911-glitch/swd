package com.swd.ljdw.general.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 位置信息，已经将exData解析成对象
 * @author icxx
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PositionWithExDataObjDTO extends Position{
    private ExDataDTO exDataObj;
}
