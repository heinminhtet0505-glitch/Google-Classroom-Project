package com.spring.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.validation.Validation;
import javax.validation.Validator;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.Test;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;
import com.spring.config.FileStorageHelper;
import com.spring.config.UrlUtils;
import com.spring.controller.FileController;
import com.spring.controller.GlobalExceptionHandler;
import com.spring.dto.GradeDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.AssignmentEntity;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.entity.GradeEntity;
import com.spring.entity.SubmissionEntity;
import com.spring.mapper.AssignmentMapper;
import com.spring.mapper.ClassroomMapper;
import com.spring.mapper.CommentMapper;
import com.spring.mapper.EnrollmentMapper;
import com.spring.mapper.GradeMapper;
import com.spring.mapper.MaterialMapper;
import com.spring.mapper.NotificationMapper;
import com.spring.mapper.SubmissionMapper;
import com.spring.mapper.UserMapper;
import com.spring.repository.AssignmentRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.EnrollmentRepository;
import com.spring.repository.GradeRepository;
import com.spring.repository.SubmissionRepository;
import com.spring.service.AnnouncementServiceImpl;
import com.spring.service.AssignmentServiceImpl;
import com.spring.service.ClassroomServiceImpl;
import com.spring.service.CommentServiceImpl;
import com.spring.service.EnrollmentServiceImpl;
import com.spring.service.GradeServiceImpl;
import com.spring.service.MaterialServiceImpl;
import com.spring.service.NotificationService;
import com.spring.service.NotificationServiceImpl;
import com.spring.service.SubmissionServiceImpl;
import com.spring.service.UserServiceImpl;

public class ServiceAndExceptionTest {

    @Test
    public void testMappersReturnEmptyListsOnNull() {
        assertTrue(AssignmentMapper.toDTOList(null).isEmpty());
        assertTrue(ClassroomMapper.toDTOList(null).isEmpty());
        assertTrue(CommentMapper.toDTOList(null).isEmpty());
        assertTrue(EnrollmentMapper.toDTOList(null).isEmpty());
        assertTrue(GradeMapper.toDTOList(null).isEmpty());
        assertTrue(MaterialMapper.toDTOList(null).isEmpty());
        assertTrue(NotificationMapper.toDTOList(null).isEmpty());
        assertTrue(SubmissionMapper.toDTOList(null).isEmpty());
        assertTrue(UserMapper.toDTOList(null).isEmpty());
    }

    @Test
    public void testUrlUtilsNormalize() {
        assertNull(UrlUtils.normalizeUrl(null));
        assertNull(UrlUtils.normalizeUrl("   "));
        assertEquals("https://example.com/file", UrlUtils.normalizeUrl("example.com/file"));
        assertEquals("https://example.com", UrlUtils.normalizeUrl("https://example.com"));
        assertEquals("/files/test.pdf", UrlUtils.normalizeUrl("/files/test.pdf"));
    }

    @Test
    public void testGlobalExceptionHandlerHandlesNullMessages() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        Model model = new ConcurrentModel();

        assertEquals("error", handler.handleGeneralException(new RuntimeException((String) null), model));
        assertNotNull(model.getAttribute("errorMessage"));

        model = new ConcurrentModel();
        assertEquals("error", handler.handleIllegalArgument(new IllegalArgumentException((String) null), model));
        assertNotNull(model.getAttribute("errorMessage"));

        model = new ConcurrentModel();
        assertEquals("error", handler.handleIllegalState(new IllegalStateException((String) null), model));
        assertNotNull(model.getAttribute("errorMessage"));

        assertEquals("redirect:/access-denied", handler.handleSecurityException(new SecurityException("Denied")));
    }

    @Test
    public void testAllDatabaseServiceMethodsHaveTransactional() {
        List<Class<?>> serviceClasses = Arrays.asList(
                AnnouncementServiceImpl.class,
                AssignmentServiceImpl.class,
                ClassroomServiceImpl.class,
                CommentServiceImpl.class,
                EnrollmentServiceImpl.class,
                GradeServiceImpl.class,
                MaterialServiceImpl.class,
                NotificationServiceImpl.class,
                SubmissionServiceImpl.class,
                UserServiceImpl.class);

        for (Class<?> clazz : serviceClasses) {
            for (Method m : clazz.getDeclaredMethods()) {
                if (Modifier.isPublic(m.getModifiers()) && !m.isSynthetic()) {
                    if ("isPastDue".equals(m.getName()) || "isLateBlocked".equals(m.getName())) {
                        continue;
                    }
                    assertTrue(
                            "Missing @Transactional on " + clazz.getSimpleName() + "." + m.getName(),
                            m.isAnnotationPresent(Transactional.class));
                }
            }
        }
    }

    @Test
    public void testSubmissionServiceEnforcesDraftLateAndGradedLocks() {
        AssignmentEntity draftAssign = new AssignmentEntity();
        draftAssign.setId(1);
        draftAssign.setStatus("DRAFT");
        ClassroomEntity classroom = new ClassroomEntity();
        classroom.setId(10);
        draftAssign.setClassroom(classroom);

        AssignmentEntity lateBlockedAssign = new AssignmentEntity();
        lateBlockedAssign.setId(2);
        lateBlockedAssign.setStatus("POSTED");
        lateBlockedAssign.setLatePolicy("BLOCK_LATE");
        lateBlockedAssign.setDueDate(LocalDateTime.now().minusHours(2));
        lateBlockedAssign.setClassroom(classroom);

        AssignmentEntity gradedAssign = new AssignmentEntity();
        gradedAssign.setId(3);
        gradedAssign.setStatus("POSTED");
        gradedAssign.setLatePolicy("ALLOW_LATE");
        gradedAssign.setDueDate(LocalDateTime.now().plusDays(2));
        gradedAssign.setClassroom(classroom);

        AssignmentRepository assignRepo = (AssignmentRepository) Proxy.newProxyInstance(
                AssignmentRepository.class.getClassLoader(),
                new Class<?>[]{AssignmentRepository.class},
                (p, m, a) -> {
                    if ("getByAssignmentId".equals(m.getName())) {
                        if (Integer.valueOf(1).equals(a[0])) return draftAssign;
                        if (Integer.valueOf(2).equals(a[0])) return lateBlockedAssign;
                        return gradedAssign;
                    }
                    return null;
                });

        EnrollmentRepository enrollRepo = (EnrollmentRepository) Proxy.newProxyInstance(
                EnrollmentRepository.class.getClassLoader(),
                new Class<?>[]{EnrollmentRepository.class},
                (p, m, a) -> new EnrollmentEntity());

        SubmissionRepository subRepo = (SubmissionRepository) Proxy.newProxyInstance(
                SubmissionRepository.class.getClassLoader(),
                new Class<?>[]{SubmissionRepository.class},
                (p, m, a) -> {
                    if ("getByAssignmentAndStudent".equals(m.getName()) && Integer.valueOf(3).equals(a[0])) {
                        SubmissionEntity se = new SubmissionEntity();
                        se.setId(99);
                        return se;
                    }
                    return null;
                });

        GradeRepository gradeRepo = (GradeRepository) Proxy.newProxyInstance(
                GradeRepository.class.getClassLoader(),
                new Class<?>[]{GradeRepository.class},
                (p, m, a) -> Integer.valueOf(99).equals(a[0]) ? new GradeEntity() : null);

        ClassroomRepository classRepo = (ClassroomRepository) Proxy.newProxyInstance(
                ClassroomRepository.class.getClassLoader(),
                new Class<?>[]{ClassroomRepository.class},
                (p, m, a) -> classroom);

        NotificationService notiService = (NotificationService) Proxy.newProxyInstance(
                NotificationService.class.getClassLoader(),
                new Class<?>[]{NotificationService.class},
                (p, m, a) -> null);

        SubmissionServiceImpl service = new SubmissionServiceImpl(
                subRepo, assignRepo, gradeRepo, enrollRepo, classRepo, notiService);

        UserDTO student = new UserDTO();
        student.setId(201);
        student.setName("Student");
        student.setRole("STUDENT");

        SubmissionDTO dto = new SubmissionDTO();
        dto.setAssignmentId(1);
        dto.setNotes("My answer");
        try {
            service.submitWork(dto, student);
            fail("Draft assignment submission must be blocked");
        } catch (SecurityException expected) {
            assertFalse(expected.getMessage().isEmpty());
        }

        dto.setAssignmentId(2);
        try {
            service.submitWork(dto, student);
            fail("Late blocked assignment must be rejected");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("deadline"));
        }

        dto.setAssignmentId(3);
        try {
            service.submitWork(dto, student);
            fail("Graded submission resubmission must be rejected");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("graded"));
        }
    }

    @Test
    public void testFileUploadAndDownloadEndToEnd() throws Exception {
        Path tempUploadRoot = java.nio.file.Paths.get("target", "test-uploads").toAbsolutePath().normalize();
        System.setProperty("goodclassroom.upload.dir", tempUploadRoot.toString());
        byte[] content = "Hello Good Classroom PDF".getBytes(StandardCharsets.UTF_8);
        MultipartFile validPdf = (MultipartFile) Proxy.newProxyInstance(
                MultipartFile.class.getClassLoader(),
                new Class<?>[]{MultipartFile.class},
                (p, m, a) -> {
                    switch (m.getName()) {
                        case "isEmpty": return false;
                        case "getSize": return (long) content.length;
                        case "getOriginalFilename": return "lecture notes.pdf";
                        case "getInputStream": return new ByteArrayInputStream(content);
                        default: return null;
                    }
                });

        String storedUrl = FileStorageHelper.storeFile(validPdf, "/OJT-23SpringMVCHibernate");
        assertNotNull(storedUrl);
        assertTrue(storedUrl.startsWith("/OJT-23SpringMVCHibernate/files/"));
        String storedFilename = storedUrl.substring(storedUrl.lastIndexOf('/') + 1);
        Path resolved = FileStorageHelper.resolveFile(storedFilename);
        assertNotNull(resolved);
        assertTrue(Files.exists(resolved));

        try {
            FileController fileController = new FileController();

            ResponseEntity<Resource> inlineResp = fileController.serveFile(storedFilename, false);
            assertEquals(HttpStatus.OK, inlineResp.getStatusCode());
            assertTrue(inlineResp.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).startsWith("inline;"));

            ResponseEntity<Resource> dlResp = fileController.serveFile(storedFilename, true);
            assertEquals(HttpStatus.OK, dlResp.getStatusCode());
            assertTrue(dlResp.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).startsWith("attachment;"));
            try (InputStream in = dlResp.getBody().getInputStream()) {
                assertEquals("Hello Good Classroom PDF", new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }

            assertNull(FileStorageHelper.resolveFile("../etc/passwd"));
            assertEquals(HttpStatus.NOT_FOUND, fileController.serveFile("missing_file.pdf", false).getStatusCode());
        } finally {
            Files.deleteIfExists(resolved);
            System.clearProperty("goodclassroom.upload.dir");
        }

        MultipartFile blockedExe = (MultipartFile) Proxy.newProxyInstance(
                MultipartFile.class.getClassLoader(),
                new Class<?>[]{MultipartFile.class},
                (p, m, a) -> {
                    switch (m.getName()) {
                        case "isEmpty": return false;
                        case "getSize": return 10L;
                        case "getOriginalFilename": return "malware.exe";
                        default: return null;
                    }
                });
        try {
            FileStorageHelper.storeFile(blockedExe, "");
            fail("Disallowed executable extension must be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Unsupported file type"));
        }
    }

    @Test
    public void testGradeDtoValidation() {
        Validator validator = Validation.byDefaultProvider()
                .configure()
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory()
                .getValidator();

        GradeDTO invalid = new GradeDTO();
        invalid.setScore(new BigDecimal("-5"));
        assertFalse(validator.validate(invalid).isEmpty());

        GradeDTO valid = new GradeDTO();
        valid.setSubmissionId(1);
        valid.setScore(new BigDecimal("95"));
        assertTrue(validator.validate(valid).isEmpty());
    }
}
