package sh.corbie.mail;

import java.time.Duration;
import java.net.http.HttpClient;
import javax.net.ssl.SSLContext;

/**
 * Alias for {@link HttpMailClient} with the name commonly used for the HTTPS
 * submission transport.
 */
public final class HttpSubmissionClient extends HttpMailClient {

    private HttpSubmissionClient(HttpMailConfig config) {
        super(config);
    }

    /**
     * Creates a client from the given configuration.
     *
     * @param config the HTTPS submission configuration
     * @return a new client
     */
    public static HttpSubmissionClient connect(HttpMailConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config is required");
        }
        return new HttpSubmissionClient(config);
    }

    /**
     * Creates a client for the given base URL and credentials.
     *
     * @param baseUrl  the HTTPS submission base URL
     * @param username the submission credential username
     * @param secret   the submission credential secret
     * @return a new client
     */
    public static HttpSubmissionClient connect(String baseUrl, String username, String secret) {
        return connect(HttpMailConfig.builder()
                .baseUrl(baseUrl)
                .credentials(username, secret)
                .build());
    }

    /**
     * Creates a client builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds {@link HttpSubmissionClient} instances. */
    public static final class Builder extends HttpMailClient.Builder {

        private Builder() {
        }

        @Override
        public Builder baseUrl(String baseUrl) {
            super.baseUrl(baseUrl);
            return this;
        }

        @Override
        public Builder host(String host) {
            super.host(host);
            return this;
        }

        @Override
        public Builder port(int port) {
            super.port(port);
            return this;
        }

        @Override
        public Builder credentials(String username, String secret) {
            super.credentials(username, secret);
            return this;
        }

        @Override
        public Builder httpClient(HttpClient httpClient) {
            super.httpClient(httpClient);
            return this;
        }

        @Override
        public Builder sslContext(SSLContext sslContext) {
            super.sslContext(sslContext);
            return this;
        }

        @Override
        public Builder timeout(Duration timeout) {
            super.timeout(timeout);
            return this;
        }

        @Override
        public Builder requestTimeout(Duration timeout) {
            super.requestTimeout(timeout);
            return this;
        }

        /**
         * Builds the client.
         *
         * @return the configured client
         */
        @Override
        public HttpSubmissionClient build() {
            return new HttpSubmissionClient(config.build());
        }
    }
}
