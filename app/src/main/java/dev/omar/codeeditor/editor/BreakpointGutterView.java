package dev.omar.codeeditor.editor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.HashSet;
import java.util.Set;

import io.github.rosemoe.sora.widget.CodeEditor;

public class BreakpointGutterView extends View {

    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Set<Integer> breakpoints = new HashSet<>();
    private CodeEditor editor;
    private OnBreakpointClickListener listener;

    public interface OnBreakpointClickListener {
        void onBreakpointClicked(int line, boolean isAdded);
    }

    public BreakpointGutterView(Context context) {
        super(context);
        init();
    }

    public BreakpointGutterView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        dotPaint.setColor(0xffff5252); // Android Studio debug breakpoint red (#FF5252)
        dotPaint.setStyle(Paint.Style.FILL);

        innerPaint.setColor(0xffffffff);
        innerPaint.setStyle(Paint.Style.FILL);
    }

    public void attachEditor(CodeEditor editor) {
        this.editor = editor;
    }

    public void setOnBreakpointClickListener(OnBreakpointClickListener listener) {
        this.listener = listener;
    }

    public Set<Integer> getBreakpoints() {
        return breakpoints;
    }

    public void toggleBreakpoint(int line) {
        boolean added;
        if (breakpoints.contains(line)) {
            breakpoints.remove(line);
            added = false;
        } else {
            breakpoints.add(line);
            added = true;
        }
        invalidate();
        if (listener != null) {
            listener.onBreakpointClicked(line, added);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            float y = event.getY();
            int lineHeight = editor != null ? editor.getRowHeight() : 50;
            if (lineHeight <= 0) lineHeight = 50;

            int offsetY = editor != null ? editor.getOffsetY() : 0;
            int line = (int) ((y + offsetY) / lineHeight);
            line = Math.max(0, line);

            toggleBreakpoint(line);
            performClick();
            return true;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (editor == null) return;

        int lineHeight = editor.getRowHeight();
        if (lineHeight <= 0) lineHeight = 50;
        int offsetY = editor.getOffsetY();

        canvas.save();
        canvas.translate(0, -offsetY);

        float cx = getWidth() / 2f;
        float radius = Math.min(cx, lineHeight / 3f) - 4f;
        if (radius < 4f) radius = 8f;

        for (int line : breakpoints) {
            float cy = (line * lineHeight) + (lineHeight / 2f);
            // Draw Android Studio style debug breakpoint dot (LineSideIcon)
            canvas.drawCircle(cx, cy, radius, dotPaint);
            canvas.drawCircle(cx, cy, radius * 0.35f, innerPaint);
        }

        canvas.restore();

        // Periodically invalidate while editor might be scrolling so gutter stays in sync
        postInvalidateOnAnimation();
    }
}
