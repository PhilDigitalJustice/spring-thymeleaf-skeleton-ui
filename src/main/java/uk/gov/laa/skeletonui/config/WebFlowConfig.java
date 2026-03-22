package uk.gov.laa.skeletonui.config;

import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.validation.Validator;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.webflow.config.AbstractFlowConfiguration;
import org.springframework.webflow.core.FlowException;
import org.springframework.webflow.definition.registry.FlowDefinitionRegistry;
import org.springframework.webflow.engine.builder.support.FlowBuilderServices;
import org.springframework.webflow.execution.repository.NoSuchFlowExecutionException;
import org.springframework.webflow.executor.FlowExecutor;
import org.springframework.webflow.mvc.builder.MvcViewFactoryCreator;
import org.springframework.webflow.mvc.servlet.FlowHandlerAdapter;
import org.springframework.webflow.mvc.servlet.FlowHandlerMapping;

@Configuration
public class WebFlowConfig extends AbstractFlowConfiguration {

  @Bean
  public FlowDefinitionRegistry flowRegistry(FlowBuilderServices flowBuilderServices) {
    return getFlowDefinitionRegistryBuilder(flowBuilderServices)
        .addFlowLocation("classpath:/flows/demo/demo-flow.xml", "flow/demo")
        .addFlowLocation("classpath:/flows/client-create/client-create-flow.xml", "flow/client-create")
        .build();
  }

  @Bean
  public FlowBuilderServices flowBuilderServices(
      List<ViewResolver> viewResolvers, Validator validator) {
    var orderedResolvers = new ArrayList<>(viewResolvers);
    AnnotationAwareOrderComparator.sort(orderedResolvers);

    var mvcViewFactoryCreator = new MvcViewFactoryCreator();
    mvcViewFactoryCreator.setViewResolvers(orderedResolvers);
    mvcViewFactoryCreator.setUseSpringBeanBinding(true);

    return getFlowBuilderServicesBuilder()
        .setViewFactoryCreator(mvcViewFactoryCreator)
        .setValidator(validator)
        .setDevelopmentMode(true)
        .build();
  }

  @Bean
  public FlowExecutor flowExecutor(FlowDefinitionRegistry flowRegistry) {
    return getFlowExecutorBuilder(flowRegistry).build();
  }

  @Bean
  public FlowHandlerMapping flowHandlerMapping(FlowDefinitionRegistry flowRegistry) {
    var handlerMapping = new FlowHandlerMapping();
    handlerMapping.setOrder(-1);
    handlerMapping.setFlowRegistry(flowRegistry);
    return handlerMapping;
  }

  @Bean
  public FlowHandlerAdapter flowHandlerAdapter(FlowExecutor flowExecutor) {
    var handlerAdapter = new FlowHandlerAdapter() {
      @Override
      protected void defaultHandleException(
          String flowId, FlowException exception, HttpServletRequest request, HttpServletResponse response)
          throws java.io.IOException {
        if (exception instanceof NoSuchFlowExecutionException && !response.isCommitted()) {
          sendRedirect(request.getContextPath() + "/journeys/flow-closed", request, response);
          return;
        }
        super.defaultHandleException(flowId, exception, request, response);
      }
    };
    handlerAdapter.setFlowExecutor(flowExecutor);
    return handlerAdapter;
  }
}
