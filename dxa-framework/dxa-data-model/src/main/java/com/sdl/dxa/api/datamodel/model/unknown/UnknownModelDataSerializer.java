package com.sdl.dxa.api.datamodel.model.unknown;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.jsontype.TypeSerializer;

public class UnknownModelDataSerializer extends ValueSerializer<UnknownModelData> {

    @Override
    public void serialize(UnknownModelData value, JsonGenerator gen, SerializationContext context) throws JacksonException {
        gen.writeStartObject(value);
        gen.writeRaw(value.getContent());
        gen.writeEndObject();
    }

    @Override
    public void serializeWithType(UnknownModelData value, JsonGenerator gen, SerializationContext context, TypeSerializer typeSer) throws JacksonException {
        this.serialize(value, gen, context);
    }
}
