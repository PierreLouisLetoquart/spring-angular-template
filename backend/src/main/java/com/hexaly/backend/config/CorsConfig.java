package com.hexaly.backend.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class CorsConfig {

  @Bean
  @ConfigurationProperties(prefix = "app.cors")
  CorsProperties corsProperties() {
    return new CorsProperties();
  }

  @Bean
  CorsConfigurationSource corsConfigurationSource(CorsProperties props) {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(props.getAllowedOrigins());
    config.setAllowedMethods(props.getAllowedMethods());
    config.setAllowedHeaders(props.getAllowedHeaders());
    config.setAllowCredentials(props.isAllowCredentials());
    config.setMaxAge(props.getMaxAge());

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }

  public static class CorsProperties {
    private List<String> allowedOrigins = List.of("http://localhost:4200");
    private List<String> allowedMethods =
        List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
    private List<String> allowedHeaders =
        List.of("Authorization", "Content-Type", "Accept", "X-Requested-With");
    private boolean allowCredentials = true;
    private long maxAge = 3600;

    public List<String> getAllowedOrigins() {
      return List.copyOf(allowedOrigins);
    }

    public void setAllowedOrigins(List<String> allowedOrigins) {
      this.allowedOrigins = List.copyOf(allowedOrigins);
    }

    public List<String> getAllowedMethods() {
      return List.copyOf(allowedMethods);
    }

    public void setAllowedMethods(List<String> allowedMethods) {
      this.allowedMethods = List.copyOf(allowedMethods);
    }

    public List<String> getAllowedHeaders() {
      return List.copyOf(allowedHeaders);
    }

    public void setAllowedHeaders(List<String> allowedHeaders) {
      this.allowedHeaders = List.copyOf(allowedHeaders);
    }

    public boolean isAllowCredentials() {
      return allowCredentials;
    }

    public void setAllowCredentials(boolean allowCredentials) {
      this.allowCredentials = allowCredentials;
    }

    public long getMaxAge() {
      return maxAge;
    }

    public void setMaxAge(long maxAge) {
      this.maxAge = maxAge;
    }
  }
}
