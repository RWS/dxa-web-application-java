package com.sdl.dxa.api.datamodel.model.unknown;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class UnknownModelDataDeserializer extends ValueDeserializer<UnknownModelData> {

    @Override
    public UnknownModelData deserialize(JsonParser p, DeserializationContext context) throws JacksonException {
        StringBuilder builder = new StringBuilder();
        deserializeFromStructure(p, context, builder);
        return new UnknownModelData(builder.toString());
    }

    private void deserializeFromStructure(JsonParser p, DeserializationContext context, StringBuilder builder) {
        // ok, start parsing a structure
        while (p.hasCurrentToken()) {
            JsonToken token = p.currentToken();

            // if the structure is finished, just return, no need to write end symbol which is added by caller
            if (token.isStructEnd()) {
                return;
            }

            // if we found a nested structure, let's parse it
            if (token.isStructStart()) {
                // but first we need to write its start token since this time we're a caller
                deserializeFromAny(p, builder, token);
                deserializeFromStructure(p, context, builder);
            }

            // and of course we parse the rest (fields, values and end symbols of nested structures)
            deserializeFromAny(p, builder, token);
        }
    }

    private void deserializeFromAny(JsonParser p, StringBuilder builder, JsonToken token) {
        // JSON always has quotes for field names and string constants
        boolean needToWrapWithQuotes = token == JsonToken.VALUE_STRING || token == JsonToken.PROPERTY_NAME;
        if (needToWrapWithQuotes) {
            builder.append("\"");
        }

        // whatever we got here, just write it as text
        builder.append(p.getString());

        if (needToWrapWithQuotes) {
            builder.append("\"");
        }

        // if we just parsed a field name, we always expect value after, so we need ":"
        if (token == JsonToken.PROPERTY_NAME) {
            builder.append(":");
        }

        // and we move the token to the next
        nextToken(p, builder);
    }

    private void nextToken(JsonParser p, StringBuilder builder) {
        // check is we need a comma between two tokens
        if (isCommaNeeded(p.currentToken(), p.nextToken())) {
            builder.append(",");
        }
    }

    private boolean isCommaNeeded(JsonToken previousToken, JsonToken nextToken) {
        // we need comma if we are in the middle of an object and next will be another field name
        if (!previousToken.isStructStart() && nextToken == JsonToken.PROPERTY_NAME) {
            return true;
        }

        // or if we are in array in the middle of values
        if (isValueToken(previousToken) && isValueToken(nextToken)) {
            return true;
        }

        // or we are in array in the middle of objects
        if (previousToken.isStructEnd() && nextToken.isStructStart()) {
            return true;
        }

        // or even the case when we're in array between a value and object (can happen for Object[] since Objects are polymorphic)
        //noinspection RedundantIfStatement
        if (isValueToken(previousToken) && nextToken.isStructStart()) {
            return true;
        }

        return false;
    }

    // no structure start/end and not a field
    private boolean isValueToken(JsonToken previousToken) {
        return !(previousToken.isStructEnd() || previousToken.isStructStart() || previousToken == JsonToken.PROPERTY_NAME);
    }
}
