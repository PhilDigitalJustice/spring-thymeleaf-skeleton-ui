package uk.gov.laa.skeletonui.flow;

import java.io.Serial;
import java.io.Serializable;
import jakarta.validation.constraints.NotBlank;

public class DemoJourneyForm implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  @NotBlank(message = "Enter a case reference")
  private String caseReference;

  public String getCaseReference() {
    return caseReference;
  }

  public void setCaseReference(String caseReference) {
    this.caseReference = caseReference;
  }
}
