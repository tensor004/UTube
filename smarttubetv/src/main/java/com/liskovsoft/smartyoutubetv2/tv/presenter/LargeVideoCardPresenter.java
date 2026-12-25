package com.liskovsoft.smartyoutubetv2.tv.presenter;

import android.content.Context;
import android.text.TextUtils;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;

import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData;
import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * UTube: big thumbnail with the title, the channel and the views on their own lines
 */
public class LargeVideoCardPresenter extends VideoCardPresenter {
    private final int mWidthDp;
    private final int mHeightDp;

    public LargeVideoCardPresenter(int widthDp, int heightDp) {
        mWidthDp = widthDp;
        mHeightDp = heightDp;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        ViewHolder holder = super.onCreateViewHolder(parent);
        View info = holder.view.findViewById(R.id.info_field);

        if (info != null) {
            info.getLayoutParams().height = toPx(parent.getContext(), 84);
        }

        return holder;
    }

    @Override
    protected Pair<Integer, Integer> getCardDimensPx(Context context) {
        float scale = MainUIData.instance(context).getVideoGridScale();
        return new Pair<>(Math.round(toPx(context, mWidthDp) * scale), Math.round(toPx(context, mHeightDp) * scale));
    }

    @Override
    protected boolean isCardMultilineTitleEnabled(Context context) {
        return true;
    }

    @Override
    protected boolean isCardMultilineSubtitleEnabled(Context context) {
        return true;
    }

    @Override
    protected CharSequence formatContent(Video video) {
        CharSequence text = video.getSecondTitle();

        if (text == null) {
            return null;
        }

        int split = TextUtils.indexOf(text, Video.TERTIARY_TEXT_DELIM);

        if (split <= 0) {
            return text;
        }

        return TextUtils.concat(
                text.toString().substring(0, split).trim(), "\n",
                text.toString().substring(split + Video.TERTIARY_TEXT_DELIM.length()).trim());
    }

    private static int toPx(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }
}
