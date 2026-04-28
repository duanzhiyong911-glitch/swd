package com.swd.ljdw.device.constant;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/3/5
 */
@Getter
public enum ClientServiceState {
    ACTIVATED(1, 275),
    INACTIVATED(2, 276);

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (ClientServiceState value : ClientServiceState.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer state;
    private final Integer transCode;

    ClientServiceState(Integer state, Integer transCode) {
        this.state = state;
        this.transCode = transCode;
    }

    public static ClientServiceState getByState(Integer state) {
        for (ClientServiceState value : ClientServiceState.values()) {
            if (Objects.equals(state, value.getState())) {
                return value;
            }
        }
        return null;
    }
}
