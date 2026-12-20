package app.routes;

import app.controllers.FarmController;
import app.controllers.PenController;
import app.controllers.SectionController;
import app.controllers.SowController;
import app.controllers.WeatherController;
import app.daos.FarmDAO;
import app.daos.PenDAO;
import app.daos.SectionDAO;
import app.daos.SowDAO;
import app.security.controllers.SecurityController;
import app.security.daos.SecurityDAO;
import app.security.enums.Role;
import app.services.WeatherService;
import io.javalin.apibuilder.EndpointGroup;
import io.javalin.http.Handler;
import jakarta.persistence.EntityManagerFactory;

import java.util.Map;

import static io.javalin.apibuilder.ApiBuilder.*;

public class Routes {
    private final FarmController farmController;
    private final SectionController sectionController;
    private final PenController penController;
    private final SowController sowController;
    private final WeatherController weatherController;
    private final SecurityController securityController;

    public Routes(EntityManagerFactory emf) {
        FarmDAO farmDAO = new FarmDAO(emf);
        farmController = new FarmController(farmDAO);
        sectionController = new SectionController(new SectionDAO(emf));
        penController = new PenController(new PenDAO(emf));
        sowController = new SowController(new SowDAO(emf));
        weatherController = new WeatherController(farmDAO, new WeatherService());
        securityController = new SecurityController(new SecurityDAO(emf));
    }

    public EndpointGroup getRoutes() {
        return () -> path("/api", () -> {
            get("/health", ctx -> ctx.json(Map.of("status", "ok")), Role.PUBLIC);
            path("/farms", farmRoutes());
            path("/sows", sowRoutes());
            path("/auth", authRoutes());
        });
    }

    private EndpointGroup farmRoutes() {
        return () -> {
            get(farmController::readAll, Role.VET);
            post(farmController::create, Role.OWNER);
            path("/{id}", () -> {
                get(farmController::read, Role.VET);
                put(farmController::update, Role.ADMIN);
                delete(farmController::delete, Role.OWNER);
                get("/weather", weatherController::getWeather, Role.VET);
                path("/sections", () -> {
                    get(sectionController::readAll, Role.VET);
                    post(sectionController::create, Role.ADMIN);
                    get("/{sectionId}/pens", penController::readAll, Role.VET);
                    get("/{sectionId}/pens/empty", penController::readEmpty, Role.VET);
                });
            });
        };
    }

    private EndpointGroup sowRoutes() {
        return () -> {
            get(sowController::readAll, Role.VET);
            post(sowController::create, Role.WORKER);
            path("/{earmark}", () -> {
                get(sowController::read, Role.VET);
                put(sowController::update, Role.WORKER);
                delete(sowController::delete, Role.ADMIN);
                put("/move", sowController::move, Role.WORKER);
            });
        };
    }

    private EndpointGroup authRoutes() {
        return () -> {
            post("/login", securityController::login, Role.PUBLIC);
        };
    }

    public Handler getAccessHandler() {
        return securityController::checkAccess;
    }
}