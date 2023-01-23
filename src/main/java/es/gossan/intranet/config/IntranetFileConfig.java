package es.gossan.intranet.config;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Stream;

import javax.net.ssl.SSLContext;
import javax.servlet.Filter;
import javax.sql.DataSource;

import org.apache.commons.io.IOUtils;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContexts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus.Series;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.util.StringUtils;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.filter.CorsFilter;

import es.gossan.intranet.config.db.GossanProxyTransactionManager;
import es.gossan.intranet.core.Context;
import es.gossan.intranet.core.exceptions.RuleIOException;

@Configuration
@ImportResource(value = "config/intranet-db-config.xml", reader = GossanXmlBeanDefinitionReader.class)
public class IntranetFileConfig {

    @Autowired
    private Map<String, DataSource> datasourcesMap;

    @Autowired
    private DataSource securityDataSource;

    public IntranetFileConfig() {
        System.out.println("------------------ SpringJDBCConfig ------------------");
        System.out.println("------------------");
        System.out.println("------------------");
        System.out.println("------------------");
    }

    @Bean(name = "jdbcTemplateSecurity")
    public JdbcTemplate jdbcTemplateSecurity() {
        return new JdbcTemplate(securityDataSource);
    }

    @Bean(name = "jdbcTemplate")
    @Scope(value = BeanDefinition.SCOPE_PROTOTYPE)
    public JdbcTemplate getDataSource() {
        return new JdbcTemplate(datasourcesMap.get(Context.app.getProfile().getId()));
    }

    @Bean("transactionManager")
    public PlatformTransactionManager createTXManger() {
        return new GossanProxyTransactionManager(datasourcesMap, securityDataSource);
    }

    @Bean
    public RestTemplate restTemplate() {

        // accept all....
        SSLContext sslContext = null;
        try {
            sslContext = SSLContexts.custom().loadTrustMaterial(null, (cert, authType) -> true).build();
        } catch (Exception e) {
            e.printStackTrace();
        }
        SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE);

        Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory> create().register("https", sslsf)
                .register("http", new PlainConnectionSocketFactory()).build();

        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager(socketFactoryRegistry);
        CloseableHttpClient httpClient = HttpClients.custom().setSSLSocketFactory(sslsf).setConnectionManager(connectionManager).build();

        HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);

        RestTemplate restTemplate = new RestTemplate(requestFactory);

        restTemplate.setErrorHandler(new ResponseErrorHandler() {

            @Override
            public boolean hasError(ClientHttpResponse response) throws IOException {
                return response.getStatusCode().series() == Series.CLIENT_ERROR || response.getStatusCode().series() == Series.SERVER_ERROR;
            }

            @Override
            public void handleError(ClientHttpResponse response) throws IOException {
                if (response.getStatusCode() == org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY) {
                    throw new RuleIOException(IOUtils.toString(response.getBody(), "UTF-8"));
                }
                throw new IOException(String.valueOf(response.getRawStatusCode()));
            }
        });

        return restTemplate;
    }

    @Bean
    public FilterRegistrationBean<Filter> corsFilter() {
        FilterRegistrationBean<Filter> filterRegistrationBean = new FilterRegistrationBean<>();
        filterRegistrationBean.setFilter(new CorsFilter(request -> {
            String origin = request.getHeader(HttpHeaders.ORIGIN);

            if (!StringUtils.hasText(origin)) {
                // Not a CORS request.
                return null;
            }

            CorsConfiguration configuration = new CorsConfiguration();

            configuration.addAllowedOrigin(origin);

            String accessControlRequestHeaders = request.getHeader(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS);
            if (StringUtils.hasText(accessControlRequestHeaders)) {
                Stream.of(accessControlRequestHeaders.split(",")).map(String::trim).distinct().forEach(configuration::addAllowedHeader);
            }

            configuration.addExposedHeader("Content-Type");
            configuration.addExposedHeader("token_id");

            configuration.setAllowCredentials(false);

            configuration.setAllowedMethods(Arrays.asList("GET", "HEAD", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "TRACE"));

            return configuration;
        }));
        filterRegistrationBean.addUrlPatterns("/*");
        filterRegistrationBean.setOrder(Integer.MIN_VALUE); // Ensure first execution
        return filterRegistrationBean;
    }
}
