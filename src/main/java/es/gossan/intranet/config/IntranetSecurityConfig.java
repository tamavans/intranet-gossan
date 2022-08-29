package es.gossan.intranet.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.BeanIds;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import es.gossan.intranet.config.sec.AuthenticationFixedTokenFilter;
import es.gossan.intranet.config.sec.AuthenticationTokenFilter;
import es.gossan.intranet.config.sec.AuthenticationURLTokenFilter;
import es.gossan.intranet.config.sec.UnAuthenticationEntryPoint;

@Configuration
@EnableWebSecurity
public class IntranetSecurityConfig {

    @Autowired
    private UnAuthenticationEntryPoint unauthorizedHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Configuration
    @Order(1)
    class WebInternalSecurityConfig extends WebSecurityConfigurerAdapter {

        @Override
        protected void configure(HttpSecurity http) throws Exception {

            http.antMatcher(AuthenticationFixedTokenFilter.INTERNAL_PATH_MATCHER)

                    .cors().disable().csrf().disable()
                    // don't create session
                    .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)

                    .and().exceptionHandling().authenticationEntryPoint(unauthorizedHandler).accessDeniedPage("/403")

                    .and()

                    .authorizeRequests()

                    .antMatchers(AuthenticationFixedTokenFilter.INTERNAL_PATH_MATCHER).authenticated().and()
                    .addFilterBefore(authenticationFixedTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        }

        @Bean
        public AuthenticationFixedTokenFilter authenticationFixedTokenFilter() throws Exception {
            return new AuthenticationFixedTokenFilter();
        }

    }

    @Order(2)
    @Configuration
    class WebURLSecurityConfig extends WebSecurityConfigurerAdapter {

        @Override
        protected void configure(HttpSecurity http) throws Exception {

            http.antMatcher(AuthenticationURLTokenFilter.DOWNLOAD_PATH_MATCHER)

                    .cors().disable().csrf().disable()
                    // don't create session
                    .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)

                    .and().exceptionHandling().authenticationEntryPoint(unauthorizedHandler).accessDeniedPage("/403")

                    .and()

                    .authorizeRequests()

                    .antMatchers(AuthenticationURLTokenFilter.DOWNLOAD_PATH_MATCHER).authenticated()

                    .and().addFilterBefore(authenticationURLTokenFilter(), UsernamePasswordAuthenticationFilter.class);
        }

        @Bean
        public AuthenticationURLTokenFilter authenticationURLTokenFilter() throws Exception {
            return new AuthenticationURLTokenFilter();
        }
    }

    @Order(3)
    @Configuration
    class DefaultConfig extends WebSecurityConfigurerAdapter {

        @Override
        protected void configure(HttpSecurity http) throws Exception {

            http.requiresChannel(channel -> channel.anyRequest().requiresSecure());

            http.antMatcher("/**").cors().disable().csrf().disable()
                    // don't create session
                    .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)

                    .and().exceptionHandling().authenticationEntryPoint(unauthorizedHandler).accessDeniedPage("/403")

                    .and().authorizeRequests()

                    // error pages
                    .antMatchers("/403").permitAll()

                    .antMatchers("/401").permitAll()

                    .antMatchers("/error").permitAll()

                    // info
                    .antMatchers("/").permitAll()

                    .antMatchers("/version").permitAll()

                    // app url
                    .antMatchers(HttpMethod.POST, "/login/").permitAll()

                    .antMatchers(HttpMethod.POST, "/login/**").permitAll()

                    .antMatchers(HttpMethod.POST, "/recuperarPasswd/").permitAll()

                    .antMatchers(HttpMethod.POST, "/recuperarPasswd/**").permitAll()

                    .antMatchers(HttpMethod.POST, "/recuperarPasswdDNI/").permitAll()

                    .antMatchers(HttpMethod.POST, "/recuperarPasswdDNI/**").permitAll()

                    .antMatchers(HttpMethod.POST, "/recepcion_rs/**").permitAll()

                    .antMatchers(HttpMethod.GET, "/assets/**").permitAll()

                    .antMatchers(HttpMethod.GET, "/*.html").permitAll()

                    .anyRequest().authenticated();

            // Custom JWT based security filter
            http.addFilterBefore(authenticationTokenFilterBean(), UsernamePasswordAuthenticationFilter.class).headers().cacheControl();
        }

        @Bean
        public AuthenticationTokenFilter authenticationTokenFilterBean() throws Exception {
            return new AuthenticationTokenFilter();
        }

        @Bean(name = BeanIds.AUTHENTICATION_MANAGER)
        @Override
        public AuthenticationManager authenticationManagerBean() throws Exception {
            return super.authenticationManagerBean();
        }

    }

}