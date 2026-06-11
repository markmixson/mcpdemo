package markmixson.mcpdemo;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import lombok.Generated;

/**
 * Base spring boot class.
 */
@SpringBootApplication
public class McpdemoApplication {

  @Generated
  public static void main(final String[] args) {
    SpringApplication.run(McpdemoApplication.class, args);
  }

  @Bean
  public ChatClient chatClient(final ChatClient.Builder builder) {
    return builder.build();
  }
}
