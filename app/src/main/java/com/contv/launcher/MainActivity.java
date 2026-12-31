package com.contv.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {

    
    int[] wallpaperColors() {
        switch (getPreferences(0).getInt("wallpaper", 5)) {
            case 1:
                return new int[]{0xff182848, 0xff050914};
            case 2:
                return new int[]{0xff134e5e, 0xff071e26};
            case 3:
                return new int[]{0xff42275a, 0xff10091c};
            case 4:
                return new int[]{0xff434343, 0xff111111};
            default:
                return new int[]{0xff000000, 0xff000000};
        }
    }

int dp(float n) {
        return (int)(n * getResources().getDisplayMetrics().density);
    }

    GradientDrawable bg(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(12));
        d.setStroke(dp(3), stroke);
        return d;
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().getDecorView().setSystemUiVisibility(5894);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(36), dp(20), dp(36), dp(20));

        root.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            wallpaperColors()
        ));

        LinearLayout header = new LinearLayout(this);

        TextView title = new TextView(this);
        title.setText("");
        title.setTextSize(34);
        title.setTextColor(Color.WHITE);
        header.addView(title,
            new LinearLayout.LayoutParams(0, -2, 1));

        TextClock clock = new TextClock(this);
        clock.setFormat24Hour("HH:mm");
        clock.setFormat12Hour("HH:mm");
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(22);
        header.addView(clock, 0);
        title.setVisibility(View.INVISIBLE);
        header.setGravity(Gravity.CENTER_VERTICAL);
        Button settings = new Button(this);
        settings.setText("⚙");
        settings.setTextColor(Color.WHITE);
        settings.setFocusable(true);
        settings.setBackground(roundControl(0xff242424, Color.TRANSPARENT));
        settings.setOnFocusChangeListener((v, focused) ->
            v.setBackground(roundControl(0xff242424,
                focused ? Color.WHITE : Color.TRANSPARENT)));
        settings.setOnClickListener(v -> {
            try {
                startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
            } catch (Exception e) {
                Toast.makeText(this, "Cannot open settings", Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams sp =
            new LinearLayout.LayoutParams(dp(60), dp(44));
        sp.setMargins(dp(20), 0, 0, 0);
        header.addView(settings, sp);


        
        Button manage = new Button(this);
        manage.setText("Apps");
        manage.setTextColor(Color.WHITE);
        manage.setFocusable(true);
        manage.setBackground(roundControl(0xff242424, Color.TRANSPARENT));
        manage.setOnFocusChangeListener((v, focused) ->
            v.setBackground(roundControl(0xff242424,
                focused ? Color.WHITE : Color.TRANSPARENT)));
        
manage.setOnClickListener(v -> {
    new android.app.AlertDialog.Builder(this)
        .setTitle("App Manager")
        .setItems(new String[]{
            "Hidden apps",
            "Restore all hidden apps",
            "Manage installed apps"
        }, (d, w) -> {

            if (w == 0) {
                showHiddenApps();
            } else if (w == 1) {
                android.content.SharedPreferences prefs =
                    getPreferences(0);
                android.content.SharedPreferences.Editor editor =
                    prefs.edit();

                for (String key : prefs.getAll().keySet()) {
                    if (key.startsWith("hidden_"))
                        editor.remove(key);
                }
                editor.apply();
                recreate();
            } else {
                try {
                    startActivity(new Intent(
                        android.provider.Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS));
                } catch (Exception e) {
                    startActivity(new Intent(
                        android.provider.Settings.ACTION_SETTINGS));
                }
            }
        })
        .setNegativeButton("Cancel", null)
        .show();
});

header.addView(manage);

        Button wallpaper = new Button(this);
        wallpaper.setText("Theme");
        wallpaper.setTextColor(Color.WHITE);
        wallpaper.setFocusable(true);
        wallpaper.setBackground(roundControl(0xff242424, Color.TRANSPARENT));

        wallpaper.setOnFocusChangeListener((v, focused) ->
            v.setBackground(roundControl(0xff242424,
                focused ? Color.WHITE : Color.TRANSPARENT)));

        wallpaper.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(this)
                .setTitle("Choose wallpaper")
                .setSingleChoiceItems(new String[]{
                    "Pure Black",
                    "Midnight Blue",
                    "Ocean",
                    "Purple",
                    "Graphite", "Dynamic Background"
                }, getPreferences(0).getInt("wallpaper", 5),
                (dialog, which) -> {
                    getPreferences(0).edit()
                        .putInt("wallpaper", which).apply();
                    dialog.dismiss();
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show();
        });

        header.addView(wallpaper);

        final int columns = Math.max(4, Math.min(6,
            getPreferences(0).getInt("columns", 5)));

        Button layout = new Button(this);
        layout.setText("Layout");
        layout.setTextColor(Color.WHITE);
        layout.setFocusable(true);
        layout.setBackground(roundControl(0xff242424, Color.TRANSPARENT));

        layout.setOnFocusChangeListener((v, focused) ->
            layout.setBackground(roundControl(0xff242424,
                focused ? Color.WHITE : Color.TRANSPARENT)));

        layout.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(this)
                .setTitle("Home screen layout")
                .setItems(new String[]{
                    "Large - 4 apps",
                    "Standard - 5 apps",
                    "Compact - 6 apps",
                    getPreferences(0).getBoolean("shelf", true)
                        ? "Hide Top Shelf"
                        : "Show Top Shelf"
                }, (dialog, which) -> {
                    if (which < 3) {
                        getPreferences(0).edit()
                            .putInt("columns", which + 4)
                            .apply();
                    } else {
                        getPreferences(0).edit()
                            .putBoolean("shelf",
                                !getPreferences(0)
                                .getBoolean("shelf", true))
                            .apply();
                    }
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show();
        });

        header.addView(layout);

Button system = new Button(this);
system.setText("System");
system.setTextColor(Color.WHITE);
system.setAllCaps(false);
system.setFocusable(true);
system.setBackground(roundControl(0xff242424, Color.TRANSPARENT));

system.setOnFocusChangeListener((v, focused) ->
    v.setBackground(bg(0xff242424,
        focused ? Color.WHITE : Color.TRANSPARENT)));

system.setOnClickListener(v -> {
    android.app.ActivityManager am =
        (android.app.ActivityManager)
        getSystemService(ACTIVITY_SERVICE);

    android.app.ActivityManager.MemoryInfo mem =
        new android.app.ActivityManager.MemoryInfo();

    am.getMemoryInfo(mem);

    double total = mem.totalMem / 1073741824.0;
    double free = mem.availMem / 1073741824.0;
    double used = 100.0 *
        (mem.totalMem - mem.availMem) / mem.totalMem;

    android.os.StatFs disk = new android.os.StatFs(
        android.os.Environment.getDataDirectory().getPath());

    String stats = String.format(java.util.Locale.US,
        "Total RAM: %.2f GB\n" +
        "Available RAM: %.2f GB\n" +
        "Used RAM: %.0f%%\n\n" +
        "Total storage: %.2f GB\n" +
        "Free storage: %.2f GB",
        total, free, used,
        disk.getTotalBytes() / 1073741824.0,
        disk.getAvailableBytes() / 1073741824.0);

    new android.app.AlertDialog.Builder(this)
        .setTitle("CON TV System Monitor")
        .setMessage(stats)
        .setPositiveButton("OK", null)
        .show();
});

header.addView(system);


        Button[] controls = {
            settings, manage, wallpaper, layout
        };

        for (Button control : controls) {
            control.setAllCaps(false);
            control.setMinHeight(0);
            control.setMinimumHeight(0);
            control.setMinWidth(0);
            control.setMinimumWidth(0);
            control.setPadding(dp(14), 0, dp(14), 0);
            control.setGravity(Gravity.CENTER);
            control.setTextSize(14);

            LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                    control == settings ? dp(44) : -2,
                    dp(44));

            lp.setMargins(dp(6), 0, 0, 0);
            control.setLayoutParams(lp);
        }

        settings.setPadding(0, 0, 0, 0);
        settings.setTextSize(22);
        
root.addView(header);

        TextView subtitle = new TextView(this);
        subtitle.setText("");
        subtitle.setVisibility(View.GONE);
        subtitle.setTextColor(0xffaab5c8);
        subtitle.setTextSize(13);
        subtitle.setPadding(0, 0, 0, dp(12));
        root.addView(subtitle);

        
        TextView topShelf = new TextView(this);
        topShelf.setTextColor(Color.WHITE);
        topShelf.setTextSize(42);
        topShelf.setGravity(Gravity.CENTER_VERTICAL);
        topShelf.setTypeface(
            android.graphics.Typeface.create(
                "sans-serif-light", 0));
        
        topShelf.setFocusable(false);
        topShelf.setPadding(dp(20), dp(8), dp(20), dp(8));

        topShelf.setVisibility(
            getPreferences(0).getBoolean("shelf", true)
                ? View.VISIBLE : View.GONE);
        root.addView(topShelf,
            new LinearLayout.LayoutParams(-1, dp(135)));

        ScrollView scroll = new ScrollView(this);
scroll.setSmoothScrollingEnabled(true);
scroll.setVerticalScrollBarEnabled(false);
scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(columns);
        grid.setClipChildren(false);
        grid.setClipToPadding(false);
        scroll.addView(grid);
        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);

        List<ResolveInfo> apps =
            pm.queryIntentActivities(query, 0);
        apps = new ArrayList<>(apps);
        Collections.sort(apps, (a, appB) -> {
            boolean fa = getPreferences(0).getBoolean(
                "fav_" + a.activityInfo.packageName, false);
            boolean fb = getPreferences(0).getBoolean(
                "fav_" + appB.activityInfo.packageName, false);
            if (fa != fb)
                return Boolean.compare(fb, fa);

            return Integer.compare(
                getPreferences(0).getInt(
                    "pos_" + a.activityInfo.packageName, 9999),
                getPreferences(0).getInt(
                    "pos_" + appB.activityInfo.packageName, 9999)
            );
        });


        final ArrayList<ResolveInfo> moveApps = new ArrayList<>(apps);
        ArrayList<View> tiles = new ArrayList<>();
        HashSet<String> seen = new HashSet<>();

        int width = (getResources().getDisplayMetrics()
            .widthPixels - dp(72)) / columns - dp(16);

        for (ResolveInfo info : apps) {

            String pkg = info.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            if (!seen.add(pkg)) continue;
            if (getPreferences(0).getBoolean("hidden_" + pkg, false)) continue;


            final Intent launch = new Intent(Intent.ACTION_MAIN);
            launch.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
            launch.setClassName(pkg, info.activityInfo.name);

            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(1);
            tile.setGravity(Gravity.CENTER);
            tile.setFocusable(true);
            tile.setClickable(true);
            tile.setId(View.generateViewId());
            tile.setBackground(bg(0xff242424, Color.TRANSPARENT));

            
            ImageView image = new ImageView(this);
            
String cacheKey = pkg + "/" + info.activityInfo.name;
android.graphics.drawable.Drawable.ConstantState cached =
    bannerCache.get(cacheKey);
android.graphics.drawable.Drawable banner =
    cached != null ? cached.newDrawable(getResources()).mutate() : null;


            try {
                if (banner == null) banner = pm.getActivityBanner(
                    new android.content.ComponentName(
                        pkg, info.activityInfo.name));
                if (banner == null)
                    banner = pm.getApplicationBanner(pkg);
            } catch (Exception ignored) {}

            
if (banner != null && banner.getConstantState() != null) {
    bannerCache.put(cacheKey, banner.getConstantState());
}
if (banner != null) {

                image.setImageDrawable(banner);
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                tile.addView(image,
                    new LinearLayout.LayoutParams(-1, -1));
            } else {
                
String iconKey = "icon:" + cacheKey;
android.graphics.drawable.Drawable.ConstantState iconState =
    bannerCache.get(iconKey);

android.graphics.drawable.Drawable appIcon =
    iconState != null
        ? iconState.newDrawable(getResources()).mutate()
        : info.loadIcon(pm);

if (appIcon != null && appIcon.getConstantState() != null) {
    bannerCache.put(iconKey, appIcon.getConstantState());
}

image.setImageDrawable(appIcon);

                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                tile.addView(image,
                    new LinearLayout.LayoutParams(width * 3 / 5, width * 5 / 16));

                TextView label = new TextView(this);
                label.setText(info.loadLabel(pm));
                label.setTextColor(Color.WHITE);
                label.setTextSize(13);
                label.setGravity(Gravity.CENTER);
                label.setSingleLine(true);
                tile.addView(label,
                    new LinearLayout.LayoutParams(-1, -2));
            }

            tile.setClipToOutline(true);
            tile.setForeground(new android.graphics.drawable.StateListDrawable() {{
                GradientDrawable outline = new GradientDrawable();
                outline.setColor(Color.TRANSPARENT);
                outline.setCornerRadius(dp(12));
                outline.setStroke(dp(3), Color.WHITE);
                addState(new int[]{android.R.attr.state_focused}, outline);
                addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
            }});


            final CharSequence cachedAppLabel = info.loadLabel(pm);

            tile.setOnFocusChangeListener((v, focused) -> {
                if (focused) {
                    topShelf.setText(cachedAppLabel);
                    
                    if (getPreferences(0)
                        .getInt("wallpaper", 5) == 5) {
String appPackage = pkg.toLowerCase();
                    int dynamicColor = 0xff293448;

                    if (appPackage.contains("netflix"))
                        dynamicColor = 0xff650b19;
                    else if (appPackage.contains("youtube"))
                        dynamicColor = 0xff701515;
                    else if (appPackage.contains("amazon"))
                        dynamicColor = 0xff075985;
                    else if (appPackage.contains("stremio"))
                        dynamicColor = 0xff492080;
                    else if (appPackage.contains("twitch"))
                        dynamicColor = 0xff512399;
                    else if (appPackage.contains("spotify"))
                        dynamicColor = 0xff125c36;

                    
                    if (lastDynamicColor != dynamicColor) {
                lastDynamicColor = dynamicColor;

                android.graphics.drawable.Drawable previous =
                        root.getBackground();

                    GradientDrawable next =
                        new GradientDrawable(
                            GradientDrawable.Orientation.TL_BR,
                            new int[]{
                                dynamicColor,
                                0xff080b12,
                                0xff000000
                            });

                    if (previous instanceof
                        android.graphics.drawable.TransitionDrawable) {
                        previous = ((android.graphics.drawable.TransitionDrawable)
                            previous).getDrawable(1);
                    }

                    if (previous != null) {
                        android.graphics.drawable.TransitionDrawable transition =
                            new android.graphics.drawable.TransitionDrawable(
                                new android.graphics.drawable.Drawable[]{
                                    previous, next
                                });
                        root.setBackground(transition);
                        transition.startTransition(180);
                    } else {
                        root.setBackground(next);
                    }
                }
                    }



                    if (topShelf.getVisibility() == View.VISIBLE) {
                topShelf.animate().cancel();
                topShelf.setAlpha(0.6f);
                    topShelf.animate().alpha(1f)
                        .setDuration(120).start();
                }
                }

                v.setBackground(bg(
                    focused ? 0xff454545 : 0xff242424,
                    focused ? Color.WHITE : Color.TRANSPARENT
                ));
                v.animate().cancel();
                v.animate()
                    .scaleX(focused ? 1.08f : 1f)
                    .scaleY(focused ? 1.08f : 1f)
                    .setDuration(120).start();
                v.setTranslationZ(focused ? dp(8) : 0);
            });

            
            tile.setOnLongClickListener(v -> {
                new android.app.AlertDialog.Builder(this)
                    .setTitle(info.loadLabel(pm))
                    
                    .setItems(new String[]{
                        getPreferences(0).getBoolean("fav_" + pkg, false)
                            ? "Remove from favorites"
                            : "Add to favorites",
                        "Move app", "Move to position", "Hide app"
                    }, (dialog, which) -> {
                        if (which == 0) {
                            boolean fav = getPreferences(0)
                                .getBoolean("fav_" + pkg, false);
                            getPreferences(0).edit()
                                .putBoolean("fav_" + pkg, !fav).apply();
                            recreate();
                            return;
                        }

                        
                if (which == 1) {
                    liveMoving = true;
                    tile.requestFocus();
                    tile.setAlpha(0.65f);
                    Toast.makeText(this,
                        "Arrows: Move | OK: Save | BACK: Cancel",
                        Toast.LENGTH_LONG).show();
                    return;
                }

                if (which == 2) {
                    ArrayList<String> packages = new ArrayList<>();
                    ArrayList<String> names = new ArrayList<>();

                    boolean favorite = getPreferences(0)
                        .getBoolean("fav_" + pkg, false);

                    for (ResolveInfo item : moveApps) {
                        String id = item.activityInfo.packageName;
                        if (id.equals(getPackageName())) continue;
                        if (packages.contains(id)) continue;
                        if (getPreferences(0).getBoolean(
                            "hidden_" + id, false)) continue;
                        if (getPreferences(0).getBoolean(
                            "fav_" + id, false) != favorite) continue;

                        packages.add(id);
                        names.add(item.loadLabel(pm).toString());
                    }

                    String[] positions = new String[names.size()];
                    for (int i = 0; i < names.size(); i++)
                        positions[i] = (i + 1) + ". " + names.get(i);

                    new android.app.AlertDialog.Builder(this)
                        .setTitle("Move app to position")
                        .setItems(positions, (d, position) -> {
                            packages.remove(pkg);
                            packages.add(position, pkg);

                            android.content.SharedPreferences.Editor editor =
                                getPreferences(0).edit();

                            for (int i = 0; i < packages.size(); i++)
                                editor.putInt("pos_" + packages.get(i), i);

                            editor.apply();
                            recreate();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
                    return;
                }

                getPreferences(0).edit()
                            .putBoolean("hidden_" + pkg, true).apply();
                        recreate();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
                return true;
            });

tile.setOnClickListener(v -> {
                try {
                    startActivity(launch);
                } catch (Exception e) {
                    Toast.makeText(this,
                        "Cannot open app", Toast.LENGTH_SHORT).show();
                }
            });

            int i = tiles.size();
            GridLayout.LayoutParams p =
                new GridLayout.LayoutParams(
                    GridLayout.spec(i / columns),
                    GridLayout.spec(i % columns));

            p.width = width;
            p.height = width * 9 / 16;
            p.setMargins(dp(8), dp(8), dp(8), dp(8));

            grid.addView(tile, p);
            tiles.add(tile);
            tile.setTag(pkg);

            tile.setOnKeyListener((view, key, event) -> {
                if (!liveMoving) return false;

                if (event.getAction() !=
                    android.view.KeyEvent.ACTION_DOWN)
                    return true;

                int current = tiles.indexOf(tile);
                int target = current;

                switch (key) {
                    case android.view.KeyEvent.KEYCODE_DPAD_LEFT:
                        if (current % columns > 0) target--;
                        break;
                    case android.view.KeyEvent.KEYCODE_DPAD_RIGHT:
                        if (current % columns < columns - 1) target++;
                        break;
                    case android.view.KeyEvent.KEYCODE_DPAD_UP:
                        target -= columns;
                        break;
                    case android.view.KeyEvent.KEYCODE_DPAD_DOWN:
                        target += columns;
                        break;
                    case android.view.KeyEvent.KEYCODE_BACK:
                        liveMoving = false;
                        recreate();
                        return true;
                    case android.view.KeyEvent.KEYCODE_DPAD_CENTER:
                    case android.view.KeyEvent.KEYCODE_ENTER:
                        android.content.SharedPreferences.Editor ed =
                            getPreferences(0).edit();

                        for (int j = 0; j < tiles.size(); j++)
                            ed.putInt("pos_" +
                                tiles.get(j).getTag(), j);

                        ed.apply();
                        liveMoving = false;
                        recreate();
                        return true;
                    default:
                        return true;
                }

                if (target >= 0 && target < tiles.size()
                    && target != current) {

                    View other = tiles.get(target);

                    boolean sameGroup =
                        getPreferences(0).getBoolean(
                            "fav_" + tile.getTag(), false)
                        == getPreferences(0).getBoolean(
                            "fav_" + other.getTag(), false);

                    if (!sameGroup) return true;

                    GridLayout.LayoutParams first =
                        (GridLayout.LayoutParams) tile.getLayoutParams();

                    GridLayout.LayoutParams second =
                        (GridLayout.LayoutParams) other.getLayoutParams();

                    tile.setLayoutParams(second);
                    other.setLayoutParams(first);

                    java.util.Collections.swap(
                        tiles, current, target);

                    grid.requestLayout();
                }

                return true;
            });
        }

        for (int i = 0; i < tiles.size(); i++) {
            View v = tiles.get(i);
            if (i % columns > 0)
                v.setNextFocusLeftId(tiles.get(i-1).getId());
            if (i % columns < columns - 1 && i+1 < tiles.size())
                v.setNextFocusRightId(tiles.get(i+1).getId());
            if (i >= columns)
                v.setNextFocusUpId(tiles.get(i-columns).getId());
            if (i+columns < tiles.size())
                v.setNextFocusDownId(tiles.get(i+columns).getId());
        }

        setContentView(root);

        if (!tiles.isEmpty()) {
            tiles.get(0).post(() -> tiles.get(0).requestFocus());
        }
    }

    private boolean liveMoving = false;

    private int lastDynamicColor = 0;

    private GradientDrawable roundControl(int color, int stroke) {
        GradientDrawable d = bg(color, stroke);
        d.setCornerRadius(dp(100));
        return d;
    }

private static final android.util.LruCache<String,
    android.graphics.drawable.Drawable.ConstantState>
    bannerCache = new android.util.LruCache<>(24);

private void showHiddenApps() {
    java.util.ArrayList<String> names =
        new java.util.ArrayList<>();
    java.util.ArrayList<String> keys =
        new java.util.ArrayList<>();

    for (String key : getPreferences(0).getAll().keySet()) {
        if (!key.startsWith("hidden_")) continue;
        if (!getPreferences(0).getBoolean(key, false)) continue;

        String pkg = key.substring(7);
        String name = pkg;

        try {
            name = getPackageManager().getApplicationLabel(
                getPackageManager().getApplicationInfo(pkg, 0)
            ).toString();
        } catch (Exception ignored) {}

        names.add(name);
        keys.add(key);
    }

    if (names.isEmpty()) {
        new android.app.AlertDialog.Builder(this)
            .setTitle("Hidden apps")
            .setMessage("No hidden apps")
            .setPositiveButton("OK", null)
            .show();
        return;
    }

    new android.app.AlertDialog.Builder(this)
        .setTitle("Select app to restore")
        .setItems(names.toArray(new String[0]), (d, w) -> {
            getPreferences(0).edit()
                .remove(keys.get(w)).apply();
            recreate();
        })
        .setNegativeButton("Cancel", null)
        .show();
}
}
