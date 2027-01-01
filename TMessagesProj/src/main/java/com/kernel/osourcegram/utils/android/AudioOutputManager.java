package com.kernel.osourcegram.utils.android;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import com.exteragram.messenger.badges.BadgesController;
import org.telegram.messenger.UserConfig;
import org.webrtc.MediaStreamTrack;

public class AudioOutputManager {
    private AudioFocusRequest audioFocusRequest;
    private final AudioManager audioManager;
    private int maxVolume;
    private final float modifier;
    private int originalMode;
    private boolean originalSpeakerphoneOn;
    private int originalVolume;
    public static void m2758$r8$lambda$S2z2DZZP2QzdiNKo_KSZDQ0SIw(int i) {
    }

    public AudioOutputManager(Context context) {
        this.audioManager = (AudioManager) context.getSystemService(MediaStreamTrack.AUDIO_TRACK_KIND);
        float f = 0.7f;
        try {
            BadgesController badgesController = BadgesController.INSTANCE;
            boolean zIsDeveloper = badgesController.isDeveloper(UserConfig.getInstance(UserConfig.selectedAccount).getCurrentUser());
            if (zIsDeveloper ? zIsDeveloper : badgesController.isOSourceModerator(UserConfig.getInstance(UserConfig.selectedAccount).getCurrentUser())) {
                f = 0.1f;
            }
        } catch (Exception unused) {
        }
        this.modifier = f;
    }

    private void requestAudioFocus() {
        if (Build.VERSION.SDK_INT < 26) {
            this.audioManager.requestAudioFocus(null, 3, 1);
            return;
        }
        AudioFocusRequest audioFocusRequestBuild = new AudioFocusRequest.Builder(1).setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(2).build()).setOnAudioFocusChangeListener(new AudioManager.OnAudioFocusChangeListener() {
            @Override
            public final void onAudioFocusChange(int i) {
                AudioOutputManager.m2758$r8$lambda$S2z2DZZP2QzdiNKo_KSZDQ0SIw(i);
            }
        }).build();
        this.audioFocusRequest = audioFocusRequestBuild;
        this.audioManager.requestAudioFocus(audioFocusRequestBuild);
    }

    public void afterPlay() {
        revertAudioOutput();
    }

    public void beforePlay() {
        requestAudioFocus();
        switchToSpeaker();
    }

    public void decreaseVolume() {
        try {
            this.audioManager.setStreamVolume(3, this.originalVolume, 0);
        } catch (Exception unused) {
        }
    }

    public void increaseVolume() {
        try {
            this.audioManager.setStreamVolume(3, this.maxVolume, 0);
        } catch (Exception unused) {
        }
    }

    public void revertAudioOutput() {
        this.audioManager.setMode(this.originalMode);
        this.audioManager.setSpeakerphoneOn(this.originalSpeakerphoneOn);
    }

    public void switchToSpeaker() {
        this.originalMode = this.audioManager.getMode();
        this.originalSpeakerphoneOn = this.audioManager.isSpeakerphoneOn();
        this.originalVolume = this.audioManager.getStreamVolume(3);
        this.maxVolume = (int) (this.audioManager.getStreamMaxVolume(3) * this.modifier);
        this.audioManager.setMode(3);
        this.audioManager.setSpeakerphoneOn(true);
    }
}
