package uk.gov.laa.skeletonui.flow;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.Map;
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

  @Test
  void postingToDemoFlowAfterCompletionShowsFlowClosedErrorPage() throws Exception {
    var startPage = followRedirects("/flow/demo", 5);
    var session = (MockHttpSession) startPage.getRequest().getSession(false);
    var enterAction = extractFormAction(startPage.getResponse().getContentAsString());

    var checkAnswers = postAndFollowRedirects(
        enterAction,
        session,
        Map.of(
            "caseReference", "LAA-2026-0001",
            "_eventId_continue", "Continue"));
    session = (MockHttpSession) checkAnswers.getRequest().getSession(false);
    var checkAction = extractFormAction(checkAnswers.getResponse().getContentAsString());

    var completion = postAndFollowRedirects(
        checkAction,
        session,
        Map.of("_eventId_confirm", "Confirm and finish"));
    org.assertj.core.api.Assertions.assertThat(completion.getRequest().getRequestURI())
        .isEqualTo("/journeys/demo/complete");

    var stalePost = mockMvc.perform(post(checkAction)
            .session(session)
            .param("_eventId_confirm", "Confirm and finish"))
        .andReturn();

    var staleFinal = stalePost;
    if (stalePost.getResponse().getStatus() >= 300 && stalePost.getResponse().getStatus() <= 399) {
      staleFinal = followRedirectsWithSession(
          stalePost.getResponse().getRedirectedUrl(),
          (MockHttpSession) stalePost.getRequest().getSession(false),
          5);
    }

    org.assertj.core.api.Assertions.assertThat(staleFinal.getRequest().getRequestURI())
        .isEqualTo("/journeys/flow-closed");
    org.assertj.core.api.Assertions.assertThat(staleFinal.getResponse().getStatus()).isEqualTo(410);
    org.assertj.core.api.Assertions.assertThat(staleFinal.getResponse().getContentAsString())
        .contains("This flow has already ended");
  }

  @Test
  void clientCreationFlowCompletesAllFourSteps() throws Exception {
    var step1 = followRedirects("/flow/client-create", 5);
    var session = (MockHttpSession) step1.getRequest().getSession(false);
    org.assertj.core.api.Assertions.assertThat(step1.getResponse().getContentAsString())
        .contains("Step 1 of 4")
        .contains("Enter client details");

    var step1Result = postAndFollowRedirects(
        extractFormAction(step1.getResponse().getContentAsString()),
        session,
        Map.of(
            "firstName", "Alex",
            "lastName", "Morgan",
            "_eventId_continue", "Continue"));
    session = (MockHttpSession) step1Result.getRequest().getSession(false);
    org.assertj.core.api.Assertions.assertThat(step1Result.getResponse().getContentAsString())
        .contains("Step 2 of 4")
        .contains("Address line 1");

    var step2Result = postAndFollowRedirects(
        extractFormAction(step1Result.getResponse().getContentAsString()),
        session,
        Map.of(
            "addressLine1", "10 Downing Street",
            "addressLine2", "Westminster",
            "_eventId_continue", "Continue"));
    session = (MockHttpSession) step2Result.getRequest().getSession(false);
    org.assertj.core.api.Assertions.assertThat(step2Result.getResponse().getContentAsString())
        .contains("Step 3 of 4")
        .contains("Alex")
        .contains("10 Downing Street");

    var step3Result = postAndFollowRedirects(
        extractFormAction(step2Result.getResponse().getContentAsString()),
        session,
        Map.of("_eventId_confirm", "Confirm client"));
    org.assertj.core.api.Assertions.assertThat(step3Result.getRequest().getRequestURI())
        .isEqualTo("/journeys/client-create/complete");
    org.assertj.core.api.Assertions.assertThat(step3Result.getResponse().getContentAsString())
        .contains("Client creation complete")
        .contains("Client created");
  }

  @Test
  void clientCreationStep1ShowsValidationErrorsWhenNamesBlank() throws Exception {
    var step1 = followRedirects("/flow/client-create", 5);
    var session = (MockHttpSession) step1.getRequest().getSession(false);

    var invalidResult = postAndFollowRedirects(
        extractFormAction(step1.getResponse().getContentAsString()),
        session,
        Map.of(
            "firstName", "",
            "lastName", "",
            "_eventId_continue", "Continue"));

    org.assertj.core.api.Assertions.assertThat(invalidResult.getResponse().getStatus()).isEqualTo(200);
    org.assertj.core.api.Assertions.assertThat(invalidResult.getResponse().getContentAsString())
        .contains("There is a problem")
        .contains("Enter first name")
        .contains("Enter last name")
        .contains("Step 1 of 4")
        .doesNotContain("Step 2 of 4");
  }

  @Test
  void postingToClientCreateFlowAfterCompletionShowsFlowClosedErrorPage() throws Exception {
    var step1 = followRedirects("/flow/client-create", 5);
    var session = (MockHttpSession) step1.getRequest().getSession(false);

    var step2 = postAndFollowRedirects(
        extractFormAction(step1.getResponse().getContentAsString()),
        session,
        Map.of(
            "firstName", "Alex",
            "lastName", "Morgan",
            "_eventId_continue", "Continue"));
    session = (MockHttpSession) step2.getRequest().getSession(false);

    var step3 = postAndFollowRedirects(
        extractFormAction(step2.getResponse().getContentAsString()),
        session,
        Map.of(
            "addressLine1", "10 Downing Street",
            "addressLine2", "Westminster",
            "_eventId_continue", "Continue"));
    session = (MockHttpSession) step3.getRequest().getSession(false);
    var checkAction = extractFormAction(step3.getResponse().getContentAsString());

    var completion = postAndFollowRedirects(
        checkAction,
        session,
        Map.of("_eventId_confirm", "Confirm client"));
    org.assertj.core.api.Assertions.assertThat(completion.getRequest().getRequestURI())
        .isEqualTo("/journeys/client-create/complete");

    var stalePost = mockMvc.perform(post(checkAction)
            .session(session)
            .param("_eventId_confirm", "Confirm client"))
        .andReturn();

    var staleFinal = stalePost;
    if (stalePost.getResponse().getStatus() >= 300 && stalePost.getResponse().getStatus() <= 399) {
      staleFinal = followRedirectsWithSession(
          stalePost.getResponse().getRedirectedUrl(),
          (MockHttpSession) stalePost.getRequest().getSession(false),
          5);
    }

    org.assertj.core.api.Assertions.assertThat(staleFinal.getRequest().getRequestURI())
        .isEqualTo("/journeys/flow-closed");
    org.assertj.core.api.Assertions.assertThat(staleFinal.getResponse().getStatus()).isEqualTo(410);
    org.assertj.core.api.Assertions.assertThat(staleFinal.getResponse().getContentAsString())
        .contains("This flow has already ended");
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

  private org.springframework.test.web.servlet.MvcResult postAndFollowRedirects(
      String url, MockHttpSession session, Map<String, String> params) throws Exception {
    var builder = post(url).session(session);
    for (var entry : params.entrySet()) {
      builder.param(entry.getKey(), entry.getValue());
    }

    var result = mockMvc.perform(builder).andReturn();
    if (result.getResponse().getStatus() >= 300 && result.getResponse().getStatus() <= 399) {
      var postSession = (MockHttpSession) result.getRequest().getSession(false);
      return followRedirectsWithSession(result.getResponse().getRedirectedUrl(), postSession, 5);
    }
    return result;
  }
}
