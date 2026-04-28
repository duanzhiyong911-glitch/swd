package com.swd.ljdw.commons.util;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/10
 */
public class PageUtils {

    public static Integer toOffset(Integer pageIndex, Integer pageSize) {
        return (pageIndex - 1) * pageSize;
    }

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

    public static long getMaxPage(long total, long size) {
        long maxPage = total / size;
        return total % size > 0 ? maxPage + 1 : maxPage;
    }

    public static <S, R> IPage<R> of(IPage<S> sourcePage, List<R> records) {
        Page<R> page = Page.of(sourcePage.getCurrent(), sourcePage.getSize(), sourcePage.getTotal(), sourcePage.searchCount());
        page.setRecords(records);
        return page;
    }
}
