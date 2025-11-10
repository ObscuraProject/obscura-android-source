package market.free.tochka.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Model for return result from serp store with all items.
 */
public class SERPItemStoreCollection {
    public Integer getNumberOfPages() {
        return numberOfPages;
    }

    public Integer getPagesFetched() {
        return pagesFetched;
    }

    public List<SERPItems> getItems() {
        return items;
    }

    public void addItems(List<SERPItems> serpItems, Integer pagesFetched){
        this.items.addAll(serpItems);
        this.pagesFetched = pagesFetched;
    }

    public SERPItemStoreCollection(List<SERPItems> items, Integer numberOfPages ,Integer pagesFetched){
        this.items = new ArrayList<>();
        this.items.addAll(items);
        this.numberOfPages = numberOfPages;
        this.pagesFetched = pagesFetched;
    }

    List<SERPItems> items;
    Integer numberOfPages;
    Integer pagesFetched;
}
