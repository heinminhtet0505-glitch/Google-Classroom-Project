package com.spring.repository;

import java.util.List;
import com.spring.entity.ClassroomEntity;

public interface ClassroomRepository {

    public Integer saveClassroom(ClassroomEntity entity);

    public List<ClassroomEntity> getAllClassrooms();

    public ClassroomEntity getByClassroomId(Integer id);

    public Integer updateClassroom(ClassroomEntity entity);

    public void deleteClassroom(Integer id);

    public ClassroomEntity getByClassCode(String classCode);

    public List<ClassroomEntity> getClassroomsByTeacherId(Integer teacherId);
}
