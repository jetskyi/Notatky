package ua.notatky.app;

import android.view.MotionEvent;
import android.widget.ScrollView;

/** Observes user drags without treating search navigation or layout changes as gestures. */
final class NoteSearchScrollView extends ScrollView {
    private final MainActivity activity;
    NoteSearchScrollView(MainActivity activity) {
        super(activity);
        this.activity=activity;
    }
    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        activity.noteSearchTouch(event);
        return super.dispatchTouchEvent(event);
    }
}
