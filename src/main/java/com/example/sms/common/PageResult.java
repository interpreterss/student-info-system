package com.example.sms.common;

import java.util.List;

public class PageResult<T> {

    private List<T> list;
    private long total;
    private int pageNum;
    private int pageSize;
    private int pages;

    public PageResult(List<T> list, long total, int pageNum, int pageSize) {
        this.list = list;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.pages = pageSize <= 0 ? 0 : (int) ((total + pageSize - 1) / pageSize);
    }

    public static int offset(int pageNum, int pageSize) {
        if (pageNum < 1) {
            pageNum = 1;
        }
        return (pageNum - 1) * pageSize;
    }

    public List<T> getList() {
        return list;
    }

    public long getTotal() {
        return total;
    }

    public int getPageNum() {
        return pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getPages() {
        return pages;
    }

    public boolean isHasPrev() {
        return pageNum > 1;
    }

    public boolean isHasNext() {
        return pageNum < pages;
    }

    public int getPrevPage() {
        return pageNum > 1 ? pageNum - 1 : 1;
    }

    public int getNextPage() {
        return pageNum < pages ? pageNum + 1 : pages;
    }
}