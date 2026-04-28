package com.swd.ljdw.commons.pojo.export;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.cursor.Cursor;
import org.apache.ibatis.session.SqlSession;

import java.io.IOException;

// 游标包装类，用于管理 SqlSession 生命周期
@Data
@Slf4j
public class CursorWrapper<T> implements AutoCloseable {
    private final SqlSession sqlSession;
    private final Cursor<T> cursor;
    
    public CursorWrapper(SqlSession sqlSession, Cursor<T> cursor) {
        this.sqlSession = sqlSession;
        this.cursor = cursor;
    }
    
    public Cursor<T> getCursor() {
        return cursor;
    }
    
    @Override
    public void close() {
        try {
            if (cursor != null) {
                cursor.close();
                log.debug("=============游标关闭=============");
            }
            if (sqlSession != null) {
                // 确保事务提交
                sqlSession.commit();
                log.debug("=============事务提交=============");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            sqlSession.close();
            log.debug("=============SqlSession 关闭=============");
        }
    }
}