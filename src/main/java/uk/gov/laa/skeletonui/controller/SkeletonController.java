package uk.gov.laa.skeletonui.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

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
        "Spring Web Flow 4.0 sample journeys"));
    return "index";
  }

  @GetMapping("/components")
  public String components() {
    return "components";
  }

  @GetMapping("/journeys/demo/complete")
  public String demoComplete() {
    return "journeys/demo-complete";
  }

  @GetMapping("/journeys/client-create/complete")
  public String clientCreateComplete() {
    return "journeys/client-create-complete";
  }

  @GetMapping("/journeys/flow-closed")
  @ResponseStatus(HttpStatus.GONE)
  public String flowClosed() {
    return "errors/flow-closed";
  }
}
