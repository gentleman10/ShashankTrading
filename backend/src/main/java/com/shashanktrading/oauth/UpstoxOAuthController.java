package com.shashanktrading.oauth;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/oauth/upstox")
public class UpstoxOAuthController {

    private final UpstoxOAuthService upstoxOAuthService;

    public UpstoxOAuthController(UpstoxOAuthService upstoxOAuthService) {
        this.upstoxOAuthService = upstoxOAuthService;
    }

    @GetMapping("/authorize-url")
    public Map<String, String> authorizeUrl(@RequestParam(required = false) String state) {
        return Map.of("url", upstoxOAuthService.buildAuthorizeUrl(state));
    }

    /**
     * Browser redirect target after Upstox login; kept public (no API key) so the redirect works from the vendor page.
     */
    @GetMapping(value = "/callback", produces = MediaType.TEXT_PLAIN_VALUE)
    public String callback(@RequestParam String code, @RequestParam(required = false) String state) {
        upstoxOAuthService.handleAuthorizationCode(code);
        return "Upstox connected successfully. You can close this window.";
    }
}
