package com.spring.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GradeDTO {

    private Integer id;

    @NotNull(message = "Please select a submission to grade")
    private Integer submissionId;

    private Integer teacherId;
    private String teacherName;

    @NotNull(message = "Score is required")
    @DecimalMin(value = "0", message = "Score must be zero or positive")
    private BigDecimal score;

    private String feedback;
    private LocalDateTime gradedAt;
    private Integer studentId;
    private String studentName;
    private Integer assignmentId;
    private String assignmentTitle;
    private Integer maxPoints;
    private Integer classroomId;
    private String className;
    private String fileUrl;
}
