package com.qingxue.admin.common.entity;

import com.github.pagehelper.PageInfo;

import lombok.Data;

@Data
public class PageResult<T> {
    private long total;
    private int page;
    private int pageSize;
    private int pages;
    private java.util.List<T> list;

    public static <T> PageResult<T> of(PageInfo<T> pageInfo) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(pageInfo.getTotal());
        result.setPage(pageInfo.getPageNum());
        result.setPageSize(pageInfo.getPageSize());
        result.setPages(pageInfo.getPages());
        result.setList(pageInfo.getList());
        return result;
    }
}
