package com.groove33.backend.mapper;

import com.groove33.backend.dto.response.AdminUserResponse;
import com.groove33.backend.dto.response.UserResponse;
import com.groove33.backend.entity.Address;
import com.groove33.backend.entity.User;
import com.groove33.backend.entity.UserProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    @Mapping(target = "id", source = "user.id")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "role", source = "user.role")
    @Mapping(target = "createdAt", source = "user.createdAt")
    @Mapping(target = "profileCompleted", source = "user.profileCompleted")
    @Mapping(target = "firstName", source = "profile.firstName")
    @Mapping(target = "lastName", source = "profile.lastName")
    @Mapping(target = "name", expression = "java(displayName(user, profile))")
    @Mapping(target = "run", source = "profile.run")
    @Mapping(target = "picture", source = "profile.avatarUrl")
    @Mapping(target = "newsletterOptIn", expression = "java(profile == null || profile.isNewsletterOptIn())")
    @Mapping(target = "priceAlertsOptIn", expression = "java(profile != null && profile.isPriceAlertsOptIn())")
    @Mapping(target = "authProvider", source = "authProvider")
    UserResponse toResponse(User user, UserProfile profile, String authProvider);

    @Mapping(target = "id", source = "user.id")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "role", source = "user.role")
    @Mapping(target = "active", source = "user.active")
    @Mapping(target = "profileCompleted", source = "user.profileCompleted")
    @Mapping(target = "createdAt", source = "user.createdAt")
    @Mapping(target = "run", source = "profile.run")
    @Mapping(target = "firstName", source = "profile.firstName")
    @Mapping(target = "lastName", source = "profile.lastName")
    @Mapping(target = "companyName", source = "profile.companyName")
    @Mapping(target = "phone", source = "profile.phone")
    @Mapping(target = "address", source = "address.street")
    @Mapping(target = "regionId", source = "address.comuna.region.id")
    @Mapping(target = "regionName", source = "address.comuna.region.name")
    @Mapping(target = "comunaId", source = "address.comuna.id")
    @Mapping(target = "comunaName", source = "address.comuna.name")
    @Mapping(target = "newsletterOptIn", expression = "java(profile == null || profile.isNewsletterOptIn())")
    @Mapping(target = "priceAlertsOptIn", expression = "java(profile != null && profile.isPriceAlertsOptIn())")
    AdminUserResponse toAdminResponse(User user, UserProfile profile, Address address);

    default String displayName(User user, UserProfile profile) {
        if (profile != null && profile.getFirstName() != null && !profile.getFirstName().isBlank()) {
            return (profile.getFirstName() + " " + (profile.getLastName() == null ? "" : profile.getLastName())).trim();
        }
        return user.getEmail();
    }
}
