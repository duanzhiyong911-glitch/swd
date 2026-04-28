package com.swd.ljdw.general.util;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.Collections;

/**
 * @author LSY
 * @since 2023/8/10
 */
public class PageUtils {

    public static Integer toCurrentPage(Integer offset, Integer size) {
        if (!check(offset, size)) {
            throw new IllegalArgumentException("分页参数错误");
        }
        return offset == 0 ? 1 : (offset / size + 1);
    }

    private static boolean check(Integer offset, Integer size) {
        return offset >= 0
                && size > 0
                && (offset % size == 0);
    }

    public static <O,T> IPage<T> getEmptyPage(IPage<O> page) {
        IPage<O> oPage = page.setTotal(0L)
                .setRecords(Collections.emptyList());
        return oPage.convert(ori -> (T) null);
    }

    public static <T> IPage<T> getEmptyPage(long current, long size) {
        Page<T> page = Page.of(current, size);
        return getEmptyPage(page);
    }
}
