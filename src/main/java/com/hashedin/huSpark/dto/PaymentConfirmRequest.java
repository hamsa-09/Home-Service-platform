package com.hashedin.huSpark.dto;

public class PaymentConfirmRequest {
    private String outcome; // SUCCEEDED or FAILED
    private String providerReference;

    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }

    public String getProviderReference() { return providerReference; }
    public void setProviderReference(String providerReference) { this.providerReference = providerReference; }
}
