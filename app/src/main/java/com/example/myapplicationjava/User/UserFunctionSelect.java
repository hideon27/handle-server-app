package com.example.myapplicationjava.User;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import android.os.Bundle;
import com.example.myapplicationjava.Fragment.Fragment_core;
import com.example.myapplicationjava.Fragment.Fragment_home;
import com.example.myapplicationjava.Fragment.Fragment_profile;
import com.example.myapplicationjava.Fragment.Fragment_stratum;
import com.example.myapplicationjava.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class UserFunctionSelect extends AppCompatActivity {


    private ViewPager2 viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.user_function_select);


        viewPager = findViewById(R.id.viewpage);
        ViewpageAdapter viewpagerAdapter = new ViewpageAdapter(this);
        viewPager.setAdapter(viewpagerAdapter);

        /*getSupportFragmentManager().beginTransaction().replace(R.id.frame_home, fragment_home).commit();*/

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        bottomNavigationView.setOnItemSelectedListener(nav);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                bottomNavigationView.getMenu().getItem(position).setChecked(true);
            }
        });

    }

    private final NavigationBarView.OnItemSelectedListener nav = menuItem -> {


        if (menuItem.getItemId() == R.id.navigation_home) {
            viewPager.setCurrentItem(0, true);
        } else if (menuItem.getItemId() == R.id.navigation_core) {
            viewPager.setCurrentItem(1, true);
        } else if (menuItem.getItemId() == R.id.navigation_stratum) {
            viewPager.setCurrentItem(2, true);
        } else if (menuItem.getItemId() == R.id.navigation_profile) {
            viewPager.setCurrentItem(3, true);
        }
        else {
            return false;
        }

        return true;
    };  //lambda表达式


    static class ViewpageAdapter extends FragmentStateAdapter {
        public ViewpageAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            Fragment fragment = null;
            switch (position) {
                case 0: {
                    fragment = new Fragment_home();
                    break;
                }

                case 1: {
                    fragment = new Fragment_core();
                    break;
                }

                case 2: {
                    fragment = new Fragment_stratum();
                    break;
                }

                case 3: {
                    fragment = new Fragment_profile();
                    break;
                }

            }
            assert fragment != null;
            return fragment;
        }

        @Override
        public int getItemCount() {
            return 4;
        }
    }


}

