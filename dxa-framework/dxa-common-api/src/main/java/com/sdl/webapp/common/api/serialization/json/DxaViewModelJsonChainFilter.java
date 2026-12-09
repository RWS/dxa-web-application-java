package com.sdl.webapp.common.api.serialization.json;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ser.PropertyWriter;
import tools.jackson.databind.ser.std.SimpleBeanPropertyFilter;
import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * Chains filters of class {@link DxaViewModelJsonPropertyFilter}.
 */
public final class DxaViewModelJsonChainFilter extends SimpleBeanPropertyFilter {

    /**
     * Name of the filter in {@link ObjectMapper} configuration.
     */
    public static final String FILTER_NAME = "ViewModelFilter";

    @Autowired
    private List<DxaViewModelJsonPropertyFilter> filters;

    @Override
    protected boolean include(final PropertyWriter writer) {
        return filters == null || writer == null || !Iterables.any(filters, new Predicate<DxaViewModelJsonPropertyFilter>() {
            @Override
            public boolean apply(DxaViewModelJsonPropertyFilter input) {
                return !input.include(writer);
            }
        });
    }
}
