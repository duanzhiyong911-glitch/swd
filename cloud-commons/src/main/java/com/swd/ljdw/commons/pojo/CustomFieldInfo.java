package com.swd.ljdw.commons.pojo;

import com.swd.ljdw.commons.enums.CustomConfigurationFieldDictEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/12/12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomFieldInfo {

    public CustomFieldInfo(CustomConfigurationFieldDictEnum fieldDictEnum) {
        this.id = fieldDictEnum.getId();
    }

    public CustomFieldInfo(CustomConfigurationFieldDictEnum fieldDictEnum, Object value) {
        this.id = fieldDictEnum.getId();
        this.value = value;
    }

    private Integer id;

    private Object value;

}
