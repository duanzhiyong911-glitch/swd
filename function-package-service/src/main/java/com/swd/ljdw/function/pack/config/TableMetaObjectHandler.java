package com.swd.ljdw.function.pack.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.swd.ljdw.commons.util.DateTimeUtil;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class TableMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入时填充
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        Date date = DateTimeUtil.getUTCDate();
        this.strictInsertFill(metaObject, "createTime", Date.class, date);
        this.strictInsertFill(metaObject, "updateTime", Date.class, date);
    }

    /**
     * 修改时填充
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        Date date = DateTimeUtil.getUTCDate();
        this.strictUpdateFill(metaObject, "updateTime", Date.class, date);
    }
}
