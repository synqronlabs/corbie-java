package sh.corbie.mail;

import sh.corbie.mail.internal.Java8;

import java.net.URI;
import java.time.Duration;
import java.util.Locale;
import javax.net.ssl.SSLContext;
import okhttp3.OkHttpClient;

/**
 * Immutable configuration for an {@link HttpMailClient}.
 */
public final class HttpMailConfig {
    /** Path of the Corbie HTTPS submission endpoint. */
    public static final String MESSAGES_PATH = "/v1/messages";
    /** Default port when configured with a host instead of a base URL. */
    public static final int DEFAULT_PORT = 443;
    /** Default overall request timeout, longer than the server's ten-minute upload bound. */
    public static final Duration DEFAULT_TIMEOUT = Duration.ofMinutes(11);

    private final String endpoint;
    private final String username;
    private final String secret;
    private final OkHttpClient httpClient;
    private final SSLContext sslContext;
    private final Duration timeout;

    private HttpMailConfig(Builder builder) {
        if (builder.baseUrl != null && !Java8.isBlank(builder.baseUrl)
                && builder.host != null && !Java8.isBlank(builder.host)) {
            throw new IllegalArgumentException("use either baseUrl or host, not both");
        }
        if (builder.username == null || Java8.isBlank(builder.username)
                || builder.secret == null || builder.secret.isEmpty()) {
            throw new IllegalArgumentException("credentials are required");
        }
        this.endpoint = resolveEndpoint(builder.baseUrl, builder.host, builder.port);
        this.username = builder.username;
        this.secret = builder.secret;
        this.httpClient = builder.httpClient;
        this.sslContext = builder.sslContext;
        this.timeout = builder.timeout;
    }

    /** Creates a new configuration builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** the resolved HTTPS submission endpoint, including the messages path */
    public String endpoint() {
        return endpoint;
    }

    /** the submission credential username */
    public String username() {
        return username;
    }

    /** the submission credential secret */
    public String secret() {
        return secret;
    }

    /** the custom HTTP client, or {@code null} when the client builds a default one */
    public OkHttpClient httpClient() {
        return httpClient;
    }

    /** the TLS context used when building the default HTTP client, or {@code null} */
    public SSLContext sslContext() {
        return sslContext;
    }

    /** the overall request timeout */
    public Duration timeout() {
        return timeout;
    }

    private static String resolveEndpoint(String rawBaseUrl, String rawHost, Integer configuredPort) {
        String base = rawBaseUrl == null ? "" : rawBaseUrl.trim();
        String host = rawHost == null ? "" : rawHost.trim();
        if (base.isEmpty() && host.isEmpty()) {
            throw new IllegalArgumentException(
                    "HTTP submission base URL is required (use baseUrl(...) or host(...))");
        }
        if (base.isEmpty()) {
            if (host.contains("://")) {
                throw new IllegalArgumentException("invalid HTTP submission host \"" + host + "\"");
            }
            int port = configuredPort == null ? DEFAULT_PORT : configuredPort;
            if (port <= 0 || port > 65535) {
                throw new IllegalArgumentException("invalid server port " + port);
            }
            String authority;
            if (host.startsWith("[") && host.endsWith("]")) {
                authority = host;
            } else if (host.indexOf(':') >= 0) {
                authority = "[" + host + "]";
            } else {
                authority = host;
            }
            if (port != DEFAULT_PORT) {
                authority = authority + ":" + port;
            }
            base = "https://" + authority;
        }

        URI uri;
        try {
            uri = URI.create(base);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("invalid HTTP submission base URL: " + e.getMessage(), e);
        }
        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("https") || scheme.equalsIgnoreCase("http"))) {
            throw new IllegalArgumentException("HTTP submission base URL must use http or https");
        }
        String authority = uri.getRawAuthority();
        if (authority == null || authority.isEmpty()) {
            throw new IllegalArgumentException("HTTP submission base URL must include a host");
        }
        String path = uri.getRawPath() == null ? "" : uri.getRawPath();
        while (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        if (!path.endsWith(MESSAGES_PATH)) {
            path = path + MESSAGES_PATH;
        }
        String query = uri.getRawQuery();
        return scheme.toLowerCase(Locale.ROOT) + "://" + authority + path
                + (query == null || query.isEmpty() ? "" : "?" + query);
    }

    /** Builds {@link HttpMailConfig} instances. */
    public static final class Builder {
        private String baseUrl;
        private String host;
        private Integer port;
        private String username;
        private String secret;
        private OkHttpClient httpClient;
        private SSLContext sslContext;
        private Duration timeout = DEFAULT_TIMEOUT;

        private Builder() {
        }

        /**
         * Sets the HTTPS submission base URL.
         *
         * @param baseUrl the base URL
         * @return this builder
         */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * Sets the submission server host.
         *
         * @param host the server host
         * @return this builder
         */
        public Builder host(String host) {
            this.host = host;
            return this;
        }

        /**
         * Sets the submission server port.
         *
         * @param port the port, between 1 and 65535
         * @return this builder
         */
        public Builder port(int port) {
            this.port = port;
            return this;
        }

        /**
         * Sets the required submission credential.
         *
         * @param username the credential username
         * @param secret the credential secret
         * @return this builder
         */
        public Builder credentials(String username, String secret) {
            this.username = username;
            this.secret = secret;
            return this;
        }

        /**
         * Sets a custom HTTP client.
         *
         * @param httpClient the HTTP client; must not be {@code null}
         * @return this builder
         */
        public Builder httpClient(OkHttpClient httpClient) {
            if (httpClient == null) {
                throw new IllegalArgumentException("HTTP client must not be null");
            }
            this.httpClient = httpClient;
            return this;
        }

        /**
         * Sets the TLS context used to build the default HTTP client.
         *
         * @param sslContext the TLS context, or {@code null} for the JVM default
         * @return this builder
         */
        public Builder sslContext(SSLContext sslContext) {
            this.sslContext = sslContext;
            return this;
        }

        /**
         * Sets the overall request timeout.
         *
         * @param timeout the timeout; must be positive
         * @return this builder
         */
        public Builder timeout(Duration timeout) {
            if (timeout == null || timeout.isZero() || timeout.isNegative()) {
                throw new IllegalArgumentException("timeout must be positive");
            }
            this.timeout = timeout;
            return this;
        }

        /**
         * Alias for {@link #timeout(Duration)}.
         *
         * @param timeout the timeout; must be positive
         * @return this builder
         */
        public Builder requestTimeout(Duration timeout) {
            return timeout(timeout);
        }

        /**
         * Builds the configuration.
         *
         * @return the configured HTTPS submission options
         */
        public HttpMailConfig build() {
            if (port != null && (port <= 0 || port > 65535)) {
                throw new IllegalArgumentException("port must be between 1 and 65535");
            }
            return new HttpMailConfig(this);
        }
    }
}
