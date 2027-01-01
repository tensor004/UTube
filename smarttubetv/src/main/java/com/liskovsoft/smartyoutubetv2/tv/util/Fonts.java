package com.liskovsoft.smartyoutubetv2.tv.util;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;

import com.liskovsoft.smartyoutubetv2.tv.R;

public class Fonts {
    public static Typeface regular(Context context) {
        return Build.VERSION.SDK_INT >= 26 ?
                context.getResources().getFont(R.font.inter_regular) : Typeface.create("sans-serif", Typeface.NORMAL);
    }

    public static Typeface medium(Context context) {
        return Build.VERSION.SDK_INT >= 26 ?
                context.getResources().getFont(R.font.inter_medium) : Typeface.create("sans-serif-medium", Typeface.NORMAL);
    }
}
