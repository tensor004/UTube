package com.liskovsoft.smartyoutubetv2.common.misc;

import android.util.LruCache;

import com.liskovsoft.youtubeapi.service.YouTubeServiceManager;

/**
 * UTube: some feeds send only the channel name. This fetches the full line (channel, date, views).
 */
public class VideoInfoLoader {
    public interface OnInfo {
        void onInfo(CharSequence info);
    }

    private static final LruCache<String, CharSequence> sCache = new LruCache<>(300);

    public static void load(String videoId, OnInfo onInfo) {
        CharSequence cached = sCache.get(videoId);

        if (cached != null) {
            onInfo.onInfo(cached);
            return;
        }

        YouTubeServiceManager.instance().getMediaItemService()
                .getMetadataObserve(videoId)
                .subscribe(
                        metadata -> {
                            CharSequence info = metadata.getSecondTitle();

                            if (info != null) {
                                sCache.put(videoId, info);
                                onInfo.onInfo(info);
                            }
                        },
                        error -> {
                            // Not important. The card keeps the channel name.
                        }
                );
    }
}
