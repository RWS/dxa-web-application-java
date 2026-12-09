package com.sdl.dxa;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.sdl.dxa.api.datamodel.Constants;
import com.sdl.dxa.api.datamodel.DataModelSpringConfiguration;
import com.sdl.dxa.api.datamodel.json.ModelDataTypeIdResolver;
import com.sdl.dxa.api.datamodel.json.ModelDataTypeResolver;
import com.sdl.dxa.api.datamodel.json.Polymorphic;
import com.sdl.dxa.api.datamodel.json.PolymorphicObjectMixin;
import com.sdl.webapp.common.api.contextengine.ContextEngine;
import com.sdl.webapp.common.api.serialization.json.DxaViewModelJsonChainFilter;
import com.sdl.webapp.common.util.ApplicationContextHolder;
import com.sdl.webapp.common.util.InitializationUtils;
import com.sdl.webapp.common.views.AtomView;
import com.sdl.webapp.common.views.RssView;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.Ordered;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.web.servlet.View;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.view.BeanNameViewResolver;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.JstlView;
import org.springframework.web.servlet.view.UrlBasedViewResolver;
import org.springframework.web.servlet.view.json.JacksonJsonView;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.ser.FilterProvider;
import tools.jackson.databind.ser.std.SimpleFilterProvider;
import tools.jackson.databind.util.StdDateFormat;
import tools.jackson.datatype.joda.JodaModule;

import java.util.Locale;
import java.util.Objects;

import static com.sdl.webapp.common.api.serialization.json.DxaViewModelJsonChainFilter.FILTER_NAME;
import static com.sdl.webapp.common.util.InitializationUtils.traceBeanInitialization;
import static org.springframework.util.ClassUtils.forName;
import static org.springframework.util.ClassUtils.getDefaultClassLoader;

/**
 * <p>Entry point for Spring initialization for DXA Framework which also triggers initialization for default paths
 * for parts of DXA and modules.</p>
 * <p>If imported to a custom Spring context, fully initializes DXA.</p>
 */
@Configuration
@ComponentScan(basePackages = {"com.sdl.webapp", "com.sdl.dxa"})
@Slf4j
public class DxaSpringInitialization {

    @Value("${dxa.web.views.prefix}")
    private String viewResolverPrefix;

    @Value("${dxa.web.views.suffix}")
    private String viewResolverSuffix;

    @Value("${dxa.web.views.override.folder}")
    private String viewResolverOverride;

    @Bean
    public static PropertySourcesPlaceholderConfigurer placeholderConfigurer() {
        PropertySourcesPlaceholderConfigurer configurer = new PropertySourcesPlaceholderConfigurer();
        MutablePropertySources propertySources = new MutablePropertySources();
        propertySources.addLast(new PropertiesPropertySource("dxa.properties.merged", InitializationUtils.loadDxaProperties()));
        configurer.setPropertySources(propertySources);
        configurer.setNullValue("null");
        traceBeanInitialization(configurer);
        return configurer;
    }

    @Bean
    public ViewResolver forwardRedirectViewResolver() {
        UrlBasedViewResolver viewResolver = new UrlBasedViewResolver() {
            @Override
            public View resolveViewName(String viewName, @NonNull Locale locale) throws Exception {
                if (viewName.startsWith(FORWARD_URL_PREFIX) || viewName.startsWith(REDIRECT_URL_PREFIX)) {
                    return super.resolveViewName(viewName, locale);
                }
                return null;
            }
        };
        viewResolver.setViewClass(JstlView.class);
        viewResolver.setOrder(0);
        viewResolver.setPrefix(viewResolverPrefix);
        viewResolver.setSuffix(viewResolverSuffix);
        return viewResolver;
    }

    @Bean
    @Profile("!dxa.docs.enabled")
    public ViewResolver overrideDeviceContextualViewResolver() {
        UrlBasedViewResolver viewResolver = new ContextualDeviceUrlBasedViewResolver();
        viewResolver.setViewClass(OptionalJstlView.class);
        viewResolver.setOrder(10);
        viewResolver.setPrefix(viewResolverPrefix + viewResolverOverride);
        viewResolver.setSuffix(viewResolverSuffix);
        return viewResolver;
    }

    @Bean
    @Profile("!dxa.docs.enabled")
    public ViewResolver deviceContextualViewResolver() {
        UrlBasedViewResolver viewResolver = new ContextualDeviceUrlBasedViewResolver();
        viewResolver.setViewClass(OptionalJstlView.class);
        viewResolver.setOrder(20);
        viewResolver.setPrefix(viewResolverPrefix);
        viewResolver.setSuffix(viewResolverSuffix);
        return viewResolver;
    }

    @Bean
    public ViewResolver overrideViewResolver() {
        UrlBasedViewResolver viewResolver = new UrlBasedViewResolver();
        viewResolver.setViewClass(OptionalJstlView.class);
        viewResolver.setOrder(30);
        viewResolver.setPrefix(viewResolverPrefix + viewResolverOverride);
        viewResolver.setSuffix(viewResolverSuffix);
        return viewResolver;
    }


    @Bean
    public BeanNameViewResolver beanNameViewResolver() {
        BeanNameViewResolver resolver = new BeanNameViewResolver();
        resolver.setOrder(Ordered.LOWEST_PRECEDENCE - 10);
        traceBeanInitialization(resolver);
        return resolver;
    }

    @Bean(name = "rssFeedView")
    public RssView rssFeedView() {
        RssView rssView = new RssView();
        traceBeanInitialization(rssView);
        return rssView;
    }

    @Bean
    public ViewResolver fallbackViewResolver() {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setViewClass(JstlView.class);
        viewResolver.setPrefix(viewResolverPrefix);
        viewResolver.setSuffix(viewResolverSuffix);
        viewResolver.setOrder(Ordered.LOWEST_PRECEDENCE);
        return viewResolver;
    }

    @Bean(name = "atomFeedView")
    public AtomView atomFeedView() {
        AtomView atomView = new AtomView();
        traceBeanInitialization(atomView);
        return atomView;
    }

    @Bean(name = "jsonFeedView")
    public JacksonJsonView jsonFeedView() {
        JacksonJsonView jsonView = new JacksonJsonView();
        jsonView.setExtractValueFromSingleKeyModel(true);
        traceBeanInitialization(jsonView);
        return jsonView;
    }

    /**
     * Jackson 3: the mapper is immutable, so everything is configured on a {@link JsonMapper.Builder}.
     * Returns {@code JsonMapper} (a subtype of {@code ObjectMapper}) because Spring's Jackson 3
     * converters require the format-specific type.
     */
    @Bean
    @Primary
    public JsonMapper objectMapper() {
        final JsonMapper.Builder builder = JsonMapper.builder()
                .addModule(new JodaModule())
                .filterProvider(jsonFilterProvider())
                .defaultDateFormat(new StdDateFormat())
                .configure(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS, false)
                .propertyNamingStrategy(PropertyNamingStrategies.UPPER_CAMEL_CASE)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .changeDefaultPropertyInclusion(incl -> incl.withValueInclusion(JsonInclude.Include.NON_ABSENT))
                .changeDefaultPropertyInclusion(incl -> incl.withContentInclusion(JsonInclude.Include.NON_ABSENT));

        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(Polymorphic.class));
        scanner.findCandidateComponents(DataModelSpringConfiguration.class.getPackage().getName())
                .forEach(type -> {
                    try {
                        Class<?> aClass = forName(Objects.requireNonNull(type.getBeanClassName()), getDefaultClassLoader());
                        builder.addMixIn(aClass, PolymorphicObjectMixin.class);
                    } catch (ClassNotFoundException e) {
                        throw new RuntimeException("Class not found while mapping model data to typeIDs. Should never happen.", e);
                    }
                });
        builder.addMixIn(Object.class, PolymorphicObjectMixin.class);

        JsonTypeInfo.Value typeInfo = JsonTypeInfo.Value.construct(
                JsonTypeInfo.Id.CUSTOM,
                JsonTypeInfo.As.PROPERTY,
                Constants.DOLLAR_TYPE,
                null,   // defaultImpl
                true,   // idVisible
                null, // requireTypeIdForSubtypes
                null); // writeTypeIdForDefaultImpl

        ModelDataTypeResolver mapResolverBuilder = new ModelDataTypeResolver();
        builder.setDefaultTyping(mapResolverBuilder.init(typeInfo, new ModelDataTypeIdResolver()));

        JsonMapper objectMapper = builder.build();
        traceBeanInitialization(objectMapper);
        return objectMapper;
    }

    @Bean
    public FilterProvider jsonFilterProvider() {
        SimpleFilterProvider provider = new SimpleFilterProvider();
        return provider.addFilter(FILTER_NAME, dxaViewModelJsonChainFilter());
    }

    @Bean
    public DxaViewModelJsonChainFilter dxaViewModelJsonChainFilter() {
        return new DxaViewModelJsonChainFilter();
    }

    private static class ContextualDeviceUrlBasedViewResolver extends UrlBasedViewResolver {

        private String processDeviceFamily(String viewName) {
            ContextEngine contextEngine = ApplicationContextHolder.getContext().getBean(ContextEngine.class);
            String deviceFamily = contextEngine.getDeviceFamily();
            log.debug("Current device family is {}", deviceFamily);
            return "desktop".equals(deviceFamily) ? viewName : (viewName + "." + deviceFamily);
        }

        @Override
        public View resolveViewName(@NonNull String viewName, @NonNull Locale locale) throws Exception {
            return super.resolveViewName(processDeviceFamily(viewName), locale);
        }


    }

    private static class OptionalJstlView extends JstlView {

        @Override
        public boolean checkResource(@NonNull Locale locale) {
            assert this.getUrl() != null;
            boolean exists = ApplicationContextHolder.getContext().getResource(this.getUrl()).exists();
            if (exists) {
                log.debug("Found view in application context: {}", this.getUrl());
            }
            return exists;
        }
    }

    @Bean
    @Profile("!dxa.generictopic.disabled")
    public IshModuleInitializer ishModuleInitializer() {
	    return new IshModuleInitializer();
    }
}
