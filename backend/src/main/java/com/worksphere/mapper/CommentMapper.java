package com.worksphere.mapper;

import com.worksphere.dto.response.CommentResponse;
import com.worksphere.entity.Comment;
import org.springframework.stereotype.Component;

/**
 * Maps {@link Comment} entities to {@link CommentResponse} DTOs.
 */
@Component
public class CommentMapper {

    public CommentResponse toResponse(Comment comment) {
        if (comment == null) {
            return null;
        }
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setCommentText(comment.getCommentText());
        response.setCreatedAt(comment.getCreatedAt());
        response.setUpdatedAt(comment.getUpdatedAt());

        if (comment.getTask() != null) {
            response.setTaskId(comment.getTask().getId());
        }
        if (comment.getUser() != null) {
            response.setAuthor(new CommentResponse.AuthorSummary(
                    comment.getUser().getId(),
                    comment.getUser().getFullName()
            ));
        }
        return response;
    }
}
