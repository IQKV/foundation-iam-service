package com.iqkv.foundation.iamservice.tenant.dto;

import java.util.Collections;
import java.util.List;

import com.iqkv.foundation.iamservice.tenant.Tenant;
import com.iqkv.foundation.iamservice.user.UserWithOrganizations;

public final class TenantDtoMapper {

  private TenantDtoMapper() {
  }

  /**
   * Maps a {@link Tenant} to the slim self-service {@link TenantDtos.TenantResponse}.
   * Used by {@code TenantRestResource} (TENANT_OWNER surface).
   */
  public static TenantDtos.TenantResponse toResponse(final Tenant tenant) {
    return new TenantDtos.TenantResponse(
        tenant.getTenantKey(),
        tenant.getName(),
        tenant.getDisplayName(),
        tenant.getLogoUrl(),
        tenant.getStatus(),
        tenant.getCreatedAt(),
        tenant.getStreetAddress(),
        tenant.getCity(),
        tenant.getState(),
        tenant.getZipCode(),
        tenant.getCountry(),
        tenant.getBusinessRegistrationNumber(),
        tenant.getWebsite(),
        tenant.getEmail(),
        tenant.getTimezone(),
        tenant.getCurrency());
  }

  /**
   * Maps a {@link Tenant} to the rich {@link TenantDtos.AdminTenantResponse}.
   * Used by {@code TenantAdminRestResource} (PLATFORM_ADMIN surface).
   */
  public static TenantDtos.AdminTenantResponse toAdminResponse(final Tenant tenant) {
    return new TenantDtos.AdminTenantResponse(
        tenant.getId(),
        tenant.getTenantKey(),
        tenant.getName(),
        tenant.getDisplayName(),
        tenant.getLogoUrl(),
        tenant.getStatus(),
        tenant.getIsDefault(),
        tenant.getTenantModeOrigin(),
        tenant.getCreatedBy(),
        tenant.getCreatedAt(),
        tenant.getUpdatedAt(),
        tenant.getStreetAddress(),
        tenant.getCity(),
        tenant.getState(),
        tenant.getZipCode(),
        tenant.getCountry(),
        tenant.getBusinessRegistrationNumber(),
        tenant.getWebsite(),
        tenant.getEmail(),
        tenant.getTimezone(),
        tenant.getCurrency());
  }

  /**
   * Maps a {@link UserWithOrganizations} projection to a {@link TenantDtos.TenantMemberResponse}.
   *
   * <p>Used by the tenant-scoped member list query ({@code findMembersByTenantKeyScoped}).
   * The projection's {@code membershipAuthorities} field carries only the authorities
   * for the queried tenant — it is surfaced here as {@code tenantAuthorities} to make
   * the scope explicit and avoid confusion with the cross-tenant {@code membershipAuthorities}
   * field on {@link com.iqkv.foundation.iamservice.user.dto.UserDtos.UserResponse}.
   */
  public static TenantDtos.TenantMemberResponse toTenantMemberResponse(final UserWithOrganizations projection) {
    final List<String> tenantAuthorities = projection.getMembershipAuthorities() != null
        ? projection.getMembershipAuthorities() : Collections.emptyList();
    final List<String> organizations = projection.getOrganizations() != null
        ? projection.getOrganizations() : Collections.emptyList();
    return new TenantDtos.TenantMemberResponse(
        projection.getId(),
        projection.getEmail(),
        projection.getFirstName(),
        projection.getLastName(),
        projection.getStatus() != null ? projection.getStatus().name() : null,
        projection.isEmailVerified(),
        tenantAuthorities,
        organizations,
        projection.getCreatedAt(),
        projection.getUpdatedAt());
  }
}
