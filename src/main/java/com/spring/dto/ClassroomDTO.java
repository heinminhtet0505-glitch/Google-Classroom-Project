package com.spring.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassroomDTO {

    private Integer id;
    private String classCode;

    @NotBlank(message = "Class name is required")
    @Size(min = 2, max = 100, message = "Class name must be between 2 and 100 characters")
    private String className;

    private String subject;
    private String section;
    private String room;
    private String description;
    private String themeColor;
    private Boolean isArchived;
    private Integer teacherId;
    private String teacherName;
}
