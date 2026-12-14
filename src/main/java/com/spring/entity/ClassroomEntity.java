package com.spring.entity;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "classrooms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassroomEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "classroom_id")
    private Integer id;

    @Column(name = "class_code", length = 20, nullable = false, unique = true)
    private String classCode;

    @Column(name = "class_name", length = 100, nullable = false)
    private String className;

    @Column(name = "subject", length = 100)
    private String subject;

    @Column(name = "section", length = 100)
    private String section;

    @Column(name = "room", length = 50)
    private String room;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "theme_color", length = 30)
    private String themeColor;

    @Column(name = "is_archived")
    private Boolean isArchived;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private UserEntity teacher;
}
