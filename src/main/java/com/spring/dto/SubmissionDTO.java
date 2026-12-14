package com.spring.dto;

import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionDTO {

    private Integer id;

    @NotNull(message = "Assignment is required")
    private Integer assignmentId;

    private String assignmentTitle;
    private Integer studentId;
    private String studentName;

    @NotBlank(message = "Please submit your file URL or link")
    private String fileUrl;

    private String notes;
    private String status;
    private LocalDateTime submittedAt;
    private Integer classroomId;
    private String className;
    private String teacherName;
    private Integer points;
    private LocalDateTime dueDate;
}
