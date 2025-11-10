package market.free.tochka.helpers;

import android.view.View;

/**
 * The interface Click listener.
 */
public interface ClickListener{
    /**
     * On click.
     *
     * @param view     the view
     * @param position the position
     */
    void onClick(View view, int position);

    /**
     * On long click.
     *
     * @param view     the view
     * @param position the position
     */
    void onLongClick(View view, int position);
}