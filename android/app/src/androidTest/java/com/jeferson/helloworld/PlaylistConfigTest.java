package com.jeferson.helloworld;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class PlaylistConfigTest {
    private InputStream json(String value) {
        return new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void readsConfigAndDefaultsMissingFields() throws IOException {
        PlaylistConfig config = PlaylistConfig.readConfig(
            json("{\"looping\":false,\"ajustar\":true,\"tempoImagem\":8}"));
        assertFalse(config.looping);
        assertTrue(config.ajustar);
        assertEquals(8000, config.imageDurationMs);
        PlaylistConfig defaults = PlaylistConfig.readConfig(json("{}"));
        assertTrue(defaults.looping);
        assertFalse(defaults.ajustar);
        assertEquals(PlaylistConfig.DEFAULT_IMAGE_DURATION_MS, defaults.imageDurationMs);
    }

    @Test
    public void usesDefaultImageDurationForInvalidValues() throws IOException {
        assertDefaultImageDuration("{\"tempoImagem\":\"10\"}");
        assertDefaultImageDuration("{\"tempoImagem\":0}");
        assertDefaultImageDuration("{\"tempoImagem\":-2}");
        assertDefaultImageDuration("{\"tempoImagem\":1.5}");
        assertDefaultImageDuration("{\"tempoImagem\":9223372036854775807}");
    }

    @Test
    public void readsFileNamesAndIntegerPositions() throws IOException {
        Map<String, Long> order = PlaylistConfig.readOrder(json("{\"foto.jpg\":2,\"vídeo.mp4\":1}"));
        assertEquals(Long.valueOf(2), order.get("foto.jpg"));
        assertEquals(Long.valueOf(1), order.get("vídeo.mp4"));
    }

    @Test
    public void rejectsInvalidConfigAndOrder() throws IOException {
        assertInvalidConfig("{\"looping\":\"false\"}");
        assertInvalidConfig("{\"looping\":true,\"looping\":false}");
        assertInvalidConfig("{\"looping\":true} {}");
        assertInvalidOrder("{\"foto.jpg\":1.5}");
        assertInvalidOrder("{\"foto.jpg\":\"1\"}");
        assertInvalidOrder("{\"foto.jpg\":1,\"foto.jpg\":2}");
    }

    private void assertInvalidConfig(String value) throws IOException {
        try {
            PlaylistConfig.readConfig(json(value));
            fail("Configuração inválida foi aceita: " + value);
        } catch (IOException expected) {
            assertTrue(expected.getMessage() != null);
        }
    }

    private void assertDefaultImageDuration(String value) throws IOException {
        PlaylistConfig config = PlaylistConfig.readConfig(json(value));
        assertEquals(PlaylistConfig.DEFAULT_IMAGE_DURATION_MS, config.imageDurationMs);
    }

    private void assertInvalidOrder(String value) throws IOException {
        try {
            PlaylistConfig.readOrder(json(value));
            fail("Ordem inválida foi aceita: " + value);
        } catch (IOException expected) {
            assertTrue(expected.getMessage() != null);
        }
    }
}
