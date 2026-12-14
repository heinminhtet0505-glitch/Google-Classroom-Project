package com.spring.service;

import java.util.List;
import com.spring.dto.StudentDTO;

public interface StudentService {

    public Integer saveStudent(StudentDTO dto);

    public List<StudentDTO> getAllStudents();

    public StudentDTO getByStudentId(Integer id);

    public Integer updateStudent(StudentDTO dto);

    public void deleteStudent(Integer id);
}
