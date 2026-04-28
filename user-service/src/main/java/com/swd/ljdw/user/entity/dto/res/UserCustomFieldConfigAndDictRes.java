package com.swd.ljdw.user.entity.dto.res;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author lrk
 * @date 2025/12/18
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCustomFieldConfigAndDictRes {

    private Integer moduleType;

    private List<CustomFieldDictRes> userDictList;

    private UserCustomFieldConfigRes userConfig;

}
