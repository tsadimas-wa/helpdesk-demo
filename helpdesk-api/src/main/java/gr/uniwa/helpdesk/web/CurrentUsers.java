package gr.uniwa.helpdesk.web;

import gr.uniwa.helpdesk.domain.Role;
import gr.uniwa.helpdesk.service.CurrentUser;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

/** Μετατρέπει το JWT (θέμα του web/security) σε CurrentUser (αυτό που καταλαβαίνει το service). */
final class CurrentUsers {
    private CurrentUsers() { }

    static CurrentUser from(Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        Number uid = jwt.getClaim("uid");
        return new CurrentUser(uid.longValue(), jwt.getSubject(), Role.valueOf(roles.getFirst()));
    }
}
