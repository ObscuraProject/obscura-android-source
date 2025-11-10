package market.free.tochka.models;

public class SERPQuery {
    public String sortOrder;
    public String shippingFrom;
    public String shippingTo;
    public Integer page;
    public Integer category;
    public Boolean isDomestic;

    public void plusPage(){
        this.page++;
    }

    public SERPQuery(){
        this.page = 0;
        this.sortOrder = "";
        this.shippingFrom = "";
        this.shippingTo = "";
        this.category = 0;
        this.isDomestic = false;
    }

    public SERPQuery(SERPQuery serpQuery){
        this.page = serpQuery.page;
        this.sortOrder = serpQuery.sortOrder;
        this.shippingFrom = serpQuery.shippingFrom;
        this.shippingTo = serpQuery.shippingTo;
        this.category = serpQuery.category;
        this.isDomestic = serpQuery.isDomestic;
    }

    public SERPQuery(String sortOrder, String shippingFrom, String shippingTo, Integer category, Boolean isDomestic){
        this.page = 0;
        this.sortOrder = sortOrder;
        this.shippingFrom = shippingFrom;
        this.shippingTo = shippingTo;
        this.category = category;
        this.isDomestic = isDomestic;
    }

    public String getHash(){
        return sortOrder + shippingTo + shippingFrom + category + isDomestic;
    }

    @Override
    public int hashCode() {
        return getHash().hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        SERPQuery other = (SERPQuery) obj;
        return getHash().equals(other.getHash());
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
