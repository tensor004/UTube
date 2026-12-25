package com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions;

import android.content.Context;

import androidx.core.content.ContextCompat;
import androidx.leanback.widget.Action;

import com.liskovsoft.smartyoutubetv2.tv.R;

public class NotificationsAction extends Action {
    public NotificationsAction(Context context) {
        super(R.id.action_notifications);
        setIcon(ContextCompat.getDrawable(context, R.drawable.utube_ic_bell));
        setLabel1("Notifications");
    }
}
