package com.swd.ljdw.device.constant;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2024/3/5
 */
@Getter
public enum State {
    EXPIRED(1, 62),
    ONLINE(2, 63),
    OFFLINE(3, 64),
    NOT_USED(0, 65);

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        java.util.List<Integer> temp = new LinkedList<>();
        for (State value : State.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer state;
    private final Integer transCode;

    State(Integer state, Integer transCode) {
        this.state = state;
        this.transCode = transCode;
    }
}
