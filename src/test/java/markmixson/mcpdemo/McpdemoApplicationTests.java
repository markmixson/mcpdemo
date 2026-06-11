package markmixson.mcpdemo;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import markmixson.mcpdemo.dto.GenerateRequest;
import markmixson.mcpdemo.service.DummyKeyService;
import dasniko.testcontainers.keycloak.KeycloakContainer;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Testcontainers
@EnabledIfEnvironmentVariable(named = McpdemoApplicationTests.HAVE_MODEL_ENV, matches = ".+")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "MCPDEMO_JWT_REALM=test"
})
@AutoConfigureTestRestTemplate
@Slf4j
@Getter
class McpdemoApplicationTests {
  public static final String HAVE_MODEL_ENV = "MCPDEMO_HAVE_MODEL";

  @Container
  @SuppressWarnings("resource")
  static KeycloakContainer keycloak = new KeycloakContainer("quay.io/keycloak/keycloak:26.6")
      .withAdminUsername("admin")
      .withAdminPassword("admin")
      .withRealmImportFile("/test-realm.json");

  @DynamicPropertySource
  static void registerKeycloakProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> keycloak.getAuthServerUrl());
  }

  @Autowired
  private TestRestTemplate restTemplate;

  @Test
  void contextLoads() {
  }

  @Test
  void testGenerate() throws Exception {
    final var uuid = java.util.UUID.randomUUID().toString();
    final var request = new GenerateRequest(
        "can you please call the local dummy key tool service with keyName " + uuid);
    final var response = getResponse(request);

    log.atInfo().log("Response: {}", response);
    assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody()).contains("%s-%s".formatted(DummyKeyService.PREFIX, uuid));
  }

  private ResponseEntity<String> getResponse(final GenerateRequest request) {
    final var token = TestKeyCloakTokenGenerator.generate(keycloak.getAuthServerUrl(), getRestTemplate());
    final var headers = new HttpHeaders();
    headers.setBearerAuth(token);
    final var entity = new HttpEntity<GenerateRequest>(request, headers);
    return getRestTemplate().exchange(
        "/ai/generate",
        HttpMethod.POST,
        entity,
        String.class);
  }
}
