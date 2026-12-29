package gr.uniwa.helpdesk.persistence;

import gr.uniwa.helpdesk.domain.Comment;
import gr.uniwa.helpdesk.domain.Visibility;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @EntityGraph(attributePaths = "author")
    List<Comment> findByTicketIdAndVisibilityInOrderByCreatedAt(Long ticketId, Collection<Visibility> visibilities);
}
