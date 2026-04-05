package com.cl.dao;

/**
 * 分页参数类
 */
public class Pagination {
    private long current;
    private long size;

    public Pagination(long current, long size) {
        this.current = current;
        this.size = size;
    }

    public long getCurrent() {
        return current;
    }

    public void setCurrent(long current) {
        this.current = current;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }
}
