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
public class EnrollmentDTO {

    private Integer id;
    private Integer classroomId;
    private String className;
    private String classCode;
    private Integer studentId;
    private String studentName;
    private String studentEmail;
    private LocalDateTime joinedAt;
    private String status;
    private LocalDateTime approvedAt;
}
