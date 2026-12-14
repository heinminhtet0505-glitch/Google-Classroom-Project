package com.spring.repository;

import java.util.List;
import com.spring.entity.StudentEntity;

public interface StudentRepository {

    public Integer saveStudent(StudentEntity entity);

    public List<StudentEntity> getAllStudents();

    public StudentEntity getByStudentId(Integer id);

    public Integer updateStudent(StudentEntity entity);

    public void deleteStudent(Integer id);
}
