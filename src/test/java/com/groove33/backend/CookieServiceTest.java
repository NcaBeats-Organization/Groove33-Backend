package com.groove33.backend;

import com.groove33.backend.config.AppProperties;
import com.groove33.backend.security.CookieService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CookieServiceTest {

    @Test
    void usesLaxAndStrictByDefault() {
        CookieService service = new CookieService(new AppProperties());
        MockHttpServletResponse response = new MockHttpServletResponse();

        service.addAuthCookies(response, "access", "refresh");

        List<String> cookies = response.getHeaders("Set-Cookie").stream().toList();
        assertThat(cookies).hasSize(2);
        assertThat(cookies.get(0)).contains("SameSite=Lax");
        assertThat(cookies.get(1)).contains("SameSite=Strict");
    }

    @Test
    void usesConfiguredSameSiteForCrossSiteDeployments() {
        AppProperties properties = new AppProperties();
        properties.getCookie().setSecure(true);
        properties.getCookie().setAccessSameSite("None");
        properties.getCookie().setRefreshSameSite("none");

        MockHttpServletResponse response = new MockHttpServletResponse();
        new CookieService(properties).addAuthCookies(response, "access", "refresh");

        List<String> cookies = response.getHeaders("Set-Cookie").stream().toList();
        assertThat(cookies).allMatch(cookie -> cookie.contains("SameSite=None"));
        assertThat(cookies).allMatch(cookie -> cookie.contains("Secure"));
    }
}
