package com.spring.repository;

import java.util.List;
import com.spring.entity.CommentEntity;

public interface CommentRepository {

    public Integer saveComment(CommentEntity entity);

    public List<CommentEntity> getAllComments();

    public CommentEntity getByCommentId(Integer id);

    public Integer updateComment(CommentEntity entity);

    public void deleteComment(Integer id);

    public List<CommentEntity> getCommentsByAnnouncementId(Integer announcementId);
}
