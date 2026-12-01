package org.pbt.fasih;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatSeekBar;

/* JADX INFO: loaded from: classes.dex */
public class LabeledSeekBar extends AppCompatSeekBar {
    private String labelText;
    private Rect textBounds;
    private Paint textPaint;

    public LabeledSeekBar(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.labelText = "";
        this.textBounds = new Rect();
        init(context, attributeSet);
    }

    private float dpToPx(float f2) {
        return f2 * getResources().getDisplayMetrics().density;
    }

    private void init(Context context, AttributeSet attributeSet) {
        Paint paint = new Paint(1);
        this.textPaint = paint;
        paint.setTextAlign(Paint.Align.CENTER);
        this.textPaint.setTextSize(spToPx(16.0f));
        this.textPaint.setFakeBoldText(true);
        if (attributeSet != null) {
            TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, new int[]{android.R.attr.text, android.R.attr.contentDescription});
            String string = typedArrayObtainStyledAttributes.getString(0);
            String string2 = typedArrayObtainStyledAttributes.getString(1);
            if (string != null && !string.isEmpty()) {
                setLabelText(string);
            } else if (string2 != null && !string2.isEmpty()) {
                setLabelText(string2);
            }
            typedArrayObtainStyledAttributes.recycle();
        }
    }

    private float spToPx(float f2) {
        return f2 * getResources().getDisplayMetrics().scaledDensity;
    }

    public String getLabelText() {
        return this.labelText;
    }

    @Override // androidx.appcompat.widget.AppCompatSeekBar, android.widget.AbsSeekBar, android.widget.ProgressBar, android.view.View
    public synchronized void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        String str = this.labelText;
        if (str != null && !str.isEmpty()) {
            float width = getWidth() / 2.0f;
            Paint paint = this.textPaint;
            String str2 = this.labelText;
            paint.getTextBounds(str2, 0, str2.length(), this.textBounds);
            float fHeight = ((this.textBounds.height() / 2.0f) + (getHeight() / 2.0f)) - this.textBounds.bottom;
            this.textPaint.setStyle(Paint.Style.STROKE);
            this.textPaint.setStrokeWidth(dpToPx(3.0f));
            this.textPaint.setColor(Color.argb(220, 15, 23, 42));
            canvas.drawText(this.labelText, width, fHeight, this.textPaint);
            this.textPaint.setStyle(Paint.Style.FILL);
            this.textPaint.setColor(-1);
            canvas.drawText(this.labelText, width, fHeight, this.textPaint);
        }
    }

    public void setLabelText(String str) {
        if (str == null) {
            str = "";
        }
        this.labelText = str;
        setContentDescription(str);
        invalidate();
    }

    public LabeledSeekBar(Context context, AttributeSet attributeSet, int i2) {
        super(context, attributeSet, i2);
        this.labelText = "";
        this.textBounds = new Rect();
        init(context, attributeSet);
    }

    public LabeledSeekBar(Context context) {
        super(context, null);
        this.labelText = "";
        this.textBounds = new Rect();
        init(context, null);
    }
}
