package com.sdl.webapp.common.views;

import org.jspecify.annotations.NonNull;
import org.springframework.web.servlet.view.json.JacksonJsonView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

public class JsonView extends JacksonJsonView {

    public JsonView(JsonMapper jsonMapper) {
        super(jsonMapper);
        setModelKey("data");
    }

    @Override
    protected void renderMergedOutputModel(@NonNull Map<String, Object> model, @NonNull HttpServletRequest request, @NonNull HttpServletResponse response) throws Exception {
        // If manipulation of the page is needed, it can be performed here
        super.renderMergedOutputModel(model, request, response);
    }
}
