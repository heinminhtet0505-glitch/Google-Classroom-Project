package com.spring.service;

import java.util.List;
import com.spring.dto.CommentDTO;
import com.spring.dto.UserDTO;

public interface CommentService {

    public Integer saveComment(CommentDTO dto);

    public List<CommentDTO> getAllComments();

    public CommentDTO getByCommentId(Integer id);

    public Integer updateComment(CommentDTO dto);

    public void deleteComment(Integer id);

    public List<CommentDTO> getCommentsByAnnouncementId(Integer announcementId);

    public Integer addComment(Integer announcementId, String content, UserDTO user);

    public Integer deleteCommentAuthorized(Integer commentId, UserDTO user);
}
