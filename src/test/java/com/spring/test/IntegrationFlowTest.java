package com.spring.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.time.LocalDateTime;

import org.junit.Test;

import com.spring.dto.AssignmentDTO;
import com.spring.dto.ClassroomDTO;
import com.spring.dto.EnrollmentDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.AssignmentEntity;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.entity.SubmissionEntity;
import com.spring.entity.UserEntity;
import com.spring.mapper.AssignmentMapper;
import com.spring.mapper.ClassroomMapper;
import com.spring.mapper.EnrollmentMapper;
import com.spring.mapper.SubmissionMapper;
import com.spring.mapper.UserMapper;

public class IntegrationFlowTest {

    @Test
    public void testTeacherCreationAndClassroomSetupFlow() {
        // 1. Teacher Registration
        UserDTO teacherDTO = new UserDTO();
        teacherDTO.setId(101);
        teacherDTO.setName("Prof. Alan Turing");
        teacherDTO.setEmail("alan@computer.org");
        teacherDTO.setPassword("supersecret123");
        teacherDTO.setRole("TEACHER");

        UserEntity teacherEntity = UserMapper.toEntity(teacherDTO);
        assertEquals("alan@computer.org", teacherEntity.getEmail());
        assertEquals("TEACHER", teacherEntity.getRole());

        // 2. Classroom Creation
        ClassroomDTO classDTO = new ClassroomDTO();
        classDTO.setId(501);
        classDTO.setClassName("Computer Science 101");
        classDTO.setSection("Spring 2026");
        classDTO.setRoom("Lab 4");
        classDTO.setClassCode("CS101AB");
        classDTO.setTeacherId(teacherDTO.getId());
        classDTO.setTeacherName(teacherDTO.getName());
        classDTO.setIsArchived(false);

        ClassroomEntity classEntity = ClassroomMapper.toEntity(classDTO);
        assertNotNull("Classroom entity should not be null", classEntity);
        assertEquals("CS101AB", classEntity.getClassCode());
        assertEquals(Integer.valueOf(101), classEntity.getTeacher().getId());
    }

    @Test
    public void testStudentJoinClassAndAssignmentSubmissionFlow() {
        // 1. Student Registration
        UserDTO studentDTO = new UserDTO();
        studentDTO.setId(202);
        studentDTO.setName("Grace Hopper");
        studentDTO.setEmail("grace@navy.mil");
        studentDTO.setPassword("securepass456");
        studentDTO.setRole("STUDENT");

        // 2. Student Joins Class
        EnrollmentDTO enrollDTO = new EnrollmentDTO();
        enrollDTO.setId(701);
        enrollDTO.setClassroomId(501);
        enrollDTO.setClassName("Computer Science 101");
        enrollDTO.setStudentId(studentDTO.getId());
        enrollDTO.setStudentName(studentDTO.getName());
        enrollDTO.setJoinedAt(LocalDateTime.now());

        EnrollmentEntity enrollEntity = EnrollmentMapper.toEntity(enrollDTO);
        assertNotNull("Enrollment entity should not be null", enrollEntity);
        assertEquals(Integer.valueOf(501), enrollEntity.getClassroom().getId());
        assertEquals(Integer.valueOf(202), enrollEntity.getStudent().getId());

        // 3. Teacher posts assignment
        AssignmentDTO assignDTO = new AssignmentDTO();
        assignDTO.setId(801);
        assignDTO.setClassroomId(501);
        assignDTO.setTitle("Compiler Lab 1");
        assignDTO.setPoints(100);
        assignDTO.setStatus("POSTED");
        assignDTO.setLatePolicy("BLOCK_LATE");
        assignDTO.setDueDate(LocalDateTime.now().plusDays(7));

        AssignmentEntity assignEntity = AssignmentMapper.toEntity(assignDTO);
        assertEquals("Compiler Lab 1", assignEntity.getTitle());
        assertEquals(Integer.valueOf(100), assignEntity.getPoints());
        assertEquals("POSTED", assignEntity.getStatus());
        assertEquals("BLOCK_LATE", assignEntity.getLatePolicy());

        // 4. Student submits homework
        SubmissionDTO subDTO = new SubmissionDTO();
        subDTO.setId(901);
        subDTO.setAssignmentId(801);
        subDTO.setStudentId(202);
        subDTO.setStudentName("Grace Hopper");
        subDTO.setFileUrl("https://github.com/grace/compiler-lab");
        subDTO.setStatus("SUBMITTED");
        subDTO.setSubmittedAt(LocalDateTime.now());

        SubmissionEntity subEntity = SubmissionMapper.toEntity(subDTO);
        assertEquals("SUBMITTED", subEntity.getStatus());
        assertTrue(subEntity.getFileUrl().contains("github.com"));
    }
}
