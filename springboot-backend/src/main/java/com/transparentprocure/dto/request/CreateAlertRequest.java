package com.transparentprocure.dto.request;

import java.util.List;

public class CreateAlertRequest {
    private String title;
    private String description;
    private String severity;
    private String detectedBy;
    private List<String> affectedTenders;
    private List<String> affectedContractors;
    private List<String> evidence;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getDetectedBy() {
        return detectedBy;
    }

    public void setDetectedBy(String detectedBy) {
        this.detectedBy = detectedBy;
    }

    public List<String> getAffectedTenders() {
        return affectedTenders;
    }

    public void setAffectedTenders(List<String> affectedTenders) {
        this.affectedTenders = affectedTenders;
    }

    public List<String> getAffectedContractors() {
        return affectedContractors;
    }

    public void setAffectedContractors(List<String> affectedContractors) {
        this.affectedContractors = affectedContractors;
    }

    public List<String> getEvidence() {
        return evidence;
    }

    public void setEvidence(List<String> evidence) {
        this.evidence = evidence;
    }
}
