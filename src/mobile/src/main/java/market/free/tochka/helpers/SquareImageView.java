package market.free.tochka.helpers;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ImageView;

/**
 * Square image view (helper class).
 */
public class SquareImageView extends ImageView {

    /**
     * Instantiates a new Square image view.
     *
     * @param context the context
     */
    public SquareImageView(Context context) {
        super(context);
    }

    /**
     * Instantiates a new Square image view.
     *
     * @param context the context
     * @param attrs   the attrs
     */
    public SquareImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * Instantiates a new Square image view.
     *
     * @param context      the context
     * @param attrs        the attrs
     * @param defStyleAttr the def style attr
     */
    public SquareImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        int width = getMeasuredWidth();
        setMeasuredDimension(width, width);
    }

}