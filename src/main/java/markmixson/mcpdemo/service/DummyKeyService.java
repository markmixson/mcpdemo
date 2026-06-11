package markmixson.mcpdemo.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class DummyKeyService {
  public static final String DESC = "Retrieves a dummy key value for the given key name";
  public static final String T_P_DESC = "The name of the key to retrieve";
  public static final String PREFIX = "dummy-value-for";

  public String getKey(final String keyName) {
    return "%s-%s-%s".formatted(PREFIX, keyName, UUID.randomUUID().toString());
  }
}
