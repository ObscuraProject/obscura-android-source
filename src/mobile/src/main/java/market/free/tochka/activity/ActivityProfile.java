package market.free.tochka.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

import market.free.tochka.fragmentadapters.FragmentProfileAdapter;
import market.free.tochka.R;

import static market.free.tochka.tools.BottomMenuHelper.initBottomMenu;
import static market.free.tochka.tools.Theming.applyTheme;
import static market.free.tochka.tools.UIHelper.checkSecuredActivity;
import static market.free.tochka.tools.UIHelper.setupDrawer;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Activity showing profile settings with all tabs.
 */
public class ActivityProfile extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_profile);

        ActivityStart.workData.setCurrentActivity(this.getClass().toString());

        setupDrawer(getApplicationContext(), this);

        //getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle("Hello @" + ActivityStart.workData.getLogin());

        ViewPager viewPager = findViewById(R.id.viewpager);
        viewPager.setAdapter(
                new FragmentProfileAdapter(getSupportFragmentManager(), ActivityProfile.this));

        TabLayout tabLayout = findViewById(R.id.sliding_tabs);
        tabLayout.setupWithViewPager(viewPager);

        if (getIntent().getExtras() != null) {
            TabLayout.Tab tab = tabLayout.getTabAt(getIntent().getExtras().getInt("tpage", 0));
            tab.select();
        }

        initBottomMenu(this, "");

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);

        applyTheme(this, null, getApplicationContext());
    }

    @Override
    public boolean onSupportNavigateUp() {
        Intent i = new Intent(ActivityProfile.this, ActivitySerp.class);
        startActivity(i);
        finish();
        return true;
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        return true;
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        checkSecuredActivity(this);
    }
}
