package com.spring.repository;

import java.util.Collection;
import java.util.List;
import com.spring.entity.MaterialEntity;

public interface MaterialRepository {
    Integer saveMaterial(MaterialEntity entity);
    List<MaterialEntity> getAllMaterials();
    MaterialEntity getByMaterialId(Integer id);
    Integer updateMaterial(MaterialEntity entity);
    void deleteMaterial(Integer id);
    List<MaterialEntity> getMaterialsByClassroomId(Integer classroomId);
    List<MaterialEntity> getMaterialsByClassroomIds(Collection<Integer> classroomIds);
}
