package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.complexcardview;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

/**
 * Grows a card's picture to the whole screen, then opens the video behind it.
 */
class FullscreenTransition {
    private static final long DURATION_MS = 550;
    private static final long COVER_MS = 900;

    static void run(View card, ImageView picture, String largeImageUrl, Runnable open) {
        Activity activity = findActivity(card.getContext());
        Drawable small = picture != null ? picture.getDrawable() : null;

        if (activity == null || activity.isFinishing() || small == null || small.getConstantState() == null) {
            open.run();
            return;
        }

        ViewGroup root = activity.findViewById(android.R.id.content);
        int[] from = new int[2];
        int[] to = new int[2];
        picture.getLocationInWindow(from);
        root.getLocationInWindow(to);

        FrameLayout cover = new FrameLayout(activity);
        View shade = new View(activity);
        shade.setBackgroundColor(Color.BLACK);
        shade.setAlpha(0);
        cover.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        ImageView image = new ImageView(activity);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setImageDrawable(small.getConstantState().newDrawable().mutate());
        cover.addView(image, new FrameLayout.LayoutParams(-1, -1));
        root.addView(cover, new ViewGroup.LayoutParams(-1, -1));

        // The sharp picture replaces the small one as soon as it's loaded
        Glide.with(activity).load(largeImageUrl).placeholder(image.getDrawable()).dontAnimate().into(image);

        // Start exactly over the card, only scale and position move (cheap for a TV)
        image.setPivotX(0);
        image.setPivotY(0);
        image.setScaleX(picture.getWidth() / (float) root.getWidth());
        image.setScaleY(picture.getHeight() / (float) root.getHeight());
        image.setTranslationX(from[0] - to[0]);
        image.setTranslationY(from[1] - to[1]);

        shade.animate().alpha(1).setDuration(DURATION_MS).start();
        image.animate()
                .scaleX(1).scaleY(1).translationX(0).translationY(0)
                .setDuration(DURATION_MS)
                .setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f))
                .withLayer()
                .withEndAction(() -> {
                    open.run();
                    // Removed once the player covers this screen
                    root.postDelayed(() -> root.removeView(cover), COVER_MS);
                })
                .start();
    }

    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }

        return null;
    }
}
