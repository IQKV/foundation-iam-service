package com.iqkv.foundation.iamservice.infrastructure.messaging;

import java.time.Instant;

import com.iqkv.foundation.audit.model.event.AuditActor;
import com.iqkv.foundation.audit.model.event.AuditableEvent;

public class TenantEvent implements AuditableEvent {

  public enum EventType {
    TENANT_CREATED,
    TENANT_PROVISIONED,
    TENANT_PROVISIONING_FAILED,
    TENANT_UPDATED,
    TENANT_DELETED,
    TENANT_SUSPENDED
  }

  private String tenantKey;
  private String tenantName;
  private String ownerEmail;
  private String ownerFirstName;
  private EventType eventType;
  private Instant occurredAt;
  private AuditActor actor;

  public TenantEvent() {
  }

  public TenantEvent(final String tenantKey, final String tenantName,
                     final String ownerEmail, final String ownerFirstName,
                     final EventType eventType, final Instant occurredAt) {
    this.tenantKey = tenantKey;
    this.tenantName = tenantName;
    this.ownerEmail = ownerEmail;
    this.ownerFirstName = ownerFirstName;
    this.eventType = eventType;
    this.occurredAt = occurredAt;
  }

  @Override
  public AuditActor getActor() {
    return actor;
  }

  @Override
  public void setActor(final AuditActor actor) {
    this.actor = actor;
  }

  public String getTenantKey() {
    return tenantKey;
  }

  public void setTenantKey(final String tenantKey) {
    this.tenantKey = tenantKey;
  }

  public String getTenantName() {
    return tenantName;
  }

  public void setTenantName(final String tenantName) {
    this.tenantName = tenantName;
  }

  public String getOwnerEmail() {
    return ownerEmail;
  }

  public void setOwnerEmail(final String ownerEmail) {
    this.ownerEmail = ownerEmail;
  }

  public String getOwnerFirstName() {
    return ownerFirstName;
  }

  public void setOwnerFirstName(final String ownerFirstName) {
    this.ownerFirstName = ownerFirstName;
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
}
