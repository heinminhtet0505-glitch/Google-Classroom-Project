package com.spring.dto;

import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AnnouncementDTO {

    private Integer id;

    @NotNull(message = "Please select a classroom")
    private Integer classroomId;

    private String className;
    private Integer teacherId;
    private String teacherName;
    private String teacherAvatarUrl;

    @NotBlank(message = "Announcement title is required")
    @Size(min = 2, max = 150, message = "Title must be between 2 and 150 characters")
    private String title;

    @NotBlank(message = "Announcement content cannot be empty")
    private String content;

    private String attachmentUrl;
    private LocalDateTime createdAt;
}
