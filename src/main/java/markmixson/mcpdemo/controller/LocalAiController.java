package markmixson.mcpdemo.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import markmixson.mcpdemo.dto.GenerateRequest;
import markmixson.mcpdemo.service.DummyKeyToolService;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Controller that calls a remote LLM with a local {@link DummyKeyMcpToolService} tool.
 */
@RestController
@Getter
@RequiredArgsConstructor
public class LocalAiController {

  private final ChatClient chatClient;
  private final DummyKeyToolService dummyKeyToolService;

  @PostMapping("/ai/generate")
  public String generate(@RequestBody final GenerateRequest request) {
    return getChatClient()
        .prompt()
        .tools(getDummyKeyToolService())
        .user(request.message())
        .call()
        .content();
  }
}
