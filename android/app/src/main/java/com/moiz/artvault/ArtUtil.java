package com.moiz.artvault;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

public class ArtUtil {

    public static GradientDrawable gradient(Artwork a) {
        int c1 = parse(a.color, 0xFF3A3547);
        int c2 = parse(a.color2, c1);
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
    }

    private static int parse(String s, int def) {
        try {
            return Color.parseColor(s);
        } catch (Exception e) {
            return def;
        }
    }
}
