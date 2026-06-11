package markmixson.mcpdemo.controller;

import markmixson.mcpdemo.config.NoSecurityTestConfiguration;
import markmixson.mcpdemo.dto.GenerateRequest;
import markmixson.mcpdemo.service.DummyKeyToolService;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.CallResponseSpec;
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@WebMvcTest(LocalAiController.class)
@Import(NoSecurityTestConfiguration.class)
class LocalAiControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private ChatClient chatClient;

  @MockitoBean
  private DummyKeyToolService dummyKeyToolService;

  @Autowired
  private ObjectMapper objectMapper;

  @ParameterizedTest
  @MethodSource("provideMessagesAndResponses")
  void generate_shouldReturnContent_parameterized(String message, String expectedResponse) throws Exception {
    final var request = new GenerateRequest(message);
    final var promptSpec = Mockito.mock(ChatClientRequestSpec.class);
    final var responseSpec = Mockito.mock(CallResponseSpec.class);

    when(chatClient.prompt()).thenReturn(promptSpec);
    when(promptSpec.tools(Mockito.any())).thenReturn(promptSpec);
    when(promptSpec.user(anyString())).thenReturn(promptSpec);
    when(promptSpec.call()).thenReturn(responseSpec);
    when(responseSpec.content()).thenReturn(expectedResponse);

    mockMvc.perform(MockMvcRequestBuilders.post("/ai/generate")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)))
        .andExpect(MockMvcResultMatchers.status().isOk())
        .andExpect(MockMvcResultMatchers.content().string(expectedResponse));
  }

  private static Stream<Arguments> provideMessagesAndResponses() {
    return Stream.of(
        Arguments.of("Hello AI", "AI Response 1"),
        Arguments.of("What is the time?", "Time is 12:00"),
        Arguments.of("Test message", "Successful response"),
        Arguments.of("Special character !@#$", "Special response"));
  }
}
