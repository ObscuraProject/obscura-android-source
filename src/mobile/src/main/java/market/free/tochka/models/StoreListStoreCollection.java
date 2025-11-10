package market.free.tochka.models;

import java.util.List;
import java.util.Vector;

public class StoreListStoreCollection {
    public Integer getPages() {
        return pages;
    }

    public Integer getPage() {
        return page;
    }

    public List<Store> getItems() {
        return items;
    }

    public void addItems(List<Store> stores, Integer page){
        this.items.addAll(stores);
        this.page = page;
    }

    public StoreListStoreCollection(List<Store> stores,Integer pages, Integer page) {
        this.items = new Vector<>();
        this.items.addAll(stores);
        this.pages = pages;
        this.page = page;

    }

    public List<Store> items;
    public Integer page;
    public Integer pages;
}
