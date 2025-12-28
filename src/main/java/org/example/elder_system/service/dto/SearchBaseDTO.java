// SearchBaseDTO.java - 搜索基类
package org.example.elder_system.service.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SearchBaseDTO {
    private String keyword;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}