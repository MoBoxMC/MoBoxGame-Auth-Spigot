package org.moboxmc.MoBoxGame.AuthSpigot.Service;

import org.junit.Test;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VisibilityMatrixTest {
    @Test
    public void hidesEveryOrderedPairWithoutSelf() {
        Set<String> calls = new LinkedHashSet<String>();
        List<String> players = Arrays.asList("A","B","C");

        VisibilityMatrix.hideAll(players,actions(calls));

        assertEquals(6,calls.size());
        assertTrue(calls.contains("hide:A>B"));
        assertTrue(calls.contains("hide:B>A"));
        assertTrue(calls.contains("hide:A>C"));
        assertTrue(calls.contains("hide:C>A"));
        assertFalse(calls.contains("hide:A>A"));
    }

    @Test
    public void showsEveryOrderedPairWithoutSelf() {
        Set<String> calls = new LinkedHashSet<String>();
        List<String> players = Arrays.asList("A","B");

        VisibilityMatrix.showAll(players,actions(calls));

        assertEquals(2,calls.size());
        assertTrue(calls.contains("show:A>B"));
        assertTrue(calls.contains("show:B>A"));
    }

    private VisibilityMatrix.Actions<String> actions(final Set<String> calls) {
        return new VisibilityMatrix.Actions<String>() {
            @Override
            public void hide(String viewer, String target) {
                calls.add("hide:" + viewer + ">" + target);
            }

            @Override
            public void show(String viewer, String target) {
                calls.add("show:" + viewer + ">" + target);
            }
        };
    }
}
