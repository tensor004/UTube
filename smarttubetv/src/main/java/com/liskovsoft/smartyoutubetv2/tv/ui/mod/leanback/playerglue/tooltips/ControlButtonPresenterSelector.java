/*
 * Copyright (C) 2014 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */
package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tooltips;

import com.liskovsoft.smartyoutubetv2.common.app.models.playback.manager.PlayerUI;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.leanback.R;
import androidx.leanback.widget.Action;
import androidx.leanback.widget.PlaybackControlsRow;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.PresenterSelector;
import com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions.PaddingAction;

/**
 * Displays primary and secondary controls for a {@link PlaybackControlsRow}.
 *
 * Binds to items of type {@link Action}.
 */
public class ControlButtonPresenterSelector extends PresenterSelector {
    public static final String TAG_PLAY = "utube_play";
    public static final String TAG_TRANSPORT = "utube_transport";
    public static final String TAG_PILL = "utube_pill";
    public static final String TAG_GROUP_ACTIONS = "utube_group_actions";
    public static final String TAG_GROUP_SETTINGS = "utube_group_settings";
    private final ControlButtonPresenter mPrimaryPresenter =
            new ControlButtonPresenter(com.liskovsoft.smartyoutubetv2.tv.R.layout.utube_control_button);
    private final ControlButtonPresenter mSecondaryPresenter =
            new ControlButtonPresenter(com.liskovsoft.smartyoutubetv2.tv.R.layout.utube_control_button);
    private final Presenter[] mPresenters = new Presenter[]{mPrimaryPresenter};

    public ControlButtonPresenterSelector(boolean tooltipsEnabled) {
        mPrimaryPresenter.tooltipsEnabled = mSecondaryPresenter.tooltipsEnabled = tooltipsEnabled;
    }

    /**
     * Returns the presenter for primary controls.
     */
    public Presenter getPrimaryPresenter() {
        return mPrimaryPresenter;
    }

    /**
     * Returns the presenter for secondary controls.
     */
    public Presenter getSecondaryPresenter() {
        return mSecondaryPresenter;
    }

    /**
     * Always returns the presenter for primary controls.
     */
    @Override
    public Presenter getPresenter(Object item) {
        return mPrimaryPresenter;
    }

    @Override
    public Presenter[] getPresenters() {
        return mPresenters;
    }

    static class ActionViewHolder extends Presenter.ViewHolder {
        ImageView mIcon;
        TextView mLabel;
        View mFocusableView;
        boolean mIsAvatar;
        String mPillText;

        public ActionViewHolder(View view) {
            super(view);
            mIcon = (ImageView) view.findViewById(R.id.icon);
            mLabel = (TextView) view.findViewById(R.id.label);
            mFocusableView = view.findViewById(R.id.button);
        }
    }

    public static class ControlButtonPresenter extends Presenter {
        private int mLayoutResourceId;
        private boolean tooltipsEnabled;

        ControlButtonPresenter(int layoutResourceId) {
            mLayoutResourceId = layoutResourceId;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(mLayoutResourceId, parent, false);
            ActionViewHolder holder = new ActionViewHolder(v);
            holder.mFocusableView.setOnFocusChangeListener((view, hasFocus) -> applyStyle(holder));
            return holder;
        }

        private static String getTag(Action action) {
            long id = action.getId();

            if (action instanceof PlaybackControlsRow.PlayPauseAction) {
                return TAG_PLAY;
            }
            if (action instanceof PlaybackControlsRow.SkipPreviousAction || action instanceof PlaybackControlsRow.SkipNextAction) {
                return TAG_TRANSPORT;
            }
            if (id == com.liskovsoft.smartyoutubetv2.common.R.id.action_info || id == com.liskovsoft.smartyoutubetv2.common.R.id.action_subscribe) {
                return TAG_PILL;
            }
            if (id == com.liskovsoft.smartyoutubetv2.common.R.id.action_thumbs_up || id == com.liskovsoft.smartyoutubetv2.common.R.id.action_thumbs_down || id == com.liskovsoft.smartyoutubetv2.common.R.id.action_chat || id == com.liskovsoft.smartyoutubetv2.common.R.id.action_playlist_add) {
                return TAG_GROUP_ACTIONS;
            }
            if (id == com.liskovsoft.smartyoutubetv2.common.R.id.lb_control_closed_captioning || id == com.liskovsoft.smartyoutubetv2.common.R.id.lb_control_high_quality) {
                return TAG_GROUP_SETTINGS;
            }
            return null;
        }

        private static String getPillText(Context context, Action action) {
            if (action.getId() == com.liskovsoft.smartyoutubetv2.common.R.id.action_info) {
                return context.getString(com.liskovsoft.smartyoutubetv2.tv.R.string.utube_description);
            }

            boolean subscribed = action instanceof PlaybackControlsRow.MultiAction
                    && ((PlaybackControlsRow.MultiAction) action).getIndex() == PlayerUI.BUTTON_ON;

            return context.getString(subscribed ?
                    com.liskovsoft.smartyoutubetv2.tv.R.string.utube_subscribed :
                    com.liskovsoft.smartyoutubetv2.tv.R.string.utube_subscribe);
        }

        private static void applyStyle(ActionViewHolder vh) {
            Object tag = vh.view.getTag();
            boolean isPlay = TAG_PLAY.equals(tag);
            boolean isPill = TAG_PILL.equals(tag) && vh.mLabel != null;
            boolean isGrouped = TAG_GROUP_ACTIONS.equals(tag) || TAG_GROUP_SETTINGS.equals(tag);
            boolean isFocused = vh.mFocusableView.hasFocus();

            vh.mIcon.setVisibility(isPill ? View.GONE : View.VISIBLE);
            if (vh.mLabel != null) {
                vh.mLabel.setTextColor(isPill && isFocused ? Color.BLACK : Color.WHITE);
            }

            if (isPill) {
                float density = vh.view.getResources().getDisplayMetrics().density;
                int width = Math.round(vh.mLabel.getPaint().measureText(vh.mPillText) + 32 * density);
                resize(vh.mFocusableView, width, Math.round(36 * density));
            } else {
                resize(vh.mFocusableView, isPlay ? 64 : 36);
                resize(vh.mIcon, isPlay ? 34 : vh.mIsAvatar ? 36 : 28);
            }

            vh.mFocusableView.setBackgroundResource(
                    isPlay ? com.liskovsoft.smartyoutubetv2.tv.R.drawable.utube_play_button :
                    isPill ? com.liskovsoft.smartyoutubetv2.tv.R.drawable.utube_button_pill :
                    isGrouped ? com.liskovsoft.smartyoutubetv2.tv.R.drawable.utube_button_grouped :
                    com.liskovsoft.smartyoutubetv2.tv.R.drawable.utube_button);

            // Dark icon on a white circle. Channel avatar keeps its colors.
            if (isPlay || (isFocused && !vh.mIsAvatar)) {
                vh.mIcon.setColorFilter(Color.BLACK, PorterDuff.Mode.SRC_IN);
            } else {
                vh.mIcon.clearColorFilter();
            }

            float scale = isFocused ? 1.08f : 1f;
            vh.view.setScaleX(scale);
            vh.view.setScaleY(scale);
        }

        private static void resize(View view, int dp) {
            int px = Math.round(dp * view.getResources().getDisplayMetrics().density);
            resize(view, px, px);
        }

        private static void resize(View view, int width, int height) {
            ViewGroup.LayoutParams params = view.getLayoutParams();

            if (params.width != width || params.height != height) {
                params.width = width;
                params.height = height;
                view.setLayoutParams(params);
            }
        }

        // Used inside: com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tweaks.ControlBarPresenter.ViewHolder.bindControlToAction()
        // Restore focus: com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tweaks.ControlBar.onRequestFocusInDescendants()
        @Override
        public void onBindViewHolder(ViewHolder viewHolder, Object item) {
            Action action = (Action) item;
            ActionViewHolder vh = (ActionViewHolder) viewHolder;

            vh.mIcon.setImageDrawable(action.getIcon());
            // UTube: views are reused, so set every property each time
            int padding = action instanceof PaddingAction ? Math.max(((PaddingAction) action).getPadding(), 0) : 0;
            vh.mIcon.setPadding(padding, padding, padding, padding);
            vh.mIsAvatar = padding > 0;
            vh.view.setTag(getTag(action));
            vh.mPillText = TAG_PILL.equals(vh.view.getTag()) ? getPillText(vh.view.getContext(), action) : null;
            applyStyle(vh);
            if (vh.mLabel != null) {
                if (vh.mPillText != null) {
                    vh.mLabel.setText(vh.mPillText);
                } else {
                    vh.mLabel.setText(action.getIcon() == null ? action.getLabel1() : null);
                }
            }
            applyStyle(vh);
            CharSequence contentDescription = TextUtils.isEmpty(action.getLabel2())
                    ? action.getLabel1() : action.getLabel2();
            if (!TextUtils.equals(vh.mFocusableView.getContentDescription(), contentDescription)) {
                vh.mFocusableView.setContentDescription(contentDescription);
                vh.mFocusableView.sendAccessibilityEvent(
                        AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED);

                // MOD: enable control tooltips
                if (tooltipsEnabled) {
                    TooltipCompatHandler.setTooltipText(vh.mFocusableView, action.getLabel1());
                }
            }
        }

        @Override
        public void onUnbindViewHolder(ViewHolder viewHolder) {
            ActionViewHolder vh = (ActionViewHolder) viewHolder;
            vh.mIcon.setImageDrawable(null);
            if (vh.mLabel != null) {
                vh.mLabel.setText(null);
            }
            vh.mFocusableView.setContentDescription(null);
        }

        @Override
        public void setOnClickListener(ViewHolder viewHolder,
                                       View.OnClickListener listener) {
            ((ActionViewHolder) viewHolder).mFocusableView.setOnClickListener(listener);
        }

        public void setOnLongClickListener(ViewHolder viewHolder,
                                       View.OnLongClickListener listener) {
            ((ActionViewHolder) viewHolder).mFocusableView.setOnLongClickListener(listener);
        }
    }
}
