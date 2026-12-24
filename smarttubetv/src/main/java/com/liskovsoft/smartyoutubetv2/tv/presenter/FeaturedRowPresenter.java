package com.liskovsoft.smartyoutubetv2.tv.presenter;

import android.graphics.Outline;
import android.os.Build;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.leanback.widget.RowPresenter;

import com.bumptech.glide.Glide;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

public class FeaturedRowPresenter extends RowPresenter {
    public interface Callback {
        void onClicked(Video video);
        void onLongClicked(Video video);
        void onSelected(Video video);
    }

    private final Callback mCallback;

    public FeaturedRowPresenter(Callback callback) {
        mCallback = callback;
        setHeaderPresenter(null);
        setSelectEffectEnabled(false);
    }

    @Override
    protected RowPresenter.ViewHolder createRowViewHolder(ViewGroup parent) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.utube_featured, parent, false);
        View card = view.findViewById(R.id.featured_card);

        if (Build.VERSION.SDK_INT >= 21) {
            float radius = 16 * parent.getResources().getDisplayMetrics().density;
            card.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View outlined, Outline outline) {
                    outline.setRoundRect(0, 0, outlined.getWidth(), outlined.getHeight(), radius);
                }
            });
            card.setClipToOutline(true);
        }

        return new RowPresenter.ViewHolder(view);
    }

    @Override
    protected void onBindRowViewHolder(RowPresenter.ViewHolder holder, Object item) {
        super.onBindRowViewHolder(holder, item);

        Video video = ((FeaturedRow) item).getVideo();
        View card = holder.view.findViewById(R.id.featured_card);

        ((TextView) holder.view.findViewById(R.id.featured_title)).setText(video.getTitle());

        TextView info = holder.view.findViewById(R.id.featured_info);
        info.setText(video.getSecondTitle());
        info.setVisibility(TextUtils.isEmpty(video.getSecondTitle()) ? View.GONE : View.VISIBLE);

        ImageView image = holder.view.findViewById(R.id.featured_image);
        Glide.with(image.getContext())
                .load(video.bgImageUrl != null ? video.bgImageUrl : video.cardImageUrl)
                .apply(ViewUtil.glideOptions())
                .into(image);

        card.setOnClickListener(v -> mCallback.onClicked(video));
        card.setOnLongClickListener(v -> {
            mCallback.onLongClicked(video);
            return true;
        });
        card.setOnFocusChangeListener((v, hasFocus) -> {
            holder.view.findViewById(R.id.featured_frame).setVisibility(hasFocus ? View.VISIBLE : View.INVISIBLE);
            if (hasFocus) {
                mCallback.onSelected(video);
            }
        });
    }
}
