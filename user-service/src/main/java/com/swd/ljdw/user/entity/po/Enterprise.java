package com.swd.ljdw.user.entity.po;

import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.user.constant.EntStatus;
import com.swd.ljdw.user.constant.EnterpriseConstant;
import com.swd.ljdw.base.core.exception.BaseException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/11/20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Enterprise {
    private Long entId;
    private String entName;
    private Integer entType;
    private Long parentId;
    private Integer entLevel;
    private String parentLink;
    private Integer status;
    @Deprecated
    private Long accountManagerId;
    private String imageUrl;
    private Boolean deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Boolean subAlarm;
    private String linkMan;
    private String phone;
    private String address;
    private String email;
    private String remark;

    public static final Enterprise ROOT_PARENT = new Enterprise(EnterpriseConstant.ROOT_PARENT_ID, 0, StringUtils.EMPTY);

    public Enterprise(Long entId, Integer entLevel, String parentLink) {
        this.entId = entId;
        this.entLevel = entLevel;
        this.parentLink = parentLink;
    }


    private void checkParent(Enterprise parent) {
        if (Objects.isNull(parent)
            || Objects.isNull(parent.getEntId())
            || Objects.isNull(parent.getParentLink())
            || Objects.isNull(parent.getEntLevel())) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
    }

    private String calParentLink(Enterprise parent) {
        String parentParentLink = parent.getParentLink();
        return parentParentLink + getEntId() + ".";
    }

    public void createNow() {
        setEntId(SnowFlakeComponent.getInstance().nextId());
        LocalDateTime utcNow = LocalDateTime.now(ZoneOffset.UTC);
        setCreateTime(utcNow);
        setUpdateTime(utcNow);
        if (Objects.isNull(getStatus())) {
            setStatus(EntStatus.ENABLE.getCode());
        }
    }

    public void setParent(Enterprise parent) {
        if (Objects.isNull(parent)) {
            parent = ROOT_PARENT;
        }
        checkParent(parent);
        setParentId(parent.getEntId());
        setParentLink(calParentLink(parent));
        setEntLevel(parent.getEntLevel() + 1);
    }
}
