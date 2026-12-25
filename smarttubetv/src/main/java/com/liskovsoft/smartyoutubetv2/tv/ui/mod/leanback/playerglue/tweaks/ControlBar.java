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
package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tweaks;

import android.graphics.RectF;
import android.graphics.Paint;
import android.graphics.Canvas;
import com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tooltips.ControlButtonPresenterSelector;
import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import java.util.ArrayList;

class ControlBar extends LinearLayout {

    public interface OnChildFocusedListener {

        public void onChildFocusedListener(View child, View focused);
    }

    private final Paint mGroupPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mGroupRect = new RectF();
    private int mChildMarginFromCenter;
    private OnChildFocusedListener mOnChildFocusedListener;
    // Can't set to static. Because we have two control bars.
    private int mLastFocusIndex = -1;
    // MOD: Sync focus index between rows
    private static int sSharedFocusIndex = -1;
    private boolean mIsSharedFocusEnabled = true;
    private boolean mDefaultFocusToMiddle = true;
    private boolean mFocusRecovery = true;

    public ControlBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        resetFocus(); // MOD: reset global focus index
        mGroupPaint.setColor(0x33FFFFFF);
    }

    public ControlBar(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        resetFocus(); // MOD: reset global focus index
        mGroupPaint.setColor(0x33FFFFFF);
    }

    void setDefaultFocusToMiddle(boolean defaultFocusToMiddle) {
        mDefaultFocusToMiddle = defaultFocusToMiddle;
    }

    /**
     * MOD: enable/disable focus restoration
     */
    void setFocusRecovery(boolean focusRecovery) {
        mFocusRecovery = focusRecovery;
    }

    /**
     * MOD: synced navigation between rows
     */
    void setSharedFocusEnabled(boolean enabled) {
        mIsSharedFocusEnabled = enabled;
    }

    void resetFocus() {
        setFocusIndex(-1);
    }

    /**
     * UTube: position of the play button, -1 if this bar has no transport controls
     */
    private int getPlayIndex() {
        for (int i = 0; i < getChildCount(); i++) {
            if (ControlButtonPresenterSelector.TAG_PLAY.equals(getChildAt(i).getTag())) {
                return i;
            }
        }

        return -1;
    }

    int getDefaultFocusIndex() {
        if (getPlayIndex() >= 0) {
            return getPlayIndex();
        }

        return mDefaultFocusToMiddle ? getChildCount() / 2 : 0;
    }

    @Override
    protected boolean onRequestFocusInDescendants(int direction, Rect previouslyFocusedRect) {
        if (getChildCount() > 0) {
            // MOD: fix situation when rows have different length
            if (getFocusIndex() >= getChildCount()) {
                setFocusIndex(getChildCount() - 1);
            }

            int index = getFocusIndex() >= 0 && getFocusIndex() < getChildCount()
                    ? getFocusIndex() : getDefaultFocusIndex();

            if (getChildAt(index).requestFocus(direction, previouslyFocusedRect)) {
                return true;
            }
        }
        return super.onRequestFocusInDescendants(direction, previouslyFocusedRect);
    }

    @Override
    public void addFocusables(ArrayList<View> views, int direction, int focusableMode) {
        if ((direction == ViewGroup.FOCUS_UP || direction == ViewGroup.FOCUS_DOWN)) {
            if (getFocusIndex() >= 0 && getFocusIndex() < getChildCount()) {
                views.add(getChildAt(getFocusIndex()));
            } else if (getChildCount() > 0) {
                views.add(getChildAt(getDefaultFocusIndex()));
            }
        } else {
            super.addFocusables(views, direction, focusableMode);
        }
    }

    public void setOnChildFocusedListener(OnChildFocusedListener listener) {
        mOnChildFocusedListener = listener;
    }

    public void setChildMarginFromCenter(int marginFromCenter) {
        mChildMarginFromCenter = marginFromCenter;
    }

    @Override
    public void requestChildFocus(View child, View focused) {
        super.requestChildFocus(child, focused);
        if (mFocusRecovery) {
            setFocusIndex(indexOfChild(child));
        }
        if (mOnChildFocusedListener != null) {
            mOnChildFocusedListener.onChildFocusedListener(child, focused);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        if (getPlayIndex() >= 0 && MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED) {
            setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), getMeasuredHeight());
            return;
        }
        if (mChildMarginFromCenter <= 0) {
            return;
        }

        int totalExtraMargin = 0;
        for (int i = 0; i < getChildCount() - 1; i++) {
            View first = getChildAt(i);
            View second = getChildAt(i+1);
            int measuredWidth = first.getMeasuredWidth() + second.getMeasuredWidth();
            int marginStart = mChildMarginFromCenter - measuredWidth / 2;
            LayoutParams lp = (LayoutParams) second.getLayoutParams();
            int extraMargin = marginStart - lp.getMarginStart();
            lp.setMarginStart(marginStart);
            second.setLayoutParams(lp);
            totalExtraMargin += extraMargin;
        }
        setMeasuredDimension(getMeasuredWidth() + totalExtraMargin, getMeasuredHeight());
    }

    /**
     * UTube: one row with three groups. Start: everything before the transport buttons,
     * center: previous/play/next, end: the rest.
     */
    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int play = getPlayIndex();

        if (play < 0) {
            super.onLayout(changed, l, t, r, b);
            return;
        }

        int first = play > 0 && isTransport(play - 1) ? play - 1 : play;
        int last = play + 1 < getChildCount() && isTransport(play + 1) ? play + 1 : play;
        int gap = dp(4);
        int centerGap = dp(8);
        int width = r - l;

        int startWidth = groupWidth(0, first - 1, gap);
        int endWidth = groupWidth(last + 1, getChildCount() - 1, gap);
        int centerWidth = groupWidth(first, last, centerGap);

        // Play button stays in the middle of the screen unless a side group needs the space
        int centerStart = (width - centerWidth) / 2;
        centerStart = Math.min(centerStart, width - endWidth - centerGap - centerWidth);
        centerStart = Math.max(centerStart, startWidth + centerGap);

        layoutGroup(0, first - 1, 0, gap);
        layoutGroup(first, last, centerStart, centerGap);
        layoutGroup(last + 1, getChildCount() - 1, width - endWidth, gap);
    }

    private boolean isTransport(int index) {
        return ControlButtonPresenterSelector.TAG_TRANSPORT.equals(getChildAt(index).getTag());
    }

    private int gapBefore(int index, int gap) {
        String group = groupOf(index);

        // Buttons of one group touch, groups are apart
        if (group != null && group.equals(groupOf(index - 1))) {
            return 0;
        }

        return group != null || groupOf(index - 1) != null ? dp(10) : gap;
    }

    private String groupOf(int index) {
        Object tag = index >= 0 && index < getChildCount() ? getChildAt(index).getTag() : null;

        return ControlButtonPresenterSelector.TAG_GROUP_ACTIONS.equals(tag)
                || ControlButtonPresenterSelector.TAG_GROUP_SETTINGS.equals(tag) ? (String) tag : null;
    }

    private int groupWidth(int from, int to, int gap) {
        int width = 0;

        for (int i = from; i <= to; i++) {
            width += getChildAt(i).getMeasuredWidth() + (i > from ? gapBefore(i, gap) : 0);
        }

        return width;
    }

    private void layoutGroup(int from, int to, int x, int gap) {
        for (int i = from; i <= to; i++) {
            View child = getChildAt(i);
            x += i > from ? gapBefore(i, gap) : 0;
            int top = (getMeasuredHeight() - child.getMeasuredHeight()) / 2;
            child.layout(x, top, x + child.getMeasuredWidth(), top + child.getMeasuredHeight());
            x += child.getMeasuredWidth();
        }
    }

    /**
     * UTube: a shared translucent background behind each group
     */
    @Override
    protected void dispatchDraw(Canvas canvas) {
        int first = -1;

        for (int i = 0; i < getChildCount(); i++) {
            String group = groupOf(i);

            if (group == null) {
                continue;
            }

            if (!group.equals(groupOf(i - 1))) {
                first = i;
            }

            if (!group.equals(groupOf(i + 1))) {
                float half = dp(20);
                float middle = getHeight() / 2f;
                mGroupRect.set(getChildAt(first).getLeft() - dp(2), middle - half,
                        getChildAt(i).getRight() + dp(2), middle + half);
                canvas.drawRoundRect(mGroupRect, half, half, mGroupPaint);
            }
        }

        super.dispatchDraw(canvas);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void setFocusIndex(int index) {
        mLastFocusIndex = index;
        if (index != -1) // don't reset global focus between player launches
            sSharedFocusIndex = index;
    }

    private int getFocusIndex() {
        return mIsSharedFocusEnabled ? sSharedFocusIndex : mLastFocusIndex;
    }
}
