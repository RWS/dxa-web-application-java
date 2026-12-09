package com.sdl.webapp.tridion.xpm;

import com.sdl.dxa.api.datamodel.DataModelSpringConfiguration;
import com.sdl.webapp.common.api.content.ContentProvider;
import com.sdl.webapp.common.api.content.ContentProviderException;
import com.sdl.webapp.common.api.content.StaticContentItem;
import com.sdl.webapp.common.api.localization.Localization;
import com.sdl.webapp.common.api.xpm.XpmRegion;
import com.sdl.webapp.common.exceptions.DxaRuntimeException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class XpmRegionConfigImplTest {

    private static final String REGIONS_JSON = "[" +
            "{\"Region\":\"Main\"," +
            " \"ComponentTypes\":[{\"Schema\":\"tcm:1-2-8\",\"Template\":\"tcm:1-3-32\"}]," +
            " \"OccurrenceConstraint\":{\"MinOccurs\":1,\"MaxOccurs\":5}}," +
            "{\"Region\":\"Footer\"," +
            " \"ComponentTypes\":[{\"Schema\":\"tcm:1-4-8\",\"Template\":\"tcm:1-5-32\"}]}" +
            "]";

    @TempDir
    Path tempDir;

    private XpmRegionConfigImpl configFor(String json) throws IOException, ContentProviderException {
        File file = tempDir.resolve("regions.json").toFile();
        Files.writeString(file.toPath(), json, StandardCharsets.UTF_8);

        ContentProvider contentProvider = mock(ContentProvider.class);
        when(contentProvider.getStaticContent(eq("/system/mappings/regions.json"), anyString(), any()))
                .thenReturn(new StaticContentItem("application/json", file, false));

        return new XpmRegionConfigImpl(contentProvider, new DataModelSpringConfiguration().dxaR2ObjectMapper());
    }

    private Localization localization() {
        Localization localization = mock(Localization.class);
        when(localization.getId()).thenReturn("1");
        when(localization.getPath()).thenReturn("/");
        return localization;
    }

    @Test
    public void shouldDeserializeRegionsMappingAbstractTypesToImplementations() throws Exception {
        XpmRegionConfigImpl config = configFor(REGIONS_JSON);
        Localization localization = localization();

        XpmRegion main = config.getXpmRegion("Main", localization);

        assertNotNull(main);
        assertEquals("Main", main.getRegionName());
        assertEquals(1, main.getComponentTypes().size());
        assertInstanceOf(ComponentTypeImpl.class, main.getComponentTypes().get(0));
        assertEquals("tcm:1-2-8", main.getComponentTypes().get(0).getSchemaId());
        assertEquals("tcm:1-3-32", main.getComponentTypes().get(0).getTemplateId());
        assertInstanceOf(OccurrenceConstraintImpl.class, main.getOccurrenceConstraint());
        assertEquals(1, main.getOccurrenceConstraint().getMinOccurs());
        assertEquals(5, main.getOccurrenceConstraint().getMaxOccurs());

        XpmRegion footer = config.getXpmRegion("Footer", localization);
        assertNotNull(footer);
        assertNull(footer.getOccurrenceConstraint());
        assertNull(config.getXpmRegion("Unknown", localization));
    }

    @Test
    public void shouldWrapMalformedJsonInDxaRuntimeException() throws Exception {
        XpmRegionConfigImpl config = configFor("{ not json");

        assertThrows(DxaRuntimeException.class, () -> config.getXpmRegion("Main", localization()));
    }
}
