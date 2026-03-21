package uk.gov.laa.skeletonui.flow;

import java.io.Serial;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import org.springframework.binding.message.MessageBuilder;
import org.springframework.binding.validation.ValidationContext;
import org.springframework.util.StringUtils;

@Getter
@Setter
public class ClientCreationForm implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  private String firstName;
  private String lastName;
  private String addressLine1;
  private String addressLine2;

  public void validateClientDetails(ValidationContext context) {
    if (!StringUtils.hasText(firstName)) {
      context.getMessageContext().addMessage(new MessageBuilder()
          .error()
          .source("firstName")
          .defaultText("Enter first name")
          .build());
    }
    if (!StringUtils.hasText(lastName)) {
      context.getMessageContext().addMessage(new MessageBuilder()
          .error()
          .source("lastName")
          .defaultText("Enter last name")
          .build());
    }
  }

  public void validateClientAddressDetails(ValidationContext context) {
    if (!StringUtils.hasText(addressLine1)) {
      context.getMessageContext().addMessage(new MessageBuilder()
          .error()
          .source("addressLine1")
          .defaultText("Enter address line 1")
          .build());
    }
  }
}
