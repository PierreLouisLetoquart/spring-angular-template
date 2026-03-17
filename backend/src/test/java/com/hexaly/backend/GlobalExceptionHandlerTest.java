package com.hexaly.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hexaly.backend.exception.GlobalExceptionHandler;
import com.hexaly.backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Tests the {@link GlobalExceptionHandler} via a standalone MockMvc setup. */
class GlobalExceptionHandlerTest {

  /** Minimal controller that triggers each exception path. */
  @RestController
  @RequestMapping("/test-errors")
  static class ErrorTestController {

    @GetMapping("/not-found")
    String notFound() {
      throw new ResourceNotFoundException("Item", 42);
    }

    @GetMapping("/bad-request")
    String badRequest() {
      throw new IllegalArgumentException("Invalid parameter");
    }

    @GetMapping("/conflict")
    String conflict() {
      throw new IllegalStateException("Conflicting state");
    }

    @GetMapping("/server-error")
    String serverError() {
      throw new RuntimeException("Something broke");
    }
  }

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(new ErrorTestController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  void resourceNotFound_returns404ProblemDetail() throws Exception {
    mockMvc
        .perform(get("/test-errors/not-found"))
        .andExpect(status().isNotFound())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.title").value("Not Found"))
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.detail").value("Item not found with id: 42"));
  }

  @Test
  void illegalArgument_returns400ProblemDetail() throws Exception {
    mockMvc
        .perform(get("/test-errors/bad-request"))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.title").value("Bad Request"))
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.detail").value("Invalid parameter"));
  }

  @Test
  void illegalState_returns409ProblemDetail() throws Exception {
    mockMvc
        .perform(get("/test-errors/conflict"))
        .andExpect(status().isConflict())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.title").value("Conflict"))
        .andExpect(jsonPath("$.status").value(409));
  }

  @Test
  void unexpectedError_returns500ProblemDetail() throws Exception {
    mockMvc
        .perform(get("/test-errors/server-error"))
        .andExpect(status().isInternalServerError())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.title").value("Internal Server Error"))
        .andExpect(jsonPath("$.status").value(500))
        .andExpect(jsonPath("$.detail").value("An unexpected error occurred"));
  }
}
