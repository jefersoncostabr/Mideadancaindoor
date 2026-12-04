package com.jeferson.helloworld;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PlaybackOrderTest {
    @Test
    public void repeatsPlaylistInOrder() {
        VideoPlayerActivity.PlaybackOrder order = new VideoPlayerActivity.PlaybackOrder(2, true);
        assertEquals(0, order.next());
        order.recordSuccess();
        assertEquals(1, order.next());
        order.recordSuccess();
        assertEquals(0, order.next());
    }

    @Test
    public void repeatsSingleItem() {
        VideoPlayerActivity.PlaybackOrder order = new VideoPlayerActivity.PlaybackOrder(1, true);
        assertEquals(0, order.next());
        order.recordSuccess();
        assertEquals(0, order.next());
    }

    @Test
    public void stopsAfterEveryItemFailsAndResetsFailuresAfterSuccess() {
        VideoPlayerActivity.PlaybackOrder order = new VideoPlayerActivity.PlaybackOrder(2, true);
        assertEquals(0, order.next());
        order.recordFailure();
        assertEquals(1, order.next());
        order.recordSuccess();
        assertEquals(0, order.next());
        order.recordFailure();
        assertEquals(1, order.next());
        order.recordFailure();
        assertEquals(-2, order.next());
    }

    @Test
    public void stopsAfterLastItemWhenLoopingIsDisabled() {
        VideoPlayerActivity.PlaybackOrder order = new VideoPlayerActivity.PlaybackOrder(2, false);
        assertEquals(0, order.next());
        order.recordSuccess();
        assertEquals(1, order.next());
        order.recordSuccess();
        assertEquals(-1, order.next());
    }

    @Test
    public void reportsFailureInsteadOfNormalEndWhenAllItemsFail() {
        VideoPlayerActivity.PlaybackOrder order = new VideoPlayerActivity.PlaybackOrder(1, false);
        assertEquals(0, order.next());
        order.recordFailure();
        assertEquals(-2, order.next());
    }
}
