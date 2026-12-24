package com.liskovsoft.smartyoutubetv2.tv.presenter;

import androidx.leanback.widget.Row;

import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;

/**
 * UTube: the banner at the top of the home screen
 */
public class FeaturedRow extends Row {
    private final Video mVideo;

    public FeaturedRow(Video video) {
        mVideo = video;
    }

    public Video getVideo() {
        return mVideo;
    }
}
