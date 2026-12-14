package com.spring.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Set;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.BeforeClass;
import org.junit.Test;

import com.spring.dto.AssignmentDTO;
import com.spring.dto.ClassroomDTO;
import com.spring.dto.JoinClassDTO;
import com.spring.dto.LoginDTO;
import com.spring.dto.UserDTO;

public class ValidationTest {

    private static Validator validator;

    @BeforeClass
    public static void setUp() {
        ValidatorFactory factory = Validation.byDefaultProvider()
                .configure()
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    public void testUserValidation_ValidTeacher() {
        UserDTO user = new UserDTO();
        user.setName("Daw Ni Ni");
        user.setEmail("nini@school.com");
        user.setPassword("password123");
        user.setRole("TEACHER");

        Set<ConstraintViolation<UserDTO>> violations = validator.validate(user);
        assertTrue("Valid UserDTO should have no constraint violations", violations.isEmpty());
    }

    @Test
    public void testUserValidation_InvalidEmailAndPasswordTooShort() {
        UserDTO user = new UserDTO();
        user.setName("A");
        user.setEmail("invalid-email");
        user.setPassword("123"); // less than 6 chars
        user.setRole("");

        Set<ConstraintViolation<UserDTO>> violations = validator.validate(user);
        assertFalse("Invalid user must produce violations", violations.isEmpty());
        assertTrue(violations.size() >= 3);
    }

    @Test
    public void testLoginValidation_EmptyFields() {
        LoginDTO login = new LoginDTO();
        login.setEmail("");
        login.setPassword("");

        Set<ConstraintViolation<LoginDTO>> violations = validator.validate(login);
        assertFalse("Empty login should have violations", violations.isEmpty());
    }

    @Test
    public void testClassroomValidation_ValidClassroom() {
        ClassroomDTO classroom = new ClassroomDTO();
        classroom.setClassName("Web Development with Spring");
        classroom.setSection("Batch 23");

        Set<ConstraintViolation<ClassroomDTO>> violations = validator.validate(classroom);
        assertTrue("Valid classroom should pass validation", violations.isEmpty());
    }

    @Test
    public void testClassroomValidation_BlankClassName() {
        ClassroomDTO classroom = new ClassroomDTO();
        classroom.setClassName("");

        Set<ConstraintViolation<ClassroomDTO>> violations = validator.validate(classroom);
        assertFalse("Blank class name should fail validation", violations.isEmpty());
    }

    @Test
    public void testJoinClassValidation_ValidCode() {
        JoinClassDTO join = new JoinClassDTO();
        join.setClassCode("ABC1234");

        Set<ConstraintViolation<JoinClassDTO>> violations = validator.validate(join);
        assertTrue("Valid 7-character code should pass", violations.isEmpty());
    }

    @Test
    public void testAssignmentValidation_ValidAssignment() {
        AssignmentDTO assignment = new AssignmentDTO();
        assignment.setClassroomId(1);
        assignment.setTitle("Hibernate Mapping Task");
        assignment.setPoints(100);

        Set<ConstraintViolation<AssignmentDTO>> violations = validator.validate(assignment);
        assertTrue("Valid assignment should pass validation", violations.isEmpty());
    }
}
