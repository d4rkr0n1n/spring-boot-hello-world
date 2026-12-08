package io.d4rkr0n1n.sample;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SampleController {

  // Missing when the app runs without a Maven build (e.g. straight from an IDE without build-info).
  private final BuildProperties buildProperties;

  public SampleController(ObjectProvider<BuildProperties> buildProperties) {
    this.buildProperties = buildProperties.getIfAvailable();
  }

  @GetMapping("hello")
  public String hello() {
    return "Hello World !!!";
  }

  @GetMapping("version")
  public Map<String, String> version() {
    Map<String, String> info = new LinkedHashMap<>();
    if (buildProperties == null) {
      info.put("version", "unknown");
      return info;
    }
    info.put("name", buildProperties.getName());
    info.put("version", buildProperties.getVersion());
    if (buildProperties.getTime() != null) {
      info.put("buildTime", buildProperties.getTime().toString());
    }
    return info;
  }

}
