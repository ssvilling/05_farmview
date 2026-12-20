package app.security.controllers;

import app.exceptions.ApiException;
import app.security.daos.SecurityDAO;
import app.security.dtos.SecurityDTO;
import app.security.enums.Role;
import app.utils.Utils;
import dk.bugelhartmann.TokenSecurity;
import dk.bugelhartmann.UserDTO;
import io.javalin.http.Context;
import io.javalin.http.HandlerType;
import io.javalin.security.RouteRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Set;

public class SecurityController {
    private static final Logger logger = LoggerFactory.getLogger(SecurityController.class);
    private final SecurityDAO securityDAO;

    public SecurityController(SecurityDAO securityDAO) {
        this.securityDAO = securityDAO;
    }

    public void login(Context ctx) {
        SecurityDTO dto = ctx.bodyValidator(SecurityDTO.class)
                .check(d -> d.getUsername() != null, "Username cannot be null")
                .check(d -> d.getPassword() != null, "Password cannot be null")
                .get();
        UserDTO valid = securityDAO.getVerifiedUser(dto.getUsername(), dto.getPassword());

        String issuer = Utils.getPropertyValue("ISSUER", "config.properties");
        String expire = Utils.getPropertyValue("TOKEN_EXPIRE_TIME", "config.properties");
        String secret = Utils.getPropertyValue("SECRET_KEY", "config.properties");

        try {
            String token = new TokenSecurity().createToken(valid, issuer, expire, secret);
            ctx.json(Map.of("token", token, "username", valid.getUsername()));
        } catch (Exception e) {
            throw new ApiException(500, "Could not create token");
        }
    }

    public void checkAccess(Context ctx) {
        if (ctx.method() == HandlerType.OPTIONS) return;

        Set<RouteRole> allowed = ctx.routeRoles();
        if (allowed.isEmpty()) throw new ApiException(401, "This route has no role");
        Role required = (Role) allowed.iterator().next();
        if (required == Role.PUBLIC) return;

        String header = ctx.header("Authorization");
        if (header == null || !header.startsWith("Bearer ")) throw new ApiException(401, "Missing token");
        String token = header.substring(7);

        try {
            TokenSecurity ts = new TokenSecurity();
            String secret = Utils.getPropertyValue("SECRET_KEY", "config.properties");
            if (!ts.tokenIsValid(token, secret) || !ts.tokenNotExpired(token)) {
                throw new ApiException(401, "Invalid or expired token");
            }
            UserDTO user = ts.getUserWithRolesFromToken(token);
            Role userRole = Role.valueOf(user.getRoles().iterator().next());
            if (!userRole.isAtLeast(required)) throw new ApiException(403, "Your role is not allowed here");
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(401, "Invalid token");
        }
    }
}