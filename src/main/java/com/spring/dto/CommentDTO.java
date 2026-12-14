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
public class CommentDTO {

    private Integer id;
    private Integer announcementId;
    private Integer userId;
    private String userName;
    private String userAvatarUrl;
    private String commentText;
    private LocalDateTime createdAt;
}
