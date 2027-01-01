package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.chat;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.liskovsoft.mediaserviceinterfaces.data.CommentItem;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.stfalcon.chatkit.messages.MessageHolders;
import com.stfalcon.chatkit.messages.MessagesListStyle;

import java.util.regex.Matcher;

/**
 * A comment: small author line, plain body, likes and replies below.
 */
public class CommentViewHolder extends MessageHolders.IncomingTextMessageViewHolder<ChatItemMessage> {
    private static final int LINK_COLOR = 0xFF8AB4F8;
    private static final int MUTED_COLOR = 0x99FFFFFF;
    private static final String ELLIPSIS = "...";
    // Long comments arrive in parts, see ChatItemMessage.fromSplit
    private static final int MIN_PART_LENGTH = 200;
    private final TextView mAuthor;
    private final View mFooter;
    private final ImageView mLikeIcon;
    private final TextView mLikes;
    private final TextView mReplies;

    public CommentViewHolder(View itemView, Object payload) {
        super(itemView, payload);
        mAuthor = itemView.findViewById(R.id.comment_author);
        mFooter = itemView.findViewById(R.id.comment_footer);
        mLikeIcon = itemView.findViewById(R.id.comment_like_icon);
        mLikes = itemView.findViewById(R.id.comment_likes);
        mReplies = itemView.findViewById(R.id.comment_replies);
    }

    @Override
    public void applyStyle(MessagesListStyle style) {
        int textSize = (int) text.getTextSize();
        super.applyStyle(style);
        // Keep the sizes from the layout. The item itself takes focus, not its text.
        text.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, textSize);
        text.setMovementMethod(null);
        text.setFocusable(false);
        text.setClickable(false);
        text.setLongClickable(false);
    }

    @Override
    public void onBind(ChatItemMessage message) {
        super.onBind(message);

        CommentItem item = message.getCommentItem();

        if (item == null || item.getMessage() == null) {
            return;
        }

        String body = item.getMessage().trim();
        boolean continuation = body.startsWith(ELLIPSIS) && body.length() > MIN_PART_LENGTH;
        boolean hasMore = body.endsWith(ELLIPSIS) && body.length() > MIN_PART_LENGTH;

        text.setText(highlightLinks(body));

        mAuthor.setText(TextUtils.isEmpty(item.getPublishedDate()) ? item.getAuthorName() :
                item.getAuthorName() + "  \u2022  " + item.getPublishedDate());
        mAuthor.setVisibility(continuation ? View.GONE : View.VISIBLE);

        if (userAvatar != null && continuation) {
            userAvatar.setVisibility(View.INVISIBLE);
        }

        boolean hasLikes = !TextUtils.isEmpty(item.getLikeCount()) || item.isLiked();
        mLikeIcon.setVisibility(hasLikes ? View.VISIBLE : View.GONE);
        mLikeIcon.setColorFilter(item.isLiked() ? LINK_COLOR : MUTED_COLOR);
        mLikes.setVisibility(hasLikes ? View.VISIBLE : View.GONE);
        mLikes.setText(item.getLikeCount());
        mLikes.setTextColor(item.isLiked() ? LINK_COLOR : MUTED_COLOR);

        boolean hasReplies = !TextUtils.isEmpty(item.getReplyCount());
        mReplies.setVisibility(hasReplies ? View.VISIBLE : View.GONE);
        mReplies.setText(item.getReplyCount());

        mFooter.setVisibility(!hasMore && (hasLikes || hasReplies) ? View.VISIBLE : View.GONE);
    }

    private static CharSequence highlightLinks(String body) {
        SpannableString result = new SpannableString(body);
        Matcher matcher = Patterns.WEB_URL.matcher(body);

        while (matcher.find()) {
            result.setSpan(new ForegroundColorSpan(LINK_COLOR), matcher.start(), matcher.end(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        return result;
    }
}
