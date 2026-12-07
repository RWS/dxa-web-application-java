package com.sdl.dxa.tridion;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Configuration
public class R2SpringConfiguration {

    private final JsonMapper jsonMapper;

    // Constructor injection: the Jackson 3 converter needs the mapper at construction time,
    // so it cannot be set later from an @Autowired field.
    public R2SpringConfiguration(@Qualifier("dxaR2ObjectMapper") JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Bean
    public RestTemplate modelServiceRestTemplate() {
        // Spring 7 replaces the default JSON converter for us -- no need to walk the
        // converter list looking for the one to swap out.
        return new RestTemplate(HttpMessageConverters.forClient()
                .registerDefaults()
                .withJsonConverter(dxaR2JacksonJsonHttpMessageConverter())
                .build());
    }

    @Bean
    public JacksonJsonHttpMessageConverter dxaR2JacksonJsonHttpMessageConverter() {
        // 7.0: the mapper is a constructor argument; there is no setObjectMapper(..)
        return new JacksonJsonHttpMessageConverter(jsonMapper);
    }
}
