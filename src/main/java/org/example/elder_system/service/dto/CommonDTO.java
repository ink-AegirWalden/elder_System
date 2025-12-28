package org.example.elder_system.service.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 通用响应DTO
 */
@Data
public class CommonDTO {
    private Integer code;
    private String message;
    private Object data;
    private LocalDateTime timestamp;

    public CommonDTO(Integer code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public static CommonDTO success(String message, Object data) {
        return new CommonDTO(200, message, data);
    }

    public static CommonDTO success(Object data) {
        return new CommonDTO(200, "操作成功", data);
    }

    public static CommonDTO error(String message) {
        return new CommonDTO(500, message, null);
    }

    public static CommonDTO error(Integer code, String message) {
        return new CommonDTO(code, message, null);
    }
}