package ru.netology.conditional_app;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.GenericContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ConditionalAppIntegrationTest {

    private static final String DEV_IMAGE = "devapp";   // имя вашего dev образа
    private static final String PROD_IMAGE = "prodapp"; // имя вашего prod образа

    private static GenericContainer<?> devApp;
    private static GenericContainer<?> prodApp;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @BeforeAll
    public static void setUp() {
        devApp = new GenericContainer<>(DEV_IMAGE)
                .withExposedPorts(8080);
        devApp.start();

        prodApp = new GenericContainer<>(PROD_IMAGE)
                .withExposedPorts(8081);
        prodApp.start();
    }

    @AfterAll
    public static void tearDown() {
        if (devApp != null) {
            devApp.stop();
        }
        if (prodApp != null) {
            prodApp.stop();
        }
    }

    @Test
    public void testDevProfile() {
        Integer mappedPort = devApp.getMappedPort(8080);
        String url = "http://localhost:" + mappedPort + "/profile";

        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        assertEquals("Current profile is dev", response.getBody());
    }

    @Test
    public void testProdProfile() {
        Integer mappedPort = prodApp.getMappedPort(8081);
        String url = "http://localhost:" + mappedPort + "/profile";

        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        assertEquals("Current profile is production", response.getBody());
    }
}