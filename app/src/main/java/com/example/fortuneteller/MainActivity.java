package com.example.fortuneteller;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.fortuneteller.model.DivinationRecord;
import com.example.fortuneteller.ui.ChartFragment;
import com.example.fortuneteller.ui.DictionaryFragment;
import com.example.fortuneteller.ui.DivinationFragment;
import com.example.fortuneteller.ui.HistoryFragment;
import com.example.fortuneteller.ui.HomeFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bottomNavigation = findViewById(R.id.bottom_navigation);

        if (savedInstanceState == null) {
            // Default page on startup is Home (首頁)
            bottomNavigation.setSelectedItemId(R.id.nav_home);
            loadFragment(new HomeFragment());
        }

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            } else if (itemId == R.id.nav_divination) {
                loadFragment(new DivinationFragment());
                return true;
            } else if (itemId == R.id.nav_history) {
                loadFragment(new HistoryFragment());
                return true;
            } else if (itemId == R.id.nav_dictionary) {
                loadFragment(new DictionaryFragment());
                return true;
            }
            return false;
        });
    }

    public void openDivinationTab() {
        bottomNavigation.setSelectedItemId(R.id.nav_divination);
    }

    public void showDivinationChart(DivinationRecord record) {
        ChartFragment chartFragment = ChartFragment.newInstance(record);
        loadFragment(chartFragment);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit();
    }
}
