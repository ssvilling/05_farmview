package app.security.enums;

import io.javalin.security.RouteRole;

public enum Role implements RouteRole {
    OWNER (5),
    ADMIN (4),
    WORKER(3),
    VET(2),
    PUBLIC(1);

    private final int rank;

    Role(int rank) {
        this.rank = rank;
    }

    public boolean isAtLeast(Role role) {
        return (this.rank >= role.rank);
    }
}
