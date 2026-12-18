
package app.controllers;

import app.config.HibernateConfig;
import app.daos.GameDAO;
import app.dtos.*;
import app.entities.Game;
import io.javalin.Javalin;
import jakarta.persistence.EntityManagerFactory;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static io.javalin.apibuilder.ApiBuilder.*;
import static io.restassured.RestAssured.given;

class GameControllerTest {

    private static Javalin app;
    private static EntityManagerFactory emf;
    private static GameDAO gameDAO;
    private static int gameId;

    @BeforeAll
    static void setUpAll() {


        emf = HibernateConfig.getEntityManagerFactoryForTest();

        gameDAO = new GameDAO(emf);
        GameController gameController = new GameController(gameDAO);


        Game game = new Game();
        game.setName("Test Game");
        game.setDeveloper("Test Developer");
        game.setDescription("Test Description");
        game.setDateReleased(LocalDate.of(2020, 1, 1));

        Game savedGame = gameDAO.create(game);
        gameId = savedGame.getId();

        app = Javalin.create(config -> {
            config.router.contextPath = "/api";

            config.routes.apiBuilder(() -> {
                path("/game", () -> {
                    get("", gameController::getAll);
                    get("/{id}", gameController::getById);
                });
            });
        }).start(7070);

        RestAssured.baseURI = "http://localhost:7070/api";
    }

    @AfterAll
    static void tearDownAll() {

        if (app != null) {
            app.stop();
        }

        HibernateConfig.shutdownTestEmf();
    }

    @Test
    @DisplayName("Test get all games")
    void getAllGames() {

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/game")
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Test get game by id")
    void getGameById() {

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/game/" + gameId)
                .then()
                .statusCode(200);
    }
}
