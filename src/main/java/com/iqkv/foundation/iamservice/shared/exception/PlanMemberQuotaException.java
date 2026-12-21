package com.iqkv.foundation.iamservice.shared.exception;

/**
 * Thrown when a member quota enforced by the active subscription plan is exceeded.
 *
 * <p>Maps to HTTP {@code 402 Payment Required} — the caller must upgrade their plan
 * to admit more members.
 */
public class PlanMemberQuotaException extends RuntimeException {

  public PlanMemberQuotaException(final long current, final int limit) {
    super("Member limit reached for your current plan: " + current + "/" + limit
          + ". Upgrade your plan to add more members.");
  }
}
