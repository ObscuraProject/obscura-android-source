package market.free.tochka.helpers;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

/**
 * Spaces item decoration horizontal only (helper class).
 */
public class SpacesItemDecorationHorizontalOnly extends RecyclerView.ItemDecoration {
    private int space;

    /**
     * Instantiates a new Spaces item decoration horizontal only.
     *
     * @param space the space
     */
    public SpacesItemDecorationHorizontalOnly(int space) {
        this.space = space;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view,
                               RecyclerView parent, RecyclerView.State state) {
        outRect.left = space;
        outRect.right = space;
        //outRect.bottom = space;

        // Add top margin only for the first item to avoid double space between items
        //if (parent.getChildLayoutPosition(view) == 0) {
        //outRect.top = space;
        //} else {
        //    outRect.top = 0;
        //}
    }
}