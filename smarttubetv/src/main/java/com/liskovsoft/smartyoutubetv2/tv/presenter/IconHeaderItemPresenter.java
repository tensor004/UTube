package com.liskovsoft.smartyoutubetv2.tv.presenter;

import android.graphics.PorterDuff;
import android.graphics.Color;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.ListRow;
import androidx.leanback.widget.PageRow;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.RowHeaderPresenter;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.liskovsoft.sharedutils.mylogger.Log;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

public class IconHeaderItemPresenter extends RowHeaderPresenter {
    private static final String TAG = IconHeaderItemPresenter.class.getSimpleName();
    private float mUnselectedAlpha;
    private static boolean sExpanded = true;
    private final int mResId;
    private final String mIconUrl;
    private Drawable mDefaultIcon;

    public IconHeaderItemPresenter(int resId, String iconUrl) {
        mResId = resId;
        mIconUrl = iconUrl;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup viewGroup) {
        mUnselectedAlpha = viewGroup.getResources()
                .getFraction(R.fraction.lb_browse_header_unselect_alpha, 1, 1);
        LayoutInflater inflater = (LayoutInflater) viewGroup.getContext()
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        mDefaultIcon = new ColorDrawable(ContextCompat.getColor(viewGroup.getContext(), R.color.lb_grey));

        View view = inflater.inflate(R.layout.icon_header_item, null);
        view.setAlpha(mUnselectedAlpha); // Initialize icons to be at half-opacity.
        // UTube: inflated without a parent, so the height from the layout is ignored
        view.setMinimumHeight(Math.round(30 * viewGroup.getResources().getDisplayMetrics().density));

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(Presenter.ViewHolder viewHolder, Object item) {
        HeaderItem headerItem;

        if (item instanceof PageRow) {
            headerItem = ((PageRow) item).getHeaderItem();
        } else {
            headerItem = ((ListRow) item).getHeaderItem();
        }

        View rootView = viewHolder.view;
        rootView.setFocusable(true);

        ImageView iconView = rootView.findViewById(R.id.header_icon);
        if (iconView != null) {
            if (mIconUrl != null) {
                Glide.with(rootView.getContext())
                        .load(mIconUrl)
                        .apply(ViewUtil.glideOptions().error(mDefaultIcon))
                        .listener(mErrorListener)
                        .into(iconView);

                //ViewUtil.makeMonochrome(iconView);
            } else {
                Drawable icon = mResId > 0 ? ContextCompat.getDrawable(rootView.getContext(), mResId) : mDefaultIcon;
                iconView.setImageDrawable(icon);
            }
        }

        TextView label = rootView.findViewById(R.id.header_label);
        if (label != null) {
            label.setText(headerItem.getName());
            label.setVisibility(sExpanded ? View.VISIBLE : View.GONE);
        }
        rootView.setContentDescription(headerItem.getName());
        applyStyle(rootView, mIconUrl != null);
    }

    /**
     * UTube: names are shown only while the sidebar has focus
     */
    public static void setExpanded(boolean expanded, ViewGroup list) {
        sExpanded = expanded;

        for (int i = 0; list != null && i < list.getChildCount(); i++) {
            View row = list.getChildAt(i);
            View label = row.findViewById(R.id.header_label);

            if (label != null) {
                label.setVisibility(expanded ? View.VISIBLE : View.GONE);
                applyStyle(row, false);
            }
        }
    }

    @Override
    public void onUnbindViewHolder(Presenter.ViewHolder viewHolder) {
        // NOP
    }

    // TODO: This is a temporary fix. Remove me when leanback onCreateViewHolder no longer sets the
    // mUnselectAlpha, and also assumes the xml inflation will return a RowHeaderView.
    @Override
    protected void onSelectLevelChanged(RowHeaderPresenter.ViewHolder holder) {
        // UTube: white pill on the selected section while the sidebar is open
        holder.view.setTag(R.id.header_icon, holder.getSelectLevel());
        applyStyle(holder.view, mIconUrl != null);
    }

    private static void applyStyle(View view, boolean isAvatar) {
        Object level = view.getTag(R.id.header_icon);
        boolean selected = level instanceof Float && (Float) level > 0.5f;
        boolean pill = selected && sExpanded;
        ImageView icon = view.findViewById(R.id.header_icon);
        TextView label = view.findViewById(R.id.header_label);

        view.setBackgroundResource(pill ? R.drawable.utube_pill_row : 0);
        view.setAlpha(selected || sExpanded ? 1f : 0.6f);

        if (label != null) {
            label.setTextColor(pill ? Color.BLACK : Color.WHITE);
        }

        if (icon != null) {
            if (pill && !isAvatar) {
                icon.setColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN);
            } else {
                icon.clearColorFilter();
            }
        }
    }

    private final RequestListener<Drawable> mErrorListener = new RequestListener<Drawable>() {
        @Override
        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
            Log.e(TAG, "Glide load failed: " + e);
            return false;
        }

        @Override
        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
            return false;
        }
    };
}
