package io.guestgraph.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.MapPropertySource;
import org.springframework.mock.env.MockEnvironment;

/**
 * Spec 008 task T009a: the defaults sit beneath everything a service sets, and Spring Boot finds
 * them on its own.
 */
class ServiceDefaultsTest {

  @Test
  @DisplayName("the defaults are in effect, the schema is the service's, and the service wins")
  void defaultsBeneathTheService() {
    MockEnvironment environment = new MockEnvironment();
    environment
        .getPropertySources()
        .addFirst(
            new MapPropertySource(
                "service", Map.of("service.schema", "probe", "spring.jpa.open-in-view", "true")));

    new ServiceDefaults().postProcessEnvironment(environment, null);

    assertThat(environment.getProperty("management.endpoints.web.exposure.include"))
        .isEqualTo("health");
    assertThat(environment.getProperty("spring.mvc.problemdetails.enabled")).isEqualTo("true");
    assertThat(environment.getProperty("spring.datasource.hikari.schema")).isEqualTo("probe");
    assertThat(environment.getProperty("spring.flyway.default-schema")).isEqualTo("probe");
    assertThat(environment.getProperty("service.max-request-bytes")).isEqualTo("1048576");
    assertThat(environment.getProperty("spring.jpa.open-in-view"))
        .as("a value the service sets wins over the defaults")
        .isEqualTo("true");
  }

  @Test
  @DisplayName("a booted application loads the defaults through spring.factories")
  void registeredWithSpringBoot() {
    SpringApplication application = new SpringApplication(Empty.class);
    application.setWebApplicationType(WebApplicationType.NONE);
    application.setBannerMode(Banner.Mode.OFF);
    application.setLogStartupInfo(false);
    try (ConfigurableApplicationContext context = application.run()) {
      assertThat(context.getEnvironment().getProperty("management.endpoints.web.exposure.include"))
          .as("Spring Boot found ServiceDefaults under the post-processor key it reads")
          .isEqualTo("health");
    }
  }

  @Configuration(proxyBeanMethods = false)
  static class Empty {}
}
