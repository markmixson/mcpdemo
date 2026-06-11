package markmixson.mcpdemo.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DummyKeyMcpToolServiceTest {

  private DummyKeyMcpToolService dummyKeyMcpToolService;

  @BeforeEach
  void setup() {
    final var dummyKeyService = new DummyKeyService();
    this.dummyKeyMcpToolService = new DummyKeyMcpToolService(dummyKeyService);
  }

  @ParameterizedTest
  @ValueSource(strings = {"meh", "", "918374918374"})
  void testDummyKeyMcpToolService(final String keyName) {
    assertThat(dummyKeyMcpToolService.getKey(keyName))
        .contains("%s-%s".formatted(DummyKeyService.PREFIX, keyName));
  }

  @Test
  void testDummyKeyMcpToolService_null() {
    assertThat(dummyKeyMcpToolService.getKey(null))
        .contains("%s-".formatted(DummyKeyService.PREFIX));
  }
}
