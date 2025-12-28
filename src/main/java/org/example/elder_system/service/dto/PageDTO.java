package org.example.elder_system.service.dto;

import lombok.Data;
import java.util.List;

/**
 * 分页响应DTO
 */
@Data
public class PageDTO<T> {
    private Integer pageNum;      // 当前页
    private Integer pageSize;     // 每页大小
    private Long total;           // 总记录数
    private Integer totalPages;   // 总页数
    private List<T> list;         // 数据列表

    public PageDTO(Integer pageNum, Integer pageSize, Long total, List<T> list) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.totalPages = (int) Math.ceil((double) total / pageSize);
        this.list = list;
    }
}