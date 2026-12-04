package com.jeferson.helloworld;

import static org.junit.Assert.assertArrayEquals;

import org.junit.Test;

public class CropVideoSizeTest {
    @Test
    public void fillsPortraitScreenWithLandscapeVideo() {
        assertArrayEquals(new int[] { 3414, 1920 },
            VideoPlayerActivity.cropVideoSize(192, 108, 1080, 1920));
    }

    @Test
    public void fillsLandscapeScreenWithPortraitVideo() {
        assertArrayEquals(new int[] { 1920, 3414 },
            VideoPlayerActivity.cropVideoSize(108, 192, 1920, 1080));
    }

    @Test
    public void keepsMatchingAspectRatio() {
        assertArrayEquals(new int[] { 1920, 1080 },
            VideoPlayerActivity.cropVideoSize(192, 108, 1920, 1080));
    }
}
