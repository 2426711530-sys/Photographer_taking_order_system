package com.yhd.order_taking_system.common;

import lombok.Data;

import java.util.List;

/**
 * 分页查询统一返回结果类
 */
@Data
public class PageResult<T> {
    private int pageNum;      // 当前页码
    private int pageSize;     // 每页数量
    private long total;       // 总记录数
    private int totalPages;   // 总页数
    private List<T> list;     // 当前页数据

    public PageResult(int pageNum, int pageSize, long total, List<T> list) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.totalPages = (int) Math.ceil((double) total / pageSize);
        this.list = list;
    }

    /**
     * 快速构建分页结果
     */
    public static <T> PageResult<T> build(int pageNum, int pageSize, long total, List<T> list) {
        return new PageResult<>(pageNum, pageSize, total, list);
    }
}
