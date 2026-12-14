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
public class JoinClassDTO {

    @NotBlank(message = "Class code is required")
    @Size(min = 5, max = 15, message = "Class code must be between 5 and 15 characters")
    private String classCode;
}
