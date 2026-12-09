package com.sdl.dxa.api.datamodel.json;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.sdl.dxa.api.datamodel.model.unknown.UnknownModelData;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.type.WritableTypeId;
import tools.jackson.databind.*;
import tools.jackson.databind.introspect.MixInResolver;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.NamedType;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;
import tools.jackson.databind.jsontype.TypeDeserializer;
import tools.jackson.databind.jsontype.TypeIdResolver;
import tools.jackson.databind.jsontype.TypeResolverBuilder;
import tools.jackson.databind.jsontype.TypeSerializer;
import tools.jackson.databind.jsontype.impl.AsPropertyTypeDeserializer;
import tools.jackson.databind.jsontype.impl.AsPropertyTypeSerializer;
import tools.jackson.databind.jsontype.impl.StdTypeResolverBuilder;

import java.util.Collection;

import static tools.jackson.databind.type.TypeFactory.unknownType;
import static com.google.common.primitives.Primitives.isWrapperType;

/**
 * {@link TypeResolverBuilder} for handling DXA-specific polymorphic logic. Handles type information for {@code java.lang.Object} in JSON.
 */
@Slf4j
public class ModelDataTypeResolver extends StdTypeResolverBuilder {

    public ModelDataTypeResolver() {
        super(JsonTypeInfo.Id.CUSTOM, JsonTypeInfo.As.PROPERTY, null, null);
    }

    @Override
    public TypeSerializer buildTypeSerializer(SerializationContext context, JavaType baseType, Collection<NamedType> subtypes) {
        return useForType(baseType, context) ?
                (_includeAs == JsonTypeInfo.As.PROPERTY ?
                        buildModelDataTypeSerializer(context, baseType, subtypes) :
                        super.buildTypeSerializer(context, baseType, subtypes)) :
                null;
    }

    @Override
    public TypeDeserializer buildTypeDeserializer(DeserializationContext context, JavaType baseType, Collection<NamedType> subtypes) {
        return useForType(baseType, context) ?
                (_includeAs == JsonTypeInfo.As.PROPERTY ?
                        buildModelDataTypeDeserializer(context, baseType, subtypes)
                        : super.buildTypeDeserializer(context, baseType, subtypes)) :
                null;
    }

    @Override
    public StdTypeResolverBuilder withDefaultImpl(Class<?> defaultImpl) {
        return new ModelDataTypeResolver();
    }

    private boolean useForType(JavaType t, DatabindContext context) {
        MixInResolver mixInResolver = context.getConfig();
        Class<?> mixin = mixInResolver.findMixInClassFor(t.getRawClass());
        return mixin != null && PolymorphicObjectMixin.class.isAssignableFrom(mixin);
    }

    @NotNull
    private TypeDeserializer buildModelDataTypeDeserializer(DeserializationContext context, JavaType baseType, Collection<NamedType> subtypes) {
        TypeIdResolver idRes = idResolver(context, baseType, getTypeValidator(), subtypes, false, true);
        JavaType defaultImpl = context.getTypeFactory()
                .constructSpecializedType(unknownType(), UnknownModelData.class);
        return new AsPropertyTypeDeserializer(baseType, idRes, _typeProperty, _typeIdVisible, defaultImpl,
                JsonTypeInfo.As.PROPERTY, _strictTypeIdHandling(context, baseType));
    }

    private TypeSerializer buildModelDataTypeSerializer(SerializationContext context, JavaType baseType, Collection<NamedType> subtypes) {
        TypeIdResolver idRes = idResolver(context, baseType, getTypeValidator(), subtypes, true, false);
        return new DxaAsPropertyTypeSerializer(idRes);
    }

    private class DxaAsPropertyTypeSerializer extends AsPropertyTypeSerializer {

        DxaAsPropertyTypeSerializer(TypeIdResolver idRes) {
            super(idRes, null, ModelDataTypeResolver.this._typeProperty, null);
        }

        @Override
        public WritableTypeId writeTypePrefix(JsonGenerator g, SerializationContext context, WritableTypeId idMetadata) {
            return isWrapperType(idMetadata.forValue.getClass()) ? idMetadata : super.writeTypePrefix(g, context, idMetadata);
        }

        @Override
        public WritableTypeId writeTypeSuffix(JsonGenerator g, SerializationContext context, WritableTypeId idMetadata) {
            return isWrapperType(idMetadata.forValue.getClass()) ? idMetadata : super.writeTypeSuffix(g, context, idMetadata);
        }
    }

    private PolymorphicTypeValidator getTypeValidator() {
        return BasicPolymorphicTypeValidator.builder()
                .allowIfSubType("com.sdl.dxa")
                .build();
    }
}