package com.sdl.webapp.common.impl;

import com.sdl.webapp.common.impl.interceptor.StaticContentInterceptor;
import com.sdl.webapp.common.impl.interceptor.ThreadLocalInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.converter.*;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import tools.jackson.databind.json.JsonMapper;

import java.util.Collections;

@Configuration
@EnableWebMvc
@ComponentScan("com.sdl.webapp.common.impl")
public class SpringConfiguration implements WebMvcConfigurer {

    @Autowired
    private JsonMapper objectMapper;

    @Autowired(required = false)
    private StaticContentInterceptor staticContentInterceptor = null;

    @Autowired
    private ThreadLocalInterceptor threadLocalInterceptor = null;

    /**
     * {@inheritDoc}
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        if(staticContentInterceptor != null) {
            registry.addInterceptor(staticContentInterceptor);
        }
        registry.addInterceptor(threadLocalInterceptor);
    }

    @Override
    public void configureMessageConverters(HttpMessageConverters.ServerBuilder builder) {
        builder.withJsonConverter(mappingJacksonJsonHttpMessageConverter())
                .withStringConverter(getStringHttpMessageConverter());
    }

    @Bean
    public StringHttpMessageConverter getStringHttpMessageConverter() {
        StringHttpMessageConverter stringConverter = new StringHttpMessageConverter();
        stringConverter.setWriteAcceptCharset(false);
        return stringConverter;
    }

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();
        cacheManager.setCaches(Collections.singletonList(new ConcurrentMapCache("default")));
        return cacheManager;
    }

    @Bean
    @Profile("!dxa.docs.enabled")
    public StaticContentInterceptor createStaticContentInterceptor() {
        return new StaticContentInterceptor();
    }

    @Bean
    public ThreadLocalInterceptor createThreadLocalInterceptor() {
        return new ThreadLocalInterceptor();
    }

    @Bean
    public JacksonJsonHttpMessageConverter mappingJacksonJsonHttpMessageConverter() {
        return new JacksonJsonHttpMessageConverter(objectMapper);
    }
}
