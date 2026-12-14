package com.spring.repository;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.StudentEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class StudentRepositoryImpl implements StudentRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer saveStudent(StudentEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public List<StudentEntity> getAllStudents() {
        return getSession().createQuery("from StudentEntity", StudentEntity.class).getResultList();
    }

    @Override
    public StudentEntity getByStudentId(Integer id) {
        if (id == null) {
            return null;
        }
        return getSession().get(StudentEntity.class, id);
    }

    @Override
    public Integer updateStudent(StudentEntity entity) {
        StudentEntity updatedEntity = (StudentEntity) getSession().merge(entity);
        return updatedEntity.getId();
    }

    @Override
    public void deleteStudent(Integer id) {
        if (id == null) {
            return;
        }
        StudentEntity entity = getSession().get(StudentEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }
}
