package com.spring.repository;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import com.spring.entity.MaterialEntity;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Repository
public class MaterialRepositoryImpl implements MaterialRepository {

    private final SessionFactory factory;

    public Session getSession() {
        return factory.getCurrentSession();
    }

    @Override
    public Integer saveMaterial(MaterialEntity entity) {
        return (Integer) getSession().save(entity);
    }

    @Override
    public List<MaterialEntity> getAllMaterials() {
        return getSession().createQuery("from MaterialEntity order by uploadedAt desc", MaterialEntity.class).getResultList();
    }

    @Override
    public MaterialEntity getByMaterialId(Integer id) {
        if (id == null) {
            return null;
        }
        return getSession().get(MaterialEntity.class, id);
    }

    @Override
    public Integer updateMaterial(MaterialEntity entity) {
        MaterialEntity updatedEntity = (MaterialEntity) getSession().merge(entity);
        return updatedEntity.getId();
    }

    @Override
    public void deleteMaterial(Integer id) {
        if (id == null) {
            return;
        }
        MaterialEntity entity = getSession().get(MaterialEntity.class, id);
        if (entity != null) {
            getSession().delete(entity);
        }
    }

    @Override
    public List<MaterialEntity> getMaterialsByClassroomId(Integer classroomId) {
        if (classroomId == null) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from MaterialEntity where classroom.id = :classroomId order by uploadedAt desc", MaterialEntity.class)
                .setParameter("classroomId", classroomId)
                .getResultList();
    }

    @Override
    public List<MaterialEntity> getMaterialsByClassroomIds(Collection<Integer> classroomIds) {
        if (classroomIds == null || classroomIds.isEmpty()) {
            return Collections.emptyList();
        }
        return getSession().createQuery("from MaterialEntity where classroom.id in (:classroomIds) order by uploadedAt desc", MaterialEntity.class)
                .setParameterList("classroomIds", classroomIds)
                .getResultList();
    }
}
