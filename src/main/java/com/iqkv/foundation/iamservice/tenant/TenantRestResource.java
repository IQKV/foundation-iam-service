/*
 * Copyright 2026 iQKV Foundation Team.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.iqkv.foundation.iamservice.tenant;

import jakarta.validation.Valid;
import java.util.Objects;
import java.util.UUID;

import com.iqkv.foundation.entitlement.plan.PlanFeatureGuard;
import com.iqkv.foundation.iamservice.ban.BanService;
import com.iqkv.foundation.iamservice.ban.dto.BanDtos;
import com.iqkv.foundation.iamservice.membership.MembershipService;
import com.iqkv.foundation.iamservice.security.JwtClaimNames;
import com.iqkv.foundation.iamservice.shared.exception.TenantContextMismatchException;
import com.iqkv.foundation.iamservice.tenant.dto.TenantDtoMapper;
import com.iqkv.foundation.iamservice.tenant.dto.TenantDtos;
import com.iqkv.foundation.iamservice.user.UserService;
import com.iqkv.foundation.iamservice.user.dto.UserDtos;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/iam/tenants")
@Tag(name = "Tenant Management", description = "Tenant lifecycle and status management")
@SecurityRequirement(name = "bearerAuth")
public class TenantRestResource {

  private final TenantService tenantService;
  private final TenantLogoService tenantLogoService;
  private final UserService userService;
  private final MembershipService membershipService;
  private final BanService banService;
  private final PlanFeatureGuard planFeatureGuard;

  public TenantRestResource(final TenantService tenantService,
                            final TenantLogoService tenantLogoService,
                            final UserService userService,
                            final MembershipService membershipService,
                            final BanService banService,
                            final PlanFeatureGuard planFeatureGuard) {
    this.tenantService = tenantService;
    this.tenantLogoService = tenantLogoService;
    this.userService = userService;
    this.membershipService = membershipService;
    this.banService = banService;
    this.planFeatureGuard = planFeatureGuard;
  }

  @PostMapping
  @PreAuthorize("isAuthenticated()")
  @Operation(summary = "Create new tenant/organization", description = "Creates a new tenant and adds the caller as TENANT_OWNER")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Tenant created successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid tenant name"),
      @ApiResponse(responseCode = "409", description = "Tenant name already exists")
  })
  public ResponseEntity<TenantDtos.TenantResponse> createTenant(@Valid @RequestBody final TenantDtos.CreateTenantRequest request,
                                                                @AuthenticationPrincipal final Jwt jwt) {
    final UUID ownerUserId = UUID.fromString(jwt.getSubject());
    final Tenant tenant = tenantService.createTenant(request.name(), ownerUserId);
    return ResponseEntity.status(201).body(TenantDtoMapper.toResponse(tenant));
  }

  @GetMapping("/{tenantKey}")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN', 'MEMBER')")
  @Operation(summary = "Get tenant by key", description = "Retrieves tenant details by tenantKey")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Tenant found"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant not found")
  })
  public ResponseEntity<TenantDtos.TenantResponse> getTenant(@PathVariable final String tenantKey,
                                                             @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    final Tenant tenant = tenantService.getTenantByKey(tenantKey);
    return ResponseEntity.ok(TenantDtoMapper.toResponse(tenant));
  }

  @PatchMapping("/{tenantKey}")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Rename tenant",
             description = "Updates the tenant name. Requires TENANT_OWNER or ADMIN authority.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Tenant updated"),
      @ApiResponse(responseCode = "400", description = "Validation error"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant not found")
  })
  public ResponseEntity<TenantDtos.TenantResponse> updateTenant(
      @PathVariable final String tenantKey,
      @Valid @RequestBody final TenantDtos.UpdateTenantRequest request,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    final var updated = tenantService.updateTenant(tenantKey, request);
    return ResponseEntity.ok(new TenantDtos.TenantResponse(
        updated.tenantKey(),
        updated.name(),
        updated.displayName(),
        updated.logoUrl(),
        updated.status(),
        updated.createdAt(),
        updated.streetAddress(),
        updated.city(),
        updated.state(),
        updated.zipCode(),
        updated.country(),
        updated.businessRegistrationNumber(),
        updated.website(),
        updated.email(),
        updated.timezone(),
        updated.currency()
    ));
  }

  @PatchMapping("/{tenantKey}/profile")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Update tenant company profile and regional settings",
             description = "Updates display name, address, contact and regional fields. All fields are optional.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Profile updated"),
      @ApiResponse(responseCode = "400", description = "Validation error"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant not found")
  })
  public ResponseEntity<TenantDtos.TenantResponse> updateTenantProfile(
      @PathVariable final String tenantKey,
      @Valid @RequestBody final TenantDtos.UpdateTenantProfileRequest request,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    final Tenant tenant = tenantService.updateTenantProfile(tenantKey, request);
    return ResponseEntity.ok(TenantDtoMapper.toResponse(tenant));
  }

  @PostMapping("/{tenantKey}/logo")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Initiate company logo upload",
             description = "Generates a presigned S3 PUT URL for direct upload of the company logo. "
                 + "After uploading, confirm with POST /{tenantKey}/logo/confirm. Requires TENANT_OWNER or ADMIN authority.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Presigned upload URL returned"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant not found"),
      @ApiResponse(responseCode = "503", description = "Object storage unavailable")
  })
  public ResponseEntity<TenantDtos.LogoUploadInitResponse> initiateLogoUpload(
      @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    return ResponseEntity.ok(tenantLogoService.initiateUpload(tenantKey));
  }

  @PostMapping("/{tenantKey}/logo/confirm")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Confirm company logo upload",
             description = "Persists the company logo URL after the client has PUT the file to the presigned URL. "
                 + "Requires TENANT_OWNER or ADMIN authority.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Logo URL persisted"),
      @ApiResponse(responseCode = "400", description = "Validation error"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant not found")
  })
  public ResponseEntity<TenantDtos.LogoResponse> confirmLogoUpload(
      @PathVariable final String tenantKey,
      @Valid @RequestBody final TenantDtos.LogoConfirmRequest request,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    return ResponseEntity.ok(tenantLogoService.confirmUpload(tenantKey, request.objectKey()));
  }

  @DeleteMapping("/{tenantKey}/logo")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Delete company logo",
             description = "Removes the company logo from object storage and clears the tenant's logo URL. "
                 + "Requires TENANT_OWNER or ADMIN authority.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Logo deleted"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant not found")
  })
  public ResponseEntity<Void> deleteLogo(
      @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    tenantLogoService.deleteLogo(tenantKey);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{tenantKey}/logo")
  @PreAuthorize("permitAll()")
  @SecurityRequirements
  @Operation(summary = "Get public company logo",
             description = "Returns the publicly reachable company logo URL for the tenant. "
                 + "No authentication required — used by signin pages and transactional emails for branding. "
                 + "The logoUrl is null when the tenant has no logo.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Logo URL returned (may be null)"),
      @ApiResponse(responseCode = "404", description = "Tenant not found")
  })
  public ResponseEntity<TenantDtos.LogoResponse> getLogo(@PathVariable final String tenantKey) {
    return ResponseEntity.ok(tenantLogoService.getLogo(tenantKey));
  }

  @PatchMapping("/{tenantKey}/status")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Update tenant status", description = "Transitions tenant to a new status")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Status updated"),
      @ApiResponse(responseCode = "400", description = "Invalid status transition"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant not found")
  })
  public ResponseEntity<TenantDtos.TenantResponse> updateTenantStatus(
      @PathVariable final String tenantKey,
      @Valid @RequestBody final TenantDtos.UpdateTenantStatusRequest request) {
    final Tenant tenant = tenantService.updateTenantStatus(tenantKey, request.status());
    return ResponseEntity.ok(TenantDtoMapper.toResponse(tenant));
  }

  @PostMapping("/{tenantKey}/retry-provisioning")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Retry tenant provisioning",
             description = "Retries provisioning for a tenant in PROVISIONING_FAILED state")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "202", description = "Provisioning retry initiated"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant not found"),
      @ApiResponse(responseCode = "409", description = "Tenant is not in PROVISIONING_FAILED state")
  })
  public ResponseEntity<TenantDtos.TenantResponse> retryProvisioning(
      @PathVariable final String tenantKey) {
    final Tenant tenant = tenantService.retryProvisioning(tenantKey);
    return ResponseEntity.accepted().body(TenantDtoMapper.toResponse(tenant));
  }

  @GetMapping("/{tenantKey}/members")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN', 'MEMBER')")
  @Operation(summary = "List tenant members",
             description = "Returns a paginated, sorted, and optionally filtered list of users belonging to the given tenant.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Page of members returned"),
      @ApiResponse(responseCode = "400", description = "Invalid query parameters"),
      @ApiResponse(responseCode = "401", description = "Unauthorized"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant not found")
  })
  public ResponseEntity<TenantDtos.PagedTenantMemberResponse> listTenantMembers(
      @PathVariable final String tenantKey,
      @ModelAttribute @Valid final TenantDtos.TenantMemberListQuery query,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    return ResponseEntity.ok(tenantService.listMembersByTenantKey(tenantKey, query));
  }

  @GetMapping("/{tenantKey}/members/count")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN', 'MEMBER')")
  @Operation(summary = "Count tenant members", description = "Returns the number of active members in the tenant.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Member count returned"),
      @ApiResponse(responseCode = "401", description = "Unauthorized"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant not found")
  })
  public ResponseEntity<TenantDtos.TenantMemberCountResponse> countTenantMembers(
      @PathVariable final String tenantKey,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    return ResponseEntity.ok(tenantService.countMembersByTenantKey(tenantKey));
  }

  @GetMapping("/{tenantKey}/members/stats")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(
      summary = "Get tenant user statistics",
      description = """
          Returns aggregated member counts (total, by status, email-verified) and a \
          time-bucketed signup series for the tenant owner/admin dashboard.
          
          **Query parameters (all optional):**
          - `from` — inclusive start date, ISO-8601 `yyyy-MM-dd`; defaults to 30 days ago
          - `to`   — inclusive end date, ISO-8601 `yyyy-MM-dd`; defaults to today (UTC)
          - `granularity` — `day` (default) or `month`
          
          The `signupSeries` array always contains one entry per calendar bucket within \
          the resolved range — buckets with zero signups are included to guarantee a \
          continuous chart axis. The maximum range is capped at 366 days; requests \
          exceeding that are silently trimmed from the `from` side.
          """)
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @Parameter(name = "from", in = ParameterIn.QUERY, required = false,
             description = "Inclusive start date, ISO-8601 yyyy-MM-dd (default: 30 days ago)",
             schema = @Schema(type = "string", format = "date", example = "2026-01-01"))
  @Parameter(name = "to", in = ParameterIn.QUERY, required = false,
             description = "Inclusive end date, ISO-8601 yyyy-MM-dd (default: today UTC)",
             schema = @Schema(type = "string", format = "date", example = "2026-06-19"))
  @Parameter(name = "granularity", in = ParameterIn.QUERY, required = false,
             description = "Time bucket size: day (default) or month",
             schema = @Schema(type = "string", allowableValues = {"day", "month"}, defaultValue = "day"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Stats returned",
                   content = @Content(schema = @Schema(implementation = UserDtos.TenantUserStatsResponse.class))),
      @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — TENANT_OWNER or ADMIN required, or advanced_analytics feature not available on current plan",
                   content = @Content),
      @ApiResponse(responseCode = "404", description = "Tenant not found", content = @Content)
  })
  public ResponseEntity<UserDtos.TenantUserStatsResponse> getTenantUserStats(
      @PathVariable final String tenantKey,
      @ModelAttribute final UserDtos.TenantUserStatsQuery query,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    final String planCode = jwt.getClaimAsString(JwtClaimNames.PLAN_CODE);
    planFeatureGuard.require(planCode, PlanFeatureGuard.ADVANCED_ANALYTICS);
    return ResponseEntity.ok(userService.getTenantUserStats(tenantKey, query));
  }

  @PutMapping("/{tenantKey}/members/{userId}/authorities")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Update tenant member authorities", description = "Full replacement of authorities for the tenant member.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Authorities updated"),
      @ApiResponse(responseCode = "400", description = "Validation error"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant or member not found")
  })
  public ResponseEntity<TenantDtos.MemberAuthoritiesResponse> updateMemberAuthorities(
      @PathVariable final String tenantKey,
      @PathVariable final UUID userId,
      @Valid @RequestBody final TenantDtos.AdminUpdateMemberAuthoritiesRequest request,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    final UUID actorId = UUID.fromString(jwt.getClaimAsString(JwtClaimNames.USER_ID));
    membershipService.updateMemberAuthorities(actorId, tenantKey, userId, request.authorities());
    var membership = membershipService.resolveMembership(userId, tenantKey);
    var authorities = membershipService.getAuthorities(membership.getId());
    return ResponseEntity.ok(new TenantDtos.MemberAuthoritiesResponse(userId, tenantKey, authorities));
  }

  @DeleteMapping("/{tenantKey}/members/{userId}")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(summary = "Remove member from tenant", description = "Deletes the membership of the user in this tenant.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Member removed"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Membership not found")
  })
  public ResponseEntity<Void> removeMember(
      @PathVariable final String tenantKey,
      @PathVariable final UUID userId,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    userService.deleteUser(userId, tenantKey);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{tenantKey}/members/{userId}/ban")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(
      summary = "Ban user from tenant",
      description = "Bans a user from the current tenant. The user will be logged out immediately and cannot log in to this tenant again until unbanned.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "User banned successfully"),
      @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — TENANT_OWNER or ADMIN required", content = @Content),
      @ApiResponse(responseCode = "404", description = "User or tenant not found", content = @Content)
  })
  public ResponseEntity<BanDtos.BanResponse> banTenantMember(
      @PathVariable final String tenantKey,
      @PathVariable final UUID userId,
      @RequestBody(required = false) BanDtos.CreateBanRequest request,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    final String actorId = jwt.getClaimAsString(JwtClaimNames.USER_ID);
    final BanDtos.BanResponse ban = banService.banUserTenant(userId, tenantKey, UUID.fromString(actorId), request != null ? request : new BanDtos.CreateBanRequest(null, null));
    return ResponseEntity.ok(ban);
  }

  @PostMapping("/{tenantKey}/members/{userId}/unban")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN')")
  @Operation(
      summary = "Unban user from tenant",
      description = "Unbans a user from the current tenant, allowing them to log in to this tenant again.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "User unbanned successfully"),
      @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — TENANT_OWNER or ADMIN required", content = @Content),
      @ApiResponse(responseCode = "404", description = "User or tenant not found", content = @Content)
  })
  public ResponseEntity<Void> unbanTenantMember(
      @PathVariable final String tenantKey,
      @PathVariable final UUID userId,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    final String actorId = jwt.getClaimAsString(JwtClaimNames.USER_ID);
    banService.unbanUserTenant(userId, tenantKey, UUID.fromString(actorId));
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{tenantKey}/members/{userId}/authorities")
  @PreAuthorize("hasAnyAuthority('TENANT_OWNER', 'ADMIN', 'MEMBER')")
  @Operation(summary = "Get tenant member authorities")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Authorities found"),
      @ApiResponse(responseCode = "401", description = "Unauthorized"),
      @ApiResponse(responseCode = "403", description = "Access denied"),
      @ApiResponse(responseCode = "404", description = "Tenant or member not found")
  })
  public ResponseEntity<TenantDtos.MemberAuthoritiesResponse> getMemberAuthorities(
      @PathVariable final String tenantKey,
      @PathVariable final UUID userId,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    final var membership = membershipService.resolveMembership(userId, tenantKey);
    final var authorities = membershipService.getAuthorities(membership.getId());
    return ResponseEntity.ok(new TenantDtos.MemberAuthoritiesResponse(userId, tenantKey, authorities));
  }

  @PostMapping("/{tenantKey}/members/{userId}/transfer-ownership")
  @PreAuthorize("hasAuthority('TENANT_OWNER')")
  @Operation(
      summary = "Transfer tenant ownership to another member",
      description = "Transfers ownership of the tenant to another member. The current owner will be downgraded to ADMIN.")
  @Parameter(name = "X-Tenant-ID", in = ParameterIn.HEADER, required = true,
             description = "8-char alphanumeric tenantKey (e.g. xk7f2b9a)")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Ownership transferred successfully"),
      @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
      @ApiResponse(responseCode = "403", description = "Access denied — TENANT_OWNER required", content = @Content),
      @ApiResponse(responseCode = "404", description = "User or tenant not found", content = @Content)
  })
  public ResponseEntity<TenantDtos.MemberAuthoritiesResponse> transferTenantOwnership(
      @PathVariable final String tenantKey,
      @PathVariable final UUID userId,
      @AuthenticationPrincipal final Jwt jwt) {
    final String tokenTenantId = jwt.getClaimAsString(JwtClaimNames.TENANT_ID);
    if (!Objects.equals(tenantKey, tokenTenantId)) {
      throw new TenantContextMismatchException("Tenant context mismatch");
    }
    final UUID actorId = UUID.fromString(jwt.getClaimAsString(JwtClaimNames.USER_ID));
    membershipService.transferOwnership(actorId, userId, tenantKey);
    final var membership = membershipService.resolveMembership(userId, tenantKey);
    final var authorities = membershipService.getAuthorities(membership.getId());
    return ResponseEntity.ok(new TenantDtos.MemberAuthoritiesResponse(userId, tenantKey, authorities));
  }
}
