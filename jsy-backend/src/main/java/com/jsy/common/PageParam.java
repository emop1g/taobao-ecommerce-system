package com.jsy.common;

import lombok.Data;

@Data
public class PageParam {
    private int page = 1;
    private int limit = 10;
    public int getStart() { return (page - 1) * limit; }
}
