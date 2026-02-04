package com.singer.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页信息
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageInfo<T> {
    
    /**
     * 数据列表
     */
    private List<T> records;
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 每页大小
     */
    private Long size;
    
    /**
     * 当前页码
     */
    private Long current;
    
    /**
     * 总页数
     */
    private Long pages;
    
    /**
     * 从MyBatis-Plus的IPage转换
     */
    public static <T> PageInfo<T> of(IPage<T> page) {
        return new PageInfo<>(
            page.getRecords(),
            page.getTotal(),
            page.getSize(),
            page.getCurrent(),
            page.getPages()
        );
    }
    
}

