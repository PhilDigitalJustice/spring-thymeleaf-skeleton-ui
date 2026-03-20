package uk.gov.laa.skeletonui.flow;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class WebFlowJourneyIntegrationTest {

  private static final Pattern FORM_ACTION_PATTERN = Pattern.compile("form action=\"([^\"]+)\"");

  @Autowired
  private MockMvc mockMvc;

  @Test
  void demoFlowStartsAndRendersFirstStep() throws Exception {
    var finalResponse = followRedirects("/flow/demo", 5);

    org.assertj.core.api.Assertions.assertThat(finalResponse.getResponse().getStatus()).isEqualTo(200);
    org.assertj.core.api.Assertions.assertThat(finalResponse.getRequest().getRequestURI()).isEqualTo("/flow/demo");
    org.assertj.core.api.Assertions.assertThat(finalResponse.getRequest().getQueryString()).contains("execution=");
    org.assertj.core.api.Assertions.assertThat(finalResponse.getResponse().getContentAsString())
        .contains("Simple Web Flow example")
        .contains("Step 1 of 2");
  }

  @Test
  void blankCaseReferenceShowsValidationErrors() throws Exception {
    var startPage = followRedirects("/flow/demo", 5);
    var session = (MockHttpSession) startPage.getRequest().getSession(false);
    var flowExecutionUrl = extractFormAction(startPage.getResponse().getContentAsString());

    var invalidSubmit = mockMvc.perform(post(flowExecutionUrl)
            .session(session)
            .param("caseReference", "")
            .param("_eventId_continue", "Continue"))
        .andReturn();

    var postSession = (MockHttpSession) invalidSubmit.getRequest().getSession(false);
    var finalResult = invalidSubmit;
    if (invalidSubmit.getResponse().getStatus() >= 300 && invalidSubmit.getResponse().getStatus() <= 399) {
      finalResult = followRedirectsWithSession(invalidSubmit.getResponse().getRedirectedUrl(), postSession, 5);
    }

    org.assertj.core.api.Assertions.assertThat(finalResult.getResponse().getStatus()).isEqualTo(200);
    org.assertj.core.api.Assertions.assertThat(finalResult.getResponse().getContentAsString())
        .contains("There is a problem")
        .contains("Enter a case reference")
        .contains("Simple Web Flow example")
        .doesNotContain("Check your answers");
  }

  private org.springframework.test.web.servlet.MvcResult followRedirects(String url, int maxRedirects)
      throws Exception {
    return followRedirectsWithSession(url, new MockHttpSession(), maxRedirects);
  }

  private String extractFormAction(String html) {
    var matcher = FORM_ACTION_PATTERN.matcher(html);
    org.assertj.core.api.Assertions.assertThat(matcher.find()).isTrue();
    return matcher.group(1);
  }

  private org.springframework.test.web.servlet.MvcResult followRedirectsWithSession(
      String url, MockHttpSession session, int maxRedirects) throws Exception {
    var currentUrl = url;
    org.springframework.test.web.servlet.MvcResult result = null;
    var currentSession = session;

    for (int i = 0; i <= maxRedirects; i++) {
      result = mockMvc.perform(get(currentUrl).session(currentSession)).andReturn();
      MockHttpServletResponse response = result.getResponse();
      if (result.getRequest().getSession(false) != null) {
        currentSession = (MockHttpSession) result.getRequest().getSession(false);
      }
      if (response.getStatus() < 300 || response.getStatus() > 399) {
        return result;
      }
      currentUrl = response.getRedirectedUrl();
    }

    throw new IllegalStateException("Too many redirects when starting flow");
  }
}
