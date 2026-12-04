package com.jeferson.helloworld;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;

public class PlaylistSortingTest {
    @Test
    public void sortsListedMediaFirstAndUsesNamesForTiesAndUnlistedFiles() {
        List<String> names = new ArrayList<>(Arrays.asList("z.mp4", "c.jpg", "b.jpg", "a.mp4", "d.mp4"));
        Map<String, Long> order = new HashMap<>();
        order.put("z.mp4", 1L);
        order.put("c.jpg", Long.MAX_VALUE);
        order.put("b.jpg", Long.MAX_VALUE);
        names.sort((left, right) -> PlaylistConfig.compareNames(left, right, order));
        assertEquals(Arrays.asList("z.mp4", "b.jpg", "c.jpg", "a.mp4", "d.mp4"), names);
    }
}
