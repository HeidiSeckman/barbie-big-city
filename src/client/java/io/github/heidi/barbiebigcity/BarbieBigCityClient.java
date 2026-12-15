package io.github.heidi.barbiebigcity;

import io.github.heidi.barbiebigcity.entity.ModEntities;
import io.github.heidi.barbiebigcity.render.BarbieCitizenRenderer;
import io.github.heidi.barbiebigcity.render.PinkConvertibleRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class BarbieBigCityClient implements ClientModInitializer {
    private static Clip musicClip = null;
    private static boolean triedStart = false;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.PINK_CONVERTIBLE, PinkConvertibleRenderer::new);
        EntityRendererRegistry.register(ModEntities.BARBIE_CITIZEN, BarbieCitizenRenderer::new);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.world != null) {
                client.getMusicTracker().stop();
                if (!triedStart) {
                    triedStart = true;
                    try {
                        InputStream raw = BarbieBigCityClient.class.getResourceAsStream("/assets/barbie-big-city/sounds/music/barbie_theme.wav");
                        if (raw != null) {
                            AudioInputStream ais = AudioSystem.getAudioInputStream(new BufferedInputStream(raw));
                            musicClip = AudioSystem.getClip();
                            musicClip.open(ais);
                            if (musicClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                                FloatControl gain = (FloatControl) musicClip.getControl(FloatControl.Type.MASTER_GAIN);
                                gain.setValue(-6.0f);
                            }
                            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
                            musicClip.start();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } else if (musicClip != null) {
                musicClip.stop();
                musicClip.close();
                musicClip = null;
                triedStart = false;
            }
        });
    }
}
