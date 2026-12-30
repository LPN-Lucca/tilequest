package com.tilequest.view;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tests du changement de musique entre deux cartes. */
public class SoundPlayerTest {

    @Test
    public void sameMusicContinues() {
        assertFalse(SoundPlayer.mustChangeMusic("village.ogg", "village.ogg"));
        assertFalse(SoundPlayer.mustChangeMusic(null, null));
    }

    @Test
    public void otherMusicReplacesTheCurrentOne() {
        assertTrue(SoundPlayer.mustChangeMusic("village.ogg", "forest.ogg"));
        assertTrue(SoundPlayer.mustChangeMusic(null, "village.ogg"));
    }

    @Test
    public void mapWithoutMusicStopsTheCurrentOne() {
        assertTrue(SoundPlayer.mustChangeMusic("village.ogg", null));
    }
}
