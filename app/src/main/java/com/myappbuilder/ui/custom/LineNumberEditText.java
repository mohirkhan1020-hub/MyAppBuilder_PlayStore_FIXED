package com.myappbuilder.ui.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Spannable;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatEditText;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LineNumberEditText extends AppCompatEditText {
    private final Rect rect = new Rect();
    private final Paint paint = new Paint();
    private final Handler debounceHandler = new Handler(Looper.getMainLooper());
    private Runnable highlightTask;
    private boolean isHighlighting = false;

    private static final Pattern KEYWORDS = Pattern.compile(
            "\\b(package|import|public|private|protected|class|interface|extends|implements|void|int|boolean|long|double|float|String|return|new|if|else|for|while|try|catch|final|static|null|true|false|this|super)\\b"
    );
    private static final Pattern ANNOTATIONS = Pattern.compile("@[A-Za-z0-9_]+");
    private static final Pattern STRINGS = Pattern.compile("\"([^\\\"]|\\.)*\"");
    private static final Pattern COMMENTS = Pattern.compile("//.*");

    public LineNumberEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.parseColor("#64748B"));
        paint.setTextSize(32f);
        paint.setAntiAlias(true);
        setPadding(95, getPaddingTop(), getPaddingRight(), getPaddingBottom());

        addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (isHighlighting) return;
                if (highlightTask != null) debounceHandler.removeCallbacks(highlightTask);
                // 300ms debounce prevents UI lag on large files
                highlightTask = () -> {
                    if (s.length() > 18000) return; // Skip heavy regex on huge files for 60fps speed
                    isHighlighting = true;
                    applySyntaxHighlight(s);
                    isHighlighting = false;
                };
                debounceHandler.postDelayed(highlightTask, 300);
            }
        });
    }

    private void applySyntaxHighlight(Editable e) {
        ForegroundColorSpan[] oldSpans = e.getSpans(0, e.length(), ForegroundColorSpan.class);
        for (ForegroundColorSpan span : oldSpans) e.removeSpan(span);

        highlightPattern(e, KEYWORDS, Color.parseColor("#C084FC"));
        highlightPattern(e, ANNOTATIONS, Color.parseColor("#FACC15"));
        highlightPattern(e, STRINGS, Color.parseColor("#4ADE80"));
        highlightPattern(e, COMMENTS, Color.parseColor("#64748B"));
    }

    private void highlightPattern(Editable e, Pattern p, int color) {
        Matcher m = p.matcher(e);
        while (m.find()) {
            e.setSpan(new ForegroundColorSpan(color), m.start(), m.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int baseline = getBaseline();
        int maxLines = Math.min(getLineCount(), 500);
        for (int i = 0; i < maxLines; i++) {
            canvas.drawText(String.valueOf(i + 1), rect.left + 16, baseline, paint);
            baseline += getLineHeight();
        }
        super.onDraw(canvas);
    }
}
