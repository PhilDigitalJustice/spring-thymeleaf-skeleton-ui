package uk.gov.laa.skeletonui.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SkeletonController.class)
class SkeletonControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  void indexReturnsIndexView() throws Exception {
    mockMvc.perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(view().name("index"))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("Spring Thymeleaf Skeleton UI")));
  }

  @Test
  void componentsReturnsComponentsView() throws Exception {
    mockMvc.perform(get("/components"))
        .andExpect(status().isOk())
        .andExpect(view().name("components"));
  }
}
