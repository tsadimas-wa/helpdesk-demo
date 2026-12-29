package gr.uniwa.helpdesk.web;

import gr.uniwa.helpdesk.domain.Comment;
import gr.uniwa.helpdesk.domain.Ticket;
import gr.uniwa.helpdesk.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
class TicketController {

    private final TicketService service;

    TicketController(TicketService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest req,
                                          @AuthenticationPrincipal Jwt jwt,
                                          UriComponentsBuilder uri) {
        Ticket t = service.create(req.title(), req.description(), req.priority(), CurrentUsers.from(jwt));
        var location = uri.path("/api/tickets/{number}").build(t.getNumber());
        return ResponseEntity.created(location).body(TicketResponse.from(t));   // 201 + Location
    }

    @GetMapping
    PageResponse<TicketResponse> list(@AuthenticationPrincipal Jwt jwt,
                                      @PageableDefault(size = 20, sort = "createdAt",
                                              direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.of(service.list(CurrentUsers.from(jwt), pageable), TicketResponse::from);
    }

    @GetMapping("/{number}")
    TicketResponse get(@PathVariable String number, @AuthenticationPrincipal Jwt jwt) {
        return TicketResponse.from(service.get(number, CurrentUsers.from(jwt)));
    }

    // Οι μεταβάσεις κατάστασης είναι actions (POST), όχι PATCH στο status (ADR-015).
    @PostMapping("/{number}/claim")
    TicketResponse claim(@PathVariable String number, @AuthenticationPrincipal Jwt jwt) {
        return TicketResponse.from(service.claim(number, CurrentUsers.from(jwt)));
    }

    @PostMapping("/{number}/resolve")
    TicketResponse resolve(@PathVariable String number, @Valid @RequestBody ResolveRequest req,
                           @AuthenticationPrincipal Jwt jwt) {
        return TicketResponse.from(service.resolve(number, req.comment(), CurrentUsers.from(jwt)));
    }

    @PostMapping("/{number}/confirm")
    TicketResponse confirm(@PathVariable String number, @AuthenticationPrincipal Jwt jwt) {
        return TicketResponse.from(service.confirm(number, CurrentUsers.from(jwt)));
    }

    @GetMapping("/{number}/comments")
    List<CommentResponse> comments(@PathVariable String number, @AuthenticationPrincipal Jwt jwt) {
        return service.comments(number, CurrentUsers.from(jwt)).stream().map(CommentResponse::from).toList();
    }

    @PostMapping("/{number}/comments")
    ResponseEntity<CommentResponse> addComment(@PathVariable String number, @Valid @RequestBody CommentRequest req,
                                               @AuthenticationPrincipal Jwt jwt) {
        Comment c = service.addComment(number, req.body(), req.visibility(), CurrentUsers.from(jwt));
        return ResponseEntity.status(201).body(CommentResponse.from(c));
    }
}
