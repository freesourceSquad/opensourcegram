/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.messageexport.appearance;

import org.telegram.utils.glass.source.GlassSourceBitmap;
import org.telegram.ui.ActionBar.ServiceType;
import org.telegram.ui.ActionBar.ServiceBackground;
import androidx.annotation.NonNull;
import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Build;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.util.SparseIntArray;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.MessageDrawable;
import org.telegram.ui.ActionBar.Theme;

import java.util.HashMap;
import java.util.Map;

public final class MessageExportThemeProvider implements Theme.ResourcesProvider {

    private final SparseIntArray colors;
    private final boolean dark;
    private final HashMap<String, Drawable> drawables = new HashMap<>();
    private final HashMap<String, Paint> paints = new HashMap<>();
    private MessageExportBackground background;
    private Bitmap serviceSource;
    private boolean hasServiceSource;
    private final ServiceBackground serviceBackground = new ServiceBackground();
    private int servicePeriod;

    MessageExportThemeProvider(SparseIntArray colors, boolean dark) {
        this.colors = colors;
        this.dark = dark;
    }

    void init(MessageExportBackground background) {
        boolean gradient = background.isGradient();
        if (gradient || colors.get(Theme.key_chat_serviceBackground, 0) == 0) {
            int[] service = background.calcServiceColors();
            colors.put(Theme.key_chat_serviceBackground, service[0]);
            colors.put(Theme.key_chat_serviceBackgroundSelected, service[1]);
        }
        if (gradient) {
            colors.put(Theme.key_chat_serviceText, 0xffffffff);
            colors.put(Theme.key_chat_serviceLink, 0xffffffff);
            colors.put(Theme.key_chat_serviceIcon, 0xffffffff);
        }
        initDrawables();
        initPaints();
        initServiceShader(background);
    }

    void setServicePeriod(int period) {
        servicePeriod = period;
    }

    private void initServiceShader(MessageExportBackground background) {
        this.background = background;
        serviceBackground.setColor(ServiceType.ACTION, getColor(Theme.key_chat_serviceBackground));
        serviceBackground.setColor(ServiceType.ACTION_SELECTED, getColor(Theme.key_chat_serviceBackgroundSelected));
        serviceBackground.setColor(ServiceType.MESSAGE_SELECTED, getColor(Theme.key_chat_selectedBackground));
        if (SharedConfig.getDevicePerformanceClass() == SharedConfig.PERFORMANCE_CLASS_LOW) {
            return;
        }
        serviceSource = background.createServiceSource();
        if (serviceSource == null || serviceSource.isRecycled()) {
            serviceSource = null;
            return;
        }
        // the background repeats down the messages, every other time mirrored
        Bitmap mirrored = Bitmap.createBitmap(serviceSource.getWidth(), serviceSource.getHeight() * 2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(mirrored);
        canvas.drawBitmap(serviceSource, 0, 0, null);
        canvas.scale(1, -1, 0, serviceSource.getHeight());
        canvas.drawBitmap(serviceSource, 0, 0, null);
        hasServiceSource = true;
        serviceBackground.setSource(mirrored, servicePlacement);
        ColorMatrix colorMatrix = new ColorMatrix();
        if (background.isGradient()) {
            if (background.getMotionIntensity() >= 0) {
                colorMatrix.setSaturation(1.6f);
                AndroidUtilities.multiplyBrightnessColorMatrix(colorMatrix, dark ? .97f : .92f);
                AndroidUtilities.adjustBrightnessColorMatrix(colorMatrix, dark ? +.12f : -.06f);
            } else {
                colorMatrix.setSaturation(1.1f);
                AndroidUtilities.multiplyBrightnessColorMatrix(colorMatrix, dark ? .4f : .8f);
                AndroidUtilities.adjustBrightnessColorMatrix(colorMatrix, dark ? +.08f : -.06f);
            }
        } else {
            colorMatrix.setSaturation(1.6f);
            AndroidUtilities.multiplyBrightnessColorMatrix(colorMatrix, dark ? .9f : .84f);
            AndroidUtilities.adjustBrightnessColorMatrix(colorMatrix, dark ? +.04f : +.06f);
        }
        serviceBackground.setMatrix(ServiceType.ACTION, colorMatrix, 0xff);
        ColorMatrix selectedMatrix = new ColorMatrix(colorMatrix);
        AndroidUtilities.adjustSaturationColorMatrix(selectedMatrix, +.26f);
        AndroidUtilities.multiplyBrightnessColorMatrix(selectedMatrix, .92f);
        serviceBackground.setMatrix(ServiceType.ACTION_SELECTED, selectedMatrix, 0xff);
    }

    /** The background over one period of the messages, and mirrored over the next one. */
    private final GlassSourceBitmap.Placement servicePlacement = new GlassSourceBitmap.Placement() {
        @Override
        public void getMatrix(int bitmapWidth, int bitmapHeight, float width, float height, @NonNull Matrix out) {
            int w = Math.max(1, Math.round(width));
            int period = Math.max(1, servicePeriod);
            // the baked copy may be smaller than the source it is made from
            background.mapServiceShader(out, serviceSource, w, period);
            out.preScale(serviceSource.getWidth() / (float) bitmapWidth, serviceSource.getHeight() * 2 / (float) bitmapHeight);
        }

        @Override
        public long getGenerationId() {
            return servicePeriod;
        }
    };

    @Override
    public ServiceBackground getServiceBackground() {
        return serviceBackground;
    }

    /** The mirrored pair of backgrounds is drawn once: a place further down is brought back into it. */
    public static float wrapServiceY(Theme.ResourcesProvider provider, float y) {
        if (provider instanceof MessageExportThemeProvider themeProvider && themeProvider.servicePeriod > 0) {
            float pair = themeProvider.servicePeriod * 2f;
            return y - (float) Math.floor(y / pair) * pair;
        }
        return y;
    }

    @Override
    public int getColor(int key) {
        if (key == Theme.key_chat_outBubbleGradientAnimated) {
            return 0;
        }
        int index = colors.indexOfKey(key);
        if (index >= 0) {
            return colors.valueAt(index);
        }
        int fallbackKey = Theme.getFallbackKey(key);
        if (fallbackKey >= 0) {
            index = colors.indexOfKey(fallbackKey);
            if (index >= 0) {
                return colors.valueAt(index);
            }
        }
        return Theme.getColor(key);
    }

    @Override
    public int getCurrentColor(int key) {
        return getColor(key);
    }

    @Override
    public Drawable getDrawable(String drawableKey) {
        return drawables.get(drawableKey);
    }

    @Override
    public Paint getPaint(String paintKey) {
        ServiceType type = Theme.getServiceType(paintKey);
        return type != null ? serviceBackground.getKeyPaint(type) : paints.get(paintKey);
    }

    @Override
    public boolean isDark() {
        return dark;
    }

    @Override
    public boolean hasGradientService() {
        return hasServiceSource;
    }

    private void initDrawables() {
        for (Map.Entry<String, Drawable> entry : Theme.getThemeDrawablesMap().entrySet()) {
            Drawable drawable;
            switch (entry.getKey()) {
                case Theme.key_drawable_msgIn:
                    drawable = new MessageDrawable(MessageDrawable.TYPE_TEXT, false, false, this);
                    break;
                case Theme.key_drawable_msgInSelected:
                    drawable = new MessageDrawable(MessageDrawable.TYPE_TEXT, false, true, this);
                    break;
                case Theme.key_drawable_msgInMedia:
                    drawable = new MessageDrawable(MessageDrawable.TYPE_MEDIA, false, false, this);
                    break;
                case Theme.key_drawable_msgInMediaSelected:
                    drawable = new MessageDrawable(MessageDrawable.TYPE_MEDIA, false, true, this);
                    break;
                case Theme.key_drawable_msgOut:
                    drawable = new MessageDrawable(MessageDrawable.TYPE_TEXT, true, false, this);
                    break;
                case Theme.key_drawable_msgOutSelected:
                    drawable = new MessageDrawable(MessageDrawable.TYPE_TEXT, true, true, this);
                    break;
                case Theme.key_drawable_msgOutMedia:
                    drawable = new MessageDrawable(MessageDrawable.TYPE_MEDIA, true, false, this);
                    break;
                case Theme.key_drawable_msgOutMediaSelected:
                    drawable = new MessageDrawable(MessageDrawable.TYPE_MEDIA, true, true, this);
                    break;
                default:
                    Drawable.ConstantState state = entry.getValue() != null ? entry.getValue().getConstantState() : null;
                    drawable = state != null ? state.newDrawable().mutate() : null;
                    if (drawable != null) {
                        int colorKey = Theme.getThemeDrawableColorKey(entry.getKey());
                        if (colorKey >= 0) {
                            Theme.setDrawableColor(drawable, getColor(colorKey));
                        }
                    }
            }
            if (drawable != null) {
                drawables.put(entry.getKey(), drawable);
            }
        }
    }

    private void initPaints() {
        for (Map.Entry<String, Paint> entry : Theme.getThemePaintsMap().entrySet()) {
            Paint oldPaint = entry.getValue();
            Paint newPaint;
            if (oldPaint instanceof TextPaint) {
                newPaint = new TextPaint();
                newPaint.setTextSize(oldPaint.getTextSize());
                newPaint.setTypeface(oldPaint.getTypeface());
            } else {
                newPaint = new Paint();
            }
            if ((oldPaint.getFlags() & Paint.ANTI_ALIAS_FLAG) != 0) {
                newPaint.setFlags(Paint.ANTI_ALIAS_FLAG);
            }
            int colorKey = Theme.getThemePaintColorKey(entry.getKey());
            if (colorKey >= 0) {
                newPaint.setColor(getColor(colorKey));
            }
            paints.put(entry.getKey(), newPaint);
        }
    }
}
