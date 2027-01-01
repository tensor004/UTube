#!/usr/bin/env python3
"""Emulator test only: the comments button shows sample comments (YouTube blocks signed-out emulators)."""
p = 'common/src/main/java/com/liskovsoft/smartyoutubetv2/common/app/models/playback/controllers/CommentsController.java'
s = open(p, 'rb').read().decode().replace('\r\n', '\n')


def sub(a, b):
    global s
    assert s.count(a) == 1, a
    s = s.replace(a, b)


sub('if (mCommentsKey != null && mLiveChatKey == null) {', 'if (true) {')
sub('if (mCommentsKey == null && mLiveChatKey == null) {', 'if (false) {')
sub('if (mCommentsKey == null) {\n            return;', 'if (false) {\n            return;')
sub('                loadComments(this, mCommentsKey);\n', '                addCommentGroup(sample());\n')
s = s.rstrip()[:-1] + """
    @Override
    public boolean onKeyDown(int keyCode) {
        if (keyCode == android.view.KeyEvent.KEYCODE_PROG_RED) {
            openCommentsDialog();
            return true;
        }
        return false;
    }
    private static CommentGroup sample() {
        java.util.List<CommentItem> list = new java.util.ArrayList<>();
        list.add(item("1", "@adda247-skills", "Join the free live classes today: https://www.youtube.com/watch?v=abcdefghijk&list=PL1234567890 and follow us for daily updates.", "53", "20 hours ago", "8 replies"));
        list.add(item("2", "@anita", "Great explanation, thank you so much!", "12", "2 days ago", null));
        list.add(item("3", "@rahul_k", "The part at 12:40 finally made it click for me.", null, "5 days ago", "1 reply"));
        list.add(item("4", "@meera", "Please make a follow up video on this topic.", "4", "1 week ago", null));
        list.add(item("5", "@sam", "Watching this on the TV with the whole family.", "1", "1 week ago", null));
        return new CommentGroup() {
            @Override
            public java.util.List<CommentItem> getComments() { return list; }
            @Override
            public String getNextCommentsKey() { return null; }
        };
    }

    private static CommentItem item(String id, String name, String text, String likes, String date, String replies) {
        return new CommentItem() {
            @Override public String getId() { return id; }
            @Override public String getMessage() { return text; }
            @Override public String getAuthorName() { return name; }
            @Override public String getAuthorPhoto() { return "https://i.ytimg.com/vi/aqz-KE-bpKQ/default.jpg"; }
            @Override public String getPublishedDate() { return date; }
            @Override public String getNestedCommentsKey() { return null; }
            @Override public boolean isLiked() { return false; }
            @Override public String getLikeCount() { return likes; }
            @Override public String getReplyCount() { return replies; }
            @Override public boolean isEmpty() { return false; }
        };
    }
}
"""
open(p, 'w').write(s)
