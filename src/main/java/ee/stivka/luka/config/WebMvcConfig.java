package ee.stivka.luka.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
  private static final List<String> ORIGINAL = List.of(
    "http://localhost:3000",
    "https://haveyouseenluka.com",
    "https://www.haveyouseenluka.com",
    "https://luka-api-production.up.railway.app"
  );

  private final List<String> sharedOrigins = new ArrayList<>(ORIGINAL);

  public WebMvcConfig(@Value("${ANGEL_ORIGINS:}") String angelOrigins) {
    for (String origin : angelOrigins.split(",")) {
      String value = origin.trim();
      if (value.matches("https://[a-zA-Z0-9.-]+")) sharedOrigins.add(value);
    }
  }

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    // Match specific paths first. Angel needs no access to admin endpoints.
    allow(registry, "/api/guestbook", sharedOrigins);
    allow(registry, "/api/stream/angel", sharedOrigins);
    allow(registry, "/**", ORIGINAL);
  }

  private static void allow(CorsRegistry registry, String path, List<String> origins) {
    registry.addMapping(path)
      .allowedOrigins(origins.toArray(String[]::new))
      .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
      .allowedHeaders("*")
      .allowCredentials(true);
  }
}
