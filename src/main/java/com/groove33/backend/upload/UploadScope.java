package com.groove33.backend.upload;

import com.groove33.backend.entity.Role;

import java.util.Set;

public enum UploadScope {
    PRODUCT_COVER("products/covers", 10L * 1024 * 1024, Set.of(Role.ADMIN, Role.VENDEDOR)),
    CATEGORY_IMAGE("categories", 10L * 1024 * 1024, Set.of(Role.ADMIN)),
    BLOG_COVER("blogs/covers", 10L * 1024 * 1024, Set.of(Role.ADMIN));

    private final String prefix;
    private final long maxBytes;
    private final Set<Role> roles;

    UploadScope(String prefix, long maxBytes, Set<Role> roles) {
        this.prefix = prefix;
        this.maxBytes = maxBytes;
        this.roles = roles;
    }

    public String prefix() {
        return prefix;
    }

    public long maxBytes() {
        return maxBytes;
    }

    public boolean allows(Role role) {
        return role != null && roles.contains(role);
    }
}
