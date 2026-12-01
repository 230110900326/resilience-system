package com.resilience.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/** 分页响应结构 PageResult&lt;T&gt;{records,total,page,size} */
@Data
@AllArgsConstructor
public class PageResult<T> {
    private List<T> records;
    private long total;
    private long page;
    private long size;

    public static <T> PageResult<T> of(List<T> records, long total, long page, long size) {
        return new PageResult<>(records, total, page, size);
    }
}
