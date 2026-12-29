package com.liskovsoft.smartyoutubetv2.tv.presenter;

import android.content.Context;
import android.text.SpannableStringBuilder;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.leanback.widget.Presenter;

import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.misc.VideoInfoLoader;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.widgets.complexcardview.ComplexImageCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * UTube: big thumbnail with the title, the channel and the views on their own lines
 */
public class LargeVideoCardPresenter extends VideoCardPresenter {
    private static final String SEPARATORS = "\\s*[\u2022\u00B7]\\s*|[\\s\u00A0]{2,}|\n";
    private static final Pattern DATE_PREFIX = Pattern.compile(
            "(Published|Premiered|Streamed live|Streamed|Uploaded)( on)?\\s+", Pattern.CASE_INSENSITIVE);
    private static final int MAX_CHANNEL_LENGTH = 26;
    private final int mWidthDp;
    private final int mHeightDp;

    /**
     * Same card text at the usual grid size
     */
    public LargeVideoCardPresenter() {
        this(0, 0);
    }

    public LargeVideoCardPresenter(int widthDp, int heightDp) {
        mWidthDp = widthDp;
        mHeightDp = heightDp;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        ViewHolder holder = super.onCreateViewHolder(parent);
        View info = holder.view.findViewById(R.id.info_field);
        TextView title = holder.view.findViewById(R.id.title_text);
        TextView content = holder.view.findViewById(R.id.content_text);

        if (info != null) {
            info.getLayoutParams().height = toPx(parent.getContext(), 108);
        }

        // Channel and views follow the title directly, without a gap
        if (title != null && content != null && content.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
            title.setMinLines(1);
            title.setMaxLines(2);
            title.setTextSize(14);

            RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) content.getLayoutParams();
            params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, 0);
            params.addRule(RelativeLayout.BELOW, R.id.title_text);
            params.topMargin = toPx(parent.getContext(), 2);
            params.bottomMargin = 0;
            content.setLayoutParams(params);
            content.setMinLines(1);
            content.setMaxLines(3); // a long channel name mustn't push the views out
            content.setTextSize(12);
        }

        return holder;
    }

    @Override
    public void onBindViewHolder(Presenter.ViewHolder viewHolder, Object item) {
        super.onBindViewHolder(viewHolder, item);

        Video video = (Video) item;
        ComplexImageCardView cardView = (ComplexImageCardView) viewHolder.view;
        cardView.setTag(R.id.content_text, video.videoId);

        // A short title takes one line, so the channel sits right under it
        TextView title = cardView.findViewById(R.id.title_text);

        if (title != null) {
            title.setMinLines(1);
            title.setMaxLines(2);
        }

        if (video.videoId == null || video.isLive || video.isUpcoming || split(video.getSecondTitle()).size() > 1) {
            return;
        }

        VideoInfoLoader.load(video.videoId, info -> {
            // The card may already show another video
            if (video.videoId.equals(cardView.getTag(R.id.content_text)) && split(info).size() > 1) {
                cardView.setContentText(format(info));
            }
        });
    }

    @Override
    public void onUnbindViewHolder(Presenter.ViewHolder viewHolder) {
        viewHolder.view.setTag(R.id.content_text, null);
        super.onUnbindViewHolder(viewHolder);
    }

    @Override
    protected Pair<Integer, Integer> getCardDimensPx(Context context) {
        if (mWidthDp == 0) {
            return super.getCardDimensPx(context);
        }

        float scale = MainUIData.instance(context).getVideoGridScale();
        return new Pair<>(Math.round(toPx(context, mWidthDp) * scale), Math.round(toPx(context, mHeightDp) * scale));
    }

    @Override
    protected boolean isCardTextAutoScrollEnabled(Context context) {
        return false; // the focused title keeps its two lines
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
        return format(video.getSecondTitle());
    }

    /**
     * First line: channel. Second line: views and date.
     */
    private static CharSequence format(CharSequence text) {
        List<String> parts = split(text);

        if (parts.size() < 2) {
            return parts.isEmpty() ? text : parts.get(0);
        }

        String channel = parts.get(0);

        if (channel.length() > MAX_CHANNEL_LENGTH) {
            channel = channel.substring(0, MAX_CHANNEL_LENGTH).trim() + "\u2026";
        }

        StringBuilder result = new StringBuilder(channel).append('\n');

        // Source order is date, views. Show views first.
        boolean dateFirst = parts.size() == 3 && parts.get(1).contains("ago");

        if (dateFirst) {
            result.append(parts.get(2)).append(" \u2022 ").append(parts.get(1));
        } else {
            for (int i = 1; i < parts.size(); i++) {
                result.append(i > 1 ? " \u2022 " : "").append(parts.get(i));
            }
        }

        return result;
    }

    /**
     * "Published on Oct 25, 2009" -> "Oct 25, 2009"
     */
    public static CharSequence dateOnly(CharSequence text) {
        if (text == null) {
            return null;
        }

        SpannableStringBuilder result = new SpannableStringBuilder(text);
        Matcher matcher = DATE_PREFIX.matcher(text.toString());
        List<int[]> found = new ArrayList<>();

        while (matcher.find()) {
            found.add(new int[] {matcher.start(), matcher.end()});
        }

        for (int i = found.size() - 1; i >= 0; i--) {
            result.delete(found.get(i)[0], found.get(i)[1]);
        }

        return result;
    }

    private static List<String> split(CharSequence text) {
        List<String> result = new ArrayList<>();

        if (text != null) {
            for (String part : dateOnly(text).toString().split(SEPARATORS)) {
                // Skip channel handles, they only repeat the name
                if (!part.trim().isEmpty() && !part.trim().startsWith("@")) {
                    result.add(part.trim());
                }
            }
        }

        return result;
    }

    private static int toPx(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }
}
