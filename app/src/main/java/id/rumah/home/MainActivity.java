package id.rumah.home;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

public class MainActivity extends Activity {
    private static final int COLUMNS = 5;
    private GridLayout grid;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(48), dp(27), dp(48), dp(27));
        page.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] {Color.rgb(24, 30, 48), Color.rgb(6, 8, 14)}));
        page.addView(clock("HH:mm", 56));
        page.addView(clock("EEEE, d MMMM yyyy", 18));

        grid = new GridLayout(this);
        grid.setColumnCount(COLUMNS);
        grid.setPadding(dp(8), dp(16), dp(8), dp(16));
        grid.setClipToPadding(false);
        grid.setClipChildren(false);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(grid);
        page.addView(scroll);
        setContentView(page);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fill();
    }

    @Override
    public void onBackPressed() {
        // A home screen has nowhere to go back to.
    }

    private void fill() {
        grid.removeAllViews();
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(query, 0);
        apps.sort((a, b) -> a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));
        for (ResolveInfo app : apps) {
            if (app.activityInfo.packageName.equals(getPackageName())) continue;
            Drawable banner = app.activityInfo.loadBanner(pm);
            Intent launch = new Intent(query)
                    .setComponent(new ComponentName(app.activityInfo.packageName, app.activityInfo.name))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            addTile(app.loadLabel(pm).toString(), banner != null ? banner : app.loadIcon(pm), launch);
        }
        addTile("Setelan", getDrawable(android.R.drawable.ic_menu_preferences),
                new Intent(Settings.ACTION_SETTINGS));
        if (grid.getChildCount() > 0) grid.getChildAt(0).requestFocus();
    }

    private void addTile(String label, Drawable image, Intent launch) {
        int width = (getResources().getDisplayMetrics().widthPixels - dp(112)) / COLUMNS - dp(16);

        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setFocusable(true);
        tile.setClickable(true);

        ImageView picture = new ImageView(this);
        picture.setImageDrawable(image);
        picture.setScaleType(ImageView.ScaleType.FIT_CENTER);
        GradientDrawable card = new GradientDrawable();
        card.setColor(Color.argb(40, 255, 255, 255));
        card.setCornerRadius(dp(10));
        picture.setBackground(card);
        picture.setClipToOutline(true);
        tile.addView(picture, new LinearLayout.LayoutParams(width, width * 9 / 16));

        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(Color.WHITE);
        name.setTextSize(14);
        name.setSingleLine(true);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, dp(8), 0, 0);
        tile.addView(name, new LinearLayout.LayoutParams(width, LinearLayout.LayoutParams.WRAP_CONTENT));

        tile.setOnFocusChangeListener((View v, boolean focused) -> {
            v.animate().scaleX(focused ? 1.1f : 1f).scaleY(focused ? 1.1f : 1f).setDuration(120);
            card.setStroke(focused ? dp(3) : 0, Color.WHITE);
        });
        tile.setOnClickListener(v -> {
            try {
                startActivity(launch);
            } catch (Exception e) {
                Toast.makeText(this, "Tidak bisa dibuka: " + label, Toast.LENGTH_SHORT).show();
            }
        });

        GridLayout.LayoutParams place = new GridLayout.LayoutParams();
        place.setMargins(dp(8), dp(10), dp(8), dp(10));
        grid.addView(tile, place);
    }

    private TextClock clock(String format, int size) {
        TextClock view = new TextClock(this);
        view.setFormat12Hour(format);
        view.setFormat24Hour(format);
        view.setTextSize(size);
        view.setTextColor(Color.WHITE);
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
