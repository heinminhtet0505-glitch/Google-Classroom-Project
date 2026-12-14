package com.spring.service;

import java.util.Collection;
import java.util.List;
import com.spring.dto.MaterialDTO;
import com.spring.dto.UserDTO;

public interface MaterialService {

    public Integer saveMaterial(MaterialDTO dto);

    public List<MaterialDTO> getAllMaterials();

    public MaterialDTO getByMaterialId(Integer id);

    public Integer updateMaterial(MaterialDTO dto);

    public void deleteMaterial(Integer id);

    public List<MaterialDTO> getMaterialsByClassroomId(Integer classroomId);

    public List<MaterialDTO> getMaterialsByClassroomIds(Collection<Integer> classroomIds);

    public List<MaterialDTO> getMaterialsForUser(UserDTO user, Integer classroomId);

    public Integer createMaterialForTeacher(MaterialDTO dto, UserDTO teacher);

    public void updateMaterialForTeacher(MaterialDTO dto, UserDTO teacher);

    public Integer deleteMaterialForTeacher(Integer materialId, UserDTO teacher);
}
