package com.spring.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.spring.dto.StudentDTO;
import com.spring.mapper.StudentMapper;
import com.spring.repository.StudentRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository stuRepo;

    @Transactional
    @Override
    public Integer saveStudent(StudentDTO dto) {
        return stuRepo.saveStudent(StudentMapper.toStudentEntity(dto));
    }

    @Transactional(readOnly = true)
    @Override
    public List<StudentDTO> getAllStudents() {
        return StudentMapper.toStudentDTOList(stuRepo.getAllStudents());
    }

    @Transactional(readOnly = true)
    @Override
    public StudentDTO getByStudentId(Integer id) {
        return StudentMapper.toStudentDTO(stuRepo.getByStudentId(id));
    }

    @Transactional
    @Override
    public Integer updateStudent(StudentDTO dto) {
        return stuRepo.updateStudent(StudentMapper.toStudentEntity(dto));
    }

    @Transactional
    @Override
    public void deleteStudent(Integer id) {
        stuRepo.deleteStudent(id);
    }
}
