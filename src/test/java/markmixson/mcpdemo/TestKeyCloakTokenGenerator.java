package markmixson.mcpdemo;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@EnabledIfEnvironmentVariable(named = TestKeyCloakTokenGenerator.KEYCLOAK_URL_ENV, matches = ".+")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "MCPDEMO_JWT_REALM=test"
})
@AutoConfigureTestRestTemplate
@Slf4j
@Getter
public class TestKeyCloakTokenGenerator {

  public static final String KEYCLOAK_URL_ENV = "MCPDEMO_KEYCLOAK_TEST_URL";
  private static final ParameterizedTypeReference<Map<String, String>> MAP_REFERENCE = new ParameterizedTypeReference<Map<String, String>>() {

  };

  @Autowired
  private TestRestTemplate restTemplate;

  @DynamicPropertySource
  static void registerKeycloakProperties(DynamicPropertyRegistry registry) {
    final var url = System.getenv(KEYCLOAK_URL_ENV);
    registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> url);
  }

  @Test
  void testTokenGenerate() {
    final var url = System.getenv(KEYCLOAK_URL_ENV);
    final var token = TestKeyCloakTokenGenerator.generate(url, getRestTemplate());
    log.atInfo().log("token from url {}: {}", url, token);
    assertNotNull(token);
  }

  public static String generate(final String url, final TestRestTemplate restTemplate) {
    final var tokenUrl = url + "/realms/test/protocol/openid-connect/token";
    final var headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
    final var request = new HttpEntity<>(getParams(), headers);
    final var response = restTemplate.exchange(tokenUrl, HttpMethod.POST, request, MAP_REFERENCE);
    if (response.getStatusCode().is2xxSuccessful()
        && response.getBody() != null) {
      return response.getBody().get("access_token");
    } else {
      throw new RuntimeException("Failed to get token from Keycloak: " + response.getBody());
    }
  }

  private static MultiValueMap<String, String> getParams() {
    final var params = new LinkedMultiValueMap<String, String>();
    params.add("grant_type", "password");
    params.add("username", "testuser");
    params.add("password", "password");
    params.add("client_id", "test-client");
    return params;
  }
}
