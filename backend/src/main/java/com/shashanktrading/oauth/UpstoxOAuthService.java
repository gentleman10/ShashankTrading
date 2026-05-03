package com.shashanktrading.oauth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shashanktrading.account.BrokerAccountService;
import com.shashanktrading.broker.BrokerException;
import com.shashanktrading.config.UpstoxProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class UpstoxOAuthService {

    private final WebClient webClient;
    private final UpstoxProperties props;
    private final ObjectMapper objectMapper;
    private final BrokerAccountService brokerAccountService;

    public UpstoxOAuthService(
            WebClient webClient,
            UpstoxProperties props,
            ObjectMapper objectMapper,
            BrokerAccountService brokerAccountService) {
        this.webClient = webClient;
        this.props = props;
        this.objectMapper = objectMapper;
        this.brokerAccountService = brokerAccountService;
    }

    public String buildAuthorizeUrl(String state) {
        if (props.clientId() == null || props.clientId().isBlank()) {
            throw new BrokerException("CONFIG", "UPSTOX_CLIENT_ID / app.upstox.client-id is not set");
        }
        String redirect = URLEncoder.encode(props.redirectUri(), StandardCharsets.UTF_8);
        String cid = URLEncoder.encode(props.clientId(), StandardCharsets.UTF_8);
        String st = state != null && !state.isBlank()
                ? "&state=" + URLEncoder.encode(state, StandardCharsets.UTF_8)
                : "";
        return props.authBaseUrl()
                + "/v2/login/authorization/dialog?response_type=code&client_id="
                + cid
                + "&redirect_uri="
                + redirect
                + st;
    }

    public void handleAuthorizationCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BrokerException("OAUTH_CODE", "Missing authorization code");
        }
        if (props.clientSecret() == null || props.clientSecret().isBlank()) {
            throw new BrokerException("CONFIG", "UPSTOX_CLIENT_SECRET / app.upstox.client-secret is not set");
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("code", code);
        form.add("client_id", props.clientId());
        form.add("client_secret", props.clientSecret());
        form.add("redirect_uri", props.redirectUri());
        form.add("grant_type", "authorization_code");

        try {
            String raw = webClient.post()
                    .uri(props.authBaseUrl() + "/v2/login/authorization/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(BodyInserters.fromFormData(form))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode root = objectMapper.readTree(raw);
            if ("error".equalsIgnoreCase(root.path("status").asText())) {
                throw new BrokerException(
                        "UPSTOX_OAUTH_ERROR",
                        root.path("message").asText(root.path("errors").toString()));
            }
            JsonNode data = root.has("data") && root.get("data").isObject() ? root.get("data") : root;
            String access = text(data, "access_token");
            if (access == null) {
                throw new BrokerException("UPSTOX_TOKEN", "Token response missing access_token: " + raw);
            }
            String refresh = text(data, "refresh_token");
            Integer expiresIn = data.has("expires_in") && data.get("expires_in").canConvertToInt()
                    ? data.get("expires_in").asInt()
                    : null;

            brokerAccountService.upsertUpstoxTokens(access, refresh, expiresIn);
        } catch (WebClientResponseException e) {
            throw new BrokerException(
                    "UPSTOX_OAUTH_HTTP",
                    "Token exchange failed HTTP " + e.getStatusCode().value() + ": "
                            + e.getResponseBodyAsString(StandardCharsets.UTF_8),
                    e);
        } catch (BrokerException e) {
            throw e;
        } catch (Exception e) {
            throw new BrokerException("UPSTOX_OAUTH", e.getMessage(), e);
        }
    }

    private static String text(JsonNode n, String field) {
        if (n == null || !n.has(field) || n.get(field).isNull()) {
            return null;
        }
        String v = n.get(field).asText();
        return v.isBlank() ? null : v;
    }
}
