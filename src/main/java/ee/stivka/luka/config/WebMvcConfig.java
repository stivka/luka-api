package ee.stivka.luka.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
  private final List<String> originalOrigins;
  private final List<String> sharedOrigins;

  public WebMvcConfig(@Value("${app.cors.original-origins}") List<String> originalOrigins,
                      @Value("${app.cors.angel-origins}") String angelOrigins) {
    this.originalOrigins = List.copyOf(originalOrigins);
    this.sharedOrigins = new ArrayList<>(originalOrigins);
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
    allow(registry, "/**", originalOrigins);
  }

  private static void allow(CorsRegistry registry, String path, List<String> origins) {
    registry.addMapping(path)
      .allowedOrigins(origins.toArray(String[]::new))
      .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
      .allowedHeaders("*")
      .allowCredentials(true);
  }
}
