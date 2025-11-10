package market.free.tochka.helpers;

import android.graphics.Bitmap;
import android.widget.ImageView;

/**
 * Helper class to async task setting image as finished
 */
public class ImageClassCur {

    /**
     * Sets cur bitmap.
     *
     * @param curBitmap the cur bitmap
     */
    public void setCurBitmap(Bitmap curBitmap) {
        this.curBitmap = curBitmap;
    }

    /**
     * Sets cur img view.
     *
     * @param curImgView the cur img view
     */
    public void setCurImgView(ImageView curImgView) {
        this.curImgView = curImgView;
    }

    /**
     * Sets cur name.
     *
     * @param curName the cur name
     */
    public void setCurName(String curName) {
        this.curName = curName;
    }

    /**
     * Sets cur position.
     *
     * @param curPosition the cur position
     */
    public void setCurPosition(Integer curPosition) {
        this.curPosition = curPosition;
    }

    /**
     * Instantiates a new Image class cur.
     */
    public ImageClassCur(){

    }

    /**
     * Instantiates a new Image class cur.
     *
     * @param curName the cur name
     */
    public ImageClassCur(String curName){
        this.curName = curName;
    }

    /**
     * The Cur position.
     */
    public Integer curPosition;
    /**
     * The Cur bitmap.
     */
    public Bitmap curBitmap;
    /**
     * The Cur name.
     */
    public String curName;
    /**
     * The Cur img view.
     */
    public ImageView curImgView;
}
