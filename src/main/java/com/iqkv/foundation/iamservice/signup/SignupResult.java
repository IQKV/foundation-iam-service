package com.iqkv.foundation.iamservice.signup;

import java.util.List;

import com.iqkv.foundation.iamservice.membership.TenantMembership;
import com.iqkv.foundation.iamservice.tenant.Tenant;
import com.iqkv.foundation.iamservice.user.User;

/**
 * Encapsulates the result of a signup operation, containing the created/resolved
 * user, tenant, membership, and granted authorities.
 */
public record SignupResult(
    User user,
    Tenant tenant,
    TenantMembership membership,
    List<String> authorities
) {
}
