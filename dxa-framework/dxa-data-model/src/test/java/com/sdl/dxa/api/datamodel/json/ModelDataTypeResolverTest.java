package com.sdl.dxa.api.datamodel.json;

import tools.jackson.databind.*;
import tools.jackson.databind.introspect.JacksonAnnotationIntrospector;
import tools.jackson.databind.jsontype.*;
import tools.jackson.databind.type.SimpleType;
import tools.jackson.databind.type.TypeFactory;
import com.sdl.dxa.api.datamodel.model.SitemapItemModelData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collection;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class ModelDataTypeResolverTest {

    @Mock
    private DeserializationConfig deserializationConfig;

    @Mock
    private SerializationConfig serializationConfig;

    @Mock
    private DeserializationContext deserializationContext;

    @Mock
    private SerializationContext serializationContext;

    private final ModelDataTypeResolver resolver = new ModelDataTypeResolver() {
        @Override
        protected TypeIdResolver idResolver(DatabindContext context, JavaType baseType,
                                            PolymorphicTypeValidator subtypeValidator,
                                            Collection<NamedType> subtypes,
                                            boolean forSer, boolean forDeser) {
            return new ModelDataTypeIdResolver();
        }
    };

    @BeforeEach
    public void init() {
        lenient().doReturn(deserializationConfig).when(deserializationContext).getConfig();
        lenient().doReturn(serializationConfig).when(serializationContext).getConfig();

        lenient().doReturn(TypeFactory.createDefaultInstance()).when(deserializationContext).getTypeFactory();
        lenient().doReturn(new JacksonAnnotationIntrospector()).when(deserializationContext).getAnnotationIntrospector();

        lenient().doReturn(null).when(deserializationConfig).findMixInClassFor(any());
        lenient().doReturn(DummyInterface.class).when(deserializationConfig).findMixInClassFor(eq(ModelDataTypeResolver.class));
        lenient().doReturn(PolymorphicObjectMixin.class).when(deserializationConfig).findMixInClassFor(eq(Object.class));
        lenient().doReturn(PolymorphicObjectMixin.class).when(deserializationConfig).findMixInClassFor(eq(SitemapItemModelData.class));

        lenient().doReturn(null).when(serializationConfig).findMixInClassFor(any());
        lenient().doReturn(DummyInterface.class).when(serializationConfig).findMixInClassFor(eq(ModelDataTypeResolver.class));
        lenient().doReturn(PolymorphicObjectMixin.class).when(serializationConfig).findMixInClassFor(eq(Object.class));
        lenient().doReturn(PolymorphicObjectMixin.class).when(serializationConfig).findMixInClassFor(eq(SitemapItemModelData.class));
    }

    @Test
    public void shouldDetect_ThatPolymorphicMixin_IsSet() {
        //given

        //when
        TypeDeserializer deserializer1 = resolver.buildTypeDeserializer(deserializationContext,
                SimpleType.constructUnsafe(Object.class), Collections.emptyList());
        TypeDeserializer deserializer2 = resolver.buildTypeDeserializer(deserializationContext,
                SimpleType.constructUnsafe(SitemapItemModelData.class), Collections.emptyList());
        TypeDeserializer deserializer3 = resolver.buildTypeDeserializer(deserializationContext,
                SimpleType.constructUnsafe(ModelDataTypeResolver.class), Collections.emptyList());
        TypeDeserializer deserializer4 = resolver.buildTypeDeserializer(deserializationContext,
                SimpleType.constructUnsafe(SimpleType.class), Collections.emptyList());

        TypeSerializer serializer1 = resolver.buildTypeSerializer(serializationContext,
                SimpleType.constructUnsafe(Object.class), Collections.emptyList());
        TypeSerializer serializer2 = resolver.buildTypeSerializer(serializationContext,
                SimpleType.constructUnsafe(SitemapItemModelData.class), Collections.emptyList());
        TypeSerializer serializer3 = resolver.buildTypeSerializer(serializationContext,
                SimpleType.constructUnsafe(ModelDataTypeResolver.class), Collections.emptyList());
        TypeSerializer serializer4 = resolver.buildTypeSerializer(serializationContext,
                SimpleType.constructUnsafe(SimpleType.class), Collections.emptyList());


        //then
        assertNull(deserializer3);
        assertNull(serializer3);
        assertNull(deserializer4);
        assertNull(serializer4);

        assertNotNull(deserializer1);
        assertNotNull(deserializer2);
        assertNotNull(serializer1);
        assertNotNull(serializer2);
    }

    public interface DummyInterface {

    }
}