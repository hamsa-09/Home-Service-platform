package com.hashedin.huSpark.config;

import com.hashedin.huSpark.service.AppUserDetailsService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * Provides lightweight fallback beans used in sliced test contexts (WebMvcTest) where the
 * real service implementations are not loaded. Registered only when AppUserDetailsService
 * is missing to avoid conflicting with the real implementation.
 */
@Configuration
public class TestFallbackConfig {

    @Bean
    @ConditionalOnMissingBean(AppUserDetailsService.class)
    public AppUserDetailsService fallbackAppUserDetailsService() {
        return new AppUserDetailsService() {
            @Override
            public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
                throw new UsernameNotFoundException("Fallback user details - no users available in test slice");
            }
        };
    }
}
