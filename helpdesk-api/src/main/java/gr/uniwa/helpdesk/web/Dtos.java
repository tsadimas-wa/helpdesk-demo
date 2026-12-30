package gr.uniwa.helpdesk.web;

import gr.uniwa.helpdesk.domain.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.CodePointLength;
import org.springframework.data.domain.Page;

import java.time.Instant;
import java.util.List;
import java.util.function.Function;

/**
 * Τα DTOs είναι records: αμετάβλητα, χωρίς setters, με equals/hashCode/toString έτοιμα.
 * Ορίζουν το "συμβόλαιο" του API, ανεξάρτητα από το πώς αποθηκεύονται τα δεδομένα.
 */
final class Dtos {
    private Dtos() { }
}

record CreateTicketRequest(
        @NotNull @CodePointLength(min = 5, max = 120) String title,
        @NotNull @CodePointLength(min = 10, max = 5000) String description,
        @NotNull Priority priority) {

    /** FR-10: τα κενά στην αρχή και στο τέλος αφαιρούνται ΠΡΙΝ από τον έλεγχο του μήκους. */
    CreateTicketRequest {
        title = title == null ? null : title.strip();
        description = description == null ? null : description.strip();
    }
}

record ResolveRequest(@NotBlank @CodePointLength(max = 5000) String comment) { }

record CommentRequest(
        @NotBlank @CodePointLength(max = 5000) String body,
        @NotNull Visibility visibility) { }

record UserRef(Long id, String displayName) {
    static UserRef of(AppUser u) {
        return u == null ? null : new UserRef(u.getId(), u.getDisplayName());
    }
}

record TicketResponse(
        String number, String title, String description, Priority priority, TicketStatus status,
        UserRef customer, UserRef assignee, Instant createdAt, Instant updatedAt, long version) {

    static TicketResponse from(Ticket t) {
        return new TicketResponse(t.getNumber(), t.getTitle(), t.getDescription(), t.getPriority(),
                t.getStatus(), UserRef.of(t.getCustomer()), UserRef.of(t.getAssignee()),
                t.getCreatedAt(), t.getUpdatedAt(), t.getVersion());
    }
}

record CommentResponse(Long id, UserRef author, String body, Visibility visibility, Instant createdAt) {
    static CommentResponse from(Comment c) {
        return new CommentResponse(c.getId(), UserRef.of(c.getAuthor()), c.getBody(),
                c.getVisibility(), c.getCreatedAt());
    }
}

/** Δικό μας σχήμα σελιδοποίησης: δεν "δένουμε" το API με την εσωτερική μορφή του Spring Data Page. */
record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {
    static <E, T> PageResponse<T> of(Page<E> page, Function<E, T> mapper) {
        return new PageResponse<>(page.map(mapper).getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}

record LoginRequest(@NotBlank String username, @NotBlank String password) { }

record TokenResponse(String accessToken, String tokenType, long expiresIn) { }
