package markmixson.mcpdemo.config;

import lombok.Getter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * JWT Configuration for decoding.  Assumes there's a keycloak server with an appropriate realm.
 */
@Getter
@Configuration
public class JwtConfig {
  @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
  private String issuerUri;

  @Value("${MCPDEMO_JWT_REALM}")
  private String realm;

  @Bean
  public JwtDecoder jwtDecoder() {
    return NimbusJwtDecoder.withIssuerLocation(getIssuerUri() + "/realms/" + getRealm()).build();
  }
}
