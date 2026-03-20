package uk.gov.laa.skeletonui.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SkeletonController {

  @GetMapping("/")
  public String index(Model model) {
    model.addAttribute("serviceName", "Spring Thymeleaf Skeleton UI");
    model.addAttribute("foundationItems", List.of(
        "Spring Boot 4 runtime via the LAA Gradle plugin",
        "Thymeleaf server-rendered templates",
        "GOV.UK and MOJ component assets from WebJars",
        "No Node or npm build pipeline",
        "Spring Web Flow 4.0 sample journey"));
    return "index";
  }

  @GetMapping("/components")
  public String components() {
    return "components";
  }
}
