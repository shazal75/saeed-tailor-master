package com.saeedtailor.master.ui;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;

import androidx.appcompat.widget.AppCompatImageView;

public class ZoomImageView extends AppCompatImageView {
    private Matrix matrix = new Matrix();
    private float[] mValues = new float[9];
    private float scale = 1f;
    private float minScale = 1f;
    private float maxScale = 5f;
    private PointF last = new PointF();
    private boolean dragging = false;
    private ScaleGestureDetector scaleDetector;
    private GestureDetector gestureDetector;

    public ZoomImageView(Context context) {
        super(context);
        init(context);
    }

    public ZoomImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context ctx) {
        setScaleType(ScaleType.FIT_CENTER);
        scaleDetector = new ScaleGestureDetector(ctx, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector d) {
                float factor = d.getScaleFactor();
                float prev = scale;
                scale *= factor;
                if (scale > maxScale) {
                    scale = maxScale;
                    factor = maxScale / prev;
                } else if (scale < minScale) {
                    scale = minScale;
                    factor = minScale / prev;
                }
                if (scale <= 1.01f) {
                    resetZoom();
                } else {
                    setScaleType(ScaleType.MATRIX);
                    matrix.postScale(factor, factor, d.getFocusX(), d.getFocusY());
                    setImageMatrix(matrix);
                }
                return true;
            }
        });

        gestureDetector = new GestureDetector(ctx, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                if (scale > 1.2f) {
                    resetZoom();
                } else {
                    fitCenterToMatrix();
                    setScaleType(ScaleType.MATRIX);
                    scale = 2.5f;
                    matrix.postScale(2.5f, 2.5f, e.getX(), e.getY());
                    setImageMatrix(matrix);
                }
                return true;
            }
        });
    }

    private void fitCenterToMatrix() {
        if (getDrawable() == null || getWidth() == 0 || getHeight() == 0) return;
        float dw = getDrawable().getIntrinsicWidth();
        float dh = getDrawable().getIntrinsicHeight();
        float vw = getWidth();
        float vh = getHeight();
        float s = Math.min(vw / dw, vh / dh);
        float dx = (vw - dw * s) / 2f;
        float dy = (vh - dh * s) / 2f;
        matrix.reset();
        matrix.postScale(s, s);
        matrix.postTranslate(dx, dy);
    }

    public void resetZoom() {
        scale = 1f;
        setScaleType(ScaleType.FIT_CENTER);
        matrix.reset();
        invalidate();
    }

    public void zoomBy(float factor) {
        if (scale == 1f && factor > 1f) {
            fitCenterToMatrix();
            setScaleType(ScaleType.MATRIX);
        }
        float next = Math.max(minScale, Math.min(maxScale, scale * factor));
        if (next <= 1.02f) {
            resetZoom();
            return;
        }
        float ratio = next / scale;
        scale = next;
        matrix.postScale(ratio, ratio, getWidth() / 2f, getHeight() / 2f);
        setImageMatrix(matrix);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);
        if (scale > 1.02f) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            PointF curr = new PointF(event.getX(), event.getY());
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    last.set(curr);
                    dragging = true;
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (dragging && !scaleDetector.isInProgress()) {
                        matrix.postTranslate(curr.x - last.x, curr.y - last.y);
                        setImageMatrix(matrix);
                        last.set(curr);
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    break;
            }
        }
        return true;
    }
}
