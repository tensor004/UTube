package com.liskovsoft.smartyoutubetv2.tv.presenter;

import androidx.leanback.widget.HorizontalGridView;
import androidx.leanback.widget.ListRowPresenter;
import androidx.leanback.widget.RowPresenter;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

public class CustomListRowPresenter extends ListRowPresenter {
    public CustomListRowPresenter() {
        // No zoom, the white ring marks the focus
        super(androidx.leanback.widget.FocusHighlight.ZOOM_FACTOR_NONE, ViewUtil.FOCUS_DIMMER_ENABLED);
        setSelectEffectEnabled(ViewUtil.ROW_SELECT_EFFECT_ENABLED);
    }

    /**
     * UTube: the focused card stays at the left, cards before it are hidden instead of half shown
     */
    @Override
    protected void initializeRowViewHolder(RowPresenter.ViewHolder holder) {
        super.initializeRowViewHolder(holder);

        HorizontalGridView grid = ((ListRowPresenter.ViewHolder) holder).getGridView();
        grid.setClipToPadding(true);
        grid.setWindowAlignment(HorizontalGridView.WINDOW_ALIGN_NO_EDGE);
        grid.setWindowAlignmentOffsetPercent(HorizontalGridView.WINDOW_ALIGN_OFFSET_PERCENT_DISABLED);
        grid.setWindowAlignmentOffset(grid.getPaddingStart());
        grid.setItemAlignmentOffsetPercent(0);
    }
}
