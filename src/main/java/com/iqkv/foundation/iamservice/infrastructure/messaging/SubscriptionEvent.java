package com.iqkv.foundation.iamservice.infrastructure.messaging;

import java.time.Instant;

/**
 * Subscription lifecycle event published by the Billing service and consumed by IAM.
 *
 * <p>{@code planCode} carries the human-readable plan code (e.g. {@code "pro-monthly"})
 * so that IAM can cache it on the tenant without needing knowledge of the billing
 * plan catalog. It is then stamped into JWT access tokens as the {@code plan_code} claim.
 */
public class SubscriptionEvent {

  public enum EventType {
    SUBSCRIPTION_CREATED,
    SUBSCRIPTION_UPDATED,
    SUBSCRIPTION_CANCELLED
  }

  private String tenantKey;
  private String externalSubscriptionId;
  private EventType eventType;
  private Instant occurredAt;
  private String subjectType;
  private String subjectKey;
  private String planCode;
  private Long seatCount;

  public SubscriptionEvent() {
  }

  public String getTenantKey() {
    return tenantKey;
  }

  public void setTenantKey(final String tenantKey) {
    this.tenantKey = tenantKey;
  }

  public String getExternalSubscriptionId() {
    return externalSubscriptionId;
  }

  public void setExternalSubscriptionId(final String externalSubscriptionId) {
    this.externalSubscriptionId = externalSubscriptionId;
  }

  public EventType getEventType() {
    return eventType;
  }

  public void setEventType(final EventType eventType) {
    this.eventType = eventType;
  }

  public Instant getOccurredAt() {
    return occurredAt;
  }

  public void setOccurredAt(final Instant occurredAt) {
    this.occurredAt = occurredAt;
  }

  public String getSubjectType() {
    return subjectType;
  }

  public void setSubjectType(final String subjectType) {
    this.subjectType = subjectType;
  }

  public String getSubjectKey() {
    return subjectKey;
  }

  public void setSubjectKey(final String subjectKey) {
    this.subjectKey = subjectKey;
  }

  public String getPlanCode() {
    return planCode;
  }

  public void setPlanCode(final String planCode) {
    this.planCode = planCode;
  }

  public Long getSeatCount() {
    return seatCount;
  }

  public void setSeatCount(final Long seatCount) {
    this.seatCount = seatCount;
  }
}
