package uk.gov.laa.skeletonui.controller;

import jakarta.servlet.ServletException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.webflow.execution.repository.NoSuchFlowExecutionException;

@ControllerAdvice
public class FlowExceptionHandler {

  @ExceptionHandler(NoSuchFlowExecutionException.class)
  public String handleNoSuchFlowExecution() {
    return "redirect:/journeys/flow-closed";
  }

  @ExceptionHandler(ServletException.class)
  public String handleServletException(ServletException exception)
      throws ServletException {
    if (containsNoSuchFlowExecution(exception)) {
      return "redirect:/journeys/flow-closed";
    }
    throw exception;
  }

  private boolean containsNoSuchFlowExecution(Throwable throwable) {
    Throwable current = throwable;
    while (current != null) {
      if (current instanceof NoSuchFlowExecutionException) {
        return true;
      }
      current = current.getCause();
    }
    return false;
  }
}
