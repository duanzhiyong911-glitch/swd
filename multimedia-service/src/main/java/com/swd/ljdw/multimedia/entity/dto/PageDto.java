package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * 分页类
 *
 * @param <T> the type parameter
 * @author icxx
 * @version 1.0
 * @since 2019 -02-18 11:36:26
 */
@Data
public class PageDto<T> {

    /**
     * The Total.
     */
    int total;
    /**
     * The Page.
     */
    int pageIndex;
    /**
     * The Page size.
     */
    int pageSize;

    /**
     * The Content.
     */
    List<T> content;

}
