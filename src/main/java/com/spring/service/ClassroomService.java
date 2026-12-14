package com.spring.service;

import java.util.List;
import com.spring.dto.ClassroomDTO;
import com.spring.dto.UserDTO;

public interface ClassroomService {

    public Integer saveClassroom(ClassroomDTO dto);

    public List<ClassroomDTO> getAllClassrooms();

    public ClassroomDTO getByClassroomId(Integer id);

    public Integer updateClassroom(ClassroomDTO dto);

    public void deleteClassroom(Integer id);

    public ClassroomDTO getByClassCode(String classCode);

    public List<ClassroomDTO> getClassroomsByTeacherId(Integer teacherId);

    public List<ClassroomDTO> getClassroomsForUser(UserDTO user);

    public boolean isTeacherOwner(Integer classroomId, Integer teacherId);

    public boolean hasUserAccess(Integer classroomId, UserDTO user);

    public ClassroomDTO updateOwnedClassroom(ClassroomDTO dto, Integer teacherId);
}
