// PageQueryDTO.java - 分页查询基类
package org.example.elder_system.service.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;


@Data
public class PageQueryDTO {
    @Min(value = 1, message = "页码必须大于0")
    private Integer pageNum = 1;

    @Min(value = 1, message = "每页大小必须大于0")
    private Integer pageSize = 10;
}