package market.free.tochka.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import market.free.tochka.adapters.CatalogAdapter;
import market.free.tochka.helpers.SpacesItemDecoration;
import market.free.tochka.models.Category;
import market.free.tochka.R;
import market.free.tochka.stores.CatalogSyncStore;

import static market.free.tochka.tools.UIHelper.findViews;

/**
 * Fragment category.
 */
public class FragmentCategory extends Fragment {
    public static final String ARG_PAGE = "ARG_PAGE";
    public int mPage;
    public String title;
    private Category[] categories;
    /**
     * New instance fragment category.
     *
     * @param page the page
     * @return the fragment category
     */
    public static FragmentCategory newInstance(int page) {
        Bundle args = new Bundle();
        args.putInt(ARG_PAGE, page);
        FragmentCategory fragment = new FragmentCategory();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mPage = getArguments().getInt(ARG_PAGE);
        }
        try {
            categories = CatalogSyncStore.getInstance().getCategories();
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, final ViewGroup container,
                             Bundle savedInstanceState) {

        final View view = inflater.inflate(R.layout.tab_categories, container, false);
        findViews(view, getContext());

        Integer position = mPage-1;

        Category[] currentCategory = categories[position].getSubcategories();

        List<Category> newCatalog = new ArrayList<>();
        Category root = new Category(categories[position].getId(),0 ,"All in " + categories[position].getNameEn(), null);
        newCatalog.add(root);

        if(currentCategory!=null) {
            newCatalog.addAll(Arrays.asList(currentCategory));
        }

        RecyclerView listRecycle = view.findViewById(R.id.catalogRecycle);
        int spacingInPixels = 15;
        listRecycle.addItemDecoration(new SpacesItemDecoration(spacingInPixels));
        CatalogAdapter adapter = new CatalogAdapter((AppCompatActivity)getActivity(), getContext(), newCatalog);
        RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(getContext(), 2);
        listRecycle.setLayoutManager(mLayoutManager);
        listRecycle.setItemAnimator(new DefaultItemAnimator());
        listRecycle.setAdapter(adapter);

        return view;
    }
}