package com.spring.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {

    private Integer id;
    private Integer userId;
    private String title;
    private String message;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
