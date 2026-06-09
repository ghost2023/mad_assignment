package com.school.eventgates.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.school.eventgates.R;
import com.school.eventgates.data.FakeDataSource;
import com.school.eventgates.databinding.ActivityMainBinding;
import com.school.eventgates.model.User;
import com.school.eventgates.ui.bouncer.BouncerDashboardFragment;
import com.school.eventgates.ui.bouncer.BouncerScheduleFragment;
import com.school.eventgates.ui.events.EventDetailFragment;
import com.school.eventgates.ui.events.EventFormFragment;
import com.school.eventgates.ui.organizer.BouncerManagementFragment;
import com.school.eventgates.ui.organizer.OrganizerDashboardFragment;
import com.school.eventgates.ui.participant.ParticipantDashboardFragment;
import com.school.eventgates.ui.profile.ProfileFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        FakeDataSource data = FakeDataSource.getInstance();
        User currentUser = data.getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }

        configureNavigation(currentUser);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                int backStackCount = getSupportFragmentManager().getBackStackEntryCount();
                if (backStackCount > 0) {
                    getSupportFragmentManager().popBackStack();
                    if (backStackCount == 1) {
                        showMainNavigation();
                    } else if (binding != null) {
                        binding.bottomNavigation.setVisibility(View.GONE);
                    }
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            binding.bottomNavigation.setVisibility(View.VISIBLE);
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_explore) {
                selectedFragment = ParticipantDashboardFragment.newInstance(0);
            } else if (itemId == R.id.nav_passes) {
                selectedFragment = ParticipantDashboardFragment.newInstance(1);
            } else if (itemId == R.id.nav_events) {
                selectedFragment = new OrganizerDashboardFragment();
            } else if (itemId == R.id.nav_team) {
                selectedFragment = new BouncerManagementFragment();
            } else if (itemId == R.id.nav_door) {
                selectedFragment = new BouncerDashboardFragment();
            } else if (itemId == R.id.nav_schedule) {
                selectedFragment = new BouncerScheduleFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });

        binding.bottomNavigation.setSelectedItemId(defaultNavItem(currentUser.getRole()));
    }

    private void configureNavigation(User currentUser) {
        Menu menu = binding.bottomNavigation.getMenu();
        menu.clear();
        if (currentUser.getRole() == User.Role.ORGANIZER) {
            menu.add(Menu.NONE, R.id.nav_events, Menu.NONE, "Events").setIcon(android.R.drawable.ic_menu_agenda);
            menu.add(Menu.NONE, R.id.nav_team, Menu.NONE, "Bouncers").setIcon(android.R.drawable.ic_menu_manage);
        } else if (currentUser.getRole() == User.Role.BOUNCER) {
            menu.add(Menu.NONE, R.id.nav_door, Menu.NONE, "Door").setIcon(android.R.drawable.ic_menu_view);
            menu.add(Menu.NONE, R.id.nav_schedule, Menu.NONE, "Schedule").setIcon(android.R.drawable.ic_menu_my_calendar);
        } else {
            menu.add(Menu.NONE, R.id.nav_explore, Menu.NONE, "Explore").setIcon(android.R.drawable.ic_menu_search);
            menu.add(Menu.NONE, R.id.nav_passes, Menu.NONE, "Passes").setIcon(android.R.drawable.ic_menu_agenda);
        }
        menu.add(Menu.NONE, R.id.nav_profile, Menu.NONE, "Profile").setIcon(android.R.drawable.ic_menu_myplaces);
    }

    private int defaultNavItem(User.Role role) {
        if (role == User.Role.ORGANIZER) return R.id.nav_events;
        if (role == User.Role.BOUNCER) return R.id.nav_door;
        return R.id.nav_explore;
    }

    public void openEventDetail(String eventId) {
        openSecondaryPage(EventDetailFragment.newInstance(eventId));
    }

    public void openEventForm(String eventId) {
        openSecondaryPage(EventFormFragment.newInstance(eventId));
    }

    public void showMainNavigation() {
        if (binding != null) binding.bottomNavigation.setVisibility(View.VISIBLE);
    }

    private void openSecondaryPage(Fragment fragment) {
        if (binding != null) binding.bottomNavigation.setVisibility(View.GONE);
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.slide_in_left, android.R.anim.slide_out_right,
                        android.R.anim.slide_in_left, android.R.anim.slide_out_right)
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}
