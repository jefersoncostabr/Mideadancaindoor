package com.jeferson.helloworld;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MediaTypeTest {
    @Test
    public void recognizesMixedMediaByMimeType() {
        assertEquals(VideoPlayerActivity.MediaType.VIDEO, VideoPlayerActivity.mediaType("filme.mkv", "video/x-matroska"));
        assertEquals(VideoPlayerActivity.MediaType.IMAGE, VideoPlayerActivity.mediaType("foto.png", "image/png"));
    }

    @Test
    public void recognizesCommonExtensionsWhenMimeTypeIsGenericOrMissing() {
        assertEquals(VideoPlayerActivity.MediaType.VIDEO, VideoPlayerActivity.mediaType("filme.MP4", "application/octet-stream"));
        assertEquals(VideoPlayerActivity.MediaType.IMAGE, VideoPlayerActivity.mediaType("foto.JPEG", null));
        assertEquals(VideoPlayerActivity.MediaType.IMAGE, VideoPlayerActivity.mediaType("foto.PNG", "application/octet-stream"));
    }

    @Test
    public void ignoresDirectoriesAndOtherFiles() {
        assertEquals(VideoPlayerActivity.MediaType.OTHER,
            VideoPlayerActivity.mediaType("foto.jpg", "vnd.android.document/directory"));
        assertEquals(VideoPlayerActivity.MediaType.OTHER, VideoPlayerActivity.mediaType("notas.txt", "text/plain"));
        assertEquals(VideoPlayerActivity.MediaType.OTHER, VideoPlayerActivity.mediaType(null, "image/jpeg"));
    }
}
