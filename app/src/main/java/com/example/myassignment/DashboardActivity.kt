package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class DashboardActivity extends AppCompatActivity {
    private static final String[] TAB_TITLES = {"All", "Pending", "Completed"};
    private DatabaseHelper db;
    private DrawerLayout drawer;
    private ViewPager2 pager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        db = new DatabaseHelper(this);

        // Toolbar + Options Menu
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Navigation Drawer
        drawer = findViewById(R.id.drawerLayout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar,
                R.string.drawer_open, R.string.drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        NavigationView nav = findViewById(R.id.navView);
        nav.setCheckedItem(R.id.nav_all);
        nav.setNavigationItemSelectedListener(this::onDrawerItem);

        // Tabs (TabLayout + ViewPager2)
        pager = findViewById(R.id.viewPager);
        pager.setAdapter(new FragmentStateAdapter((FragmentActivity) this) {
            @NonNull @Override public Fragment createFragment(int position) {
                int filter = position == 0 ? -1 : (position == 1 ? 0 : 1);
                return TasksFragment.newInstance(filter);
            }
            @Override public int getItemCount() { return TAB_TITLES.length; }
        });
        new TabLayoutMediator((TabLayout) findViewById(R.id.tabLayout), pager,
                (tab, pos) -> tab.setText(TAB_TITLES[pos])).attach();

        findViewById(R.id.fabAdd).setOnClickListener(v -> showTaskDialog(null));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) drawer.closeDrawer(GravityCompat.START);
                else { setEnabled(false); getOnBackPressedDispatcher().onBackPressed(); }
            }
        });
    }

    public DatabaseHelper getDb() { return db; }

    /** Tell every tab to reload from SQLite. */
    public void notifyDataChanged() {
        getSupportFragmentManager().setFragmentResult("refresh", new Bundle());
    }

    // ---------- Options Menu ----------
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_options, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add) { showTaskDialog(null); return true; }
        if (id == R.id.action_clear) {
            db.deleteCompleted();
            notifyDataChanged();
            Toast.makeText(this, "Completed tasks cleared", Toast.LENGTH_SHORT).show();
            return true;
        }
        if (id == R.id.action_logout) { logout(); return true; }
        return super.onOptionsItemSelected(item);
    }

    // ---------- Navigation Drawer ----------
    private boolean onDrawerItem(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_all) pager.setCurrentItem(0);
        else if (id == R.id.nav_pending) pager.setCurrentItem(1);
        else if (id == R.id.nav_completed) pager.setCurrentItem(2);
        else if (id == R.id.nav_add) showTaskDialog(null);
        else if (id == R.id.nav_about) {
            new AlertDialog.Builder(this).setTitle("About")
                    .setMessage("Ahmed's App\nMobile App Development - Assignment 3\nSZABIST Islamabad")
                    .setPositiveButton("OK", null).show();
        } else if (id == R.id.nav_logout) logout();
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    private void logout() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    // ---------- Add / Edit dialog ----------
    public void showTaskDialog(final Task existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_task, null);
        final EditText etTitle = view.findViewById(R.id.etTaskTitle);
        final EditText etDesc = view.findViewById(R.id.etTaskDesc);
        if (existing != null) {
            etTitle.setText(existing.getTitle());
            etDesc.setText(existing.getDescription());
        }
        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Task" : "Edit Task")
                .setView(view)
                .setPositiveButton("Save", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();
                    if (title.isEmpty()) {
                        Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (existing == null) db.insert(title, desc);
                    else { existing.setTitle(title); existing.setDescription(desc); db.update(existing); }
                    notifyDataChanged();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
