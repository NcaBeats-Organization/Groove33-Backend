package com.groove33.backend.common;

import com.groove33.backend.entity.User;
import com.groove33.backend.entity.UserProfile;

public final class SellerName {

    private SellerName() {
    }

    public static String of(User seller) {
        if (seller == null) return "Groove33";

        UserProfile profile = seller.getProfile();
        if (profile != null) {
            if (profile.getCompanyName() != null && !profile.getCompanyName().isBlank()) {
                return profile.getCompanyName().trim();
            }

            String name = ((profile.getFirstName() == null ? "" : profile.getFirstName()) + " "
                    + (profile.getLastName() == null ? "" : profile.getLastName())).trim();
            if (!name.isBlank()) return name;
        }

        return seller.getEmail();
    }
}
