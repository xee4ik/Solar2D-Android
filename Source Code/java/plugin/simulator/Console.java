package plugin.simulator;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* loaded from: /home/claude/dex/assets/sim/plugin/simulator/dex/classes.dex */
class Console {
    static final int BLUE = -13388315;
    static final int DIM = -9605003;
    static final int ERROR = -37266;
    static final int HEADER_BG = -9605003;
    static final int LINE = 872415231;
    static final int MAX_ROWS = 400;
    static final int PANEL_BG = -13684169;
    static final int STROKE = -11908534;
    static final int TEXT = -2236963;
    static Activity act = null;
    static View badge = null;
    static Context ctx = null;
    static final List<String[]> entries = new ArrayList();
    static FrameLayout fab = null;
    static float fabX = -1.0f;
    static float fabY = -1.0f;
    static LinearLayout list;
    static boolean open;
    static FrameLayout panel;
    static int rows;
    static boolean ru;
    static ScrollView scroll;

    Console() {
    }

    static String t(String str, String str2) {
        return ru ? str : str2;
    }

    static int dp(float f) {
        return Math.round(TypedValue.applyDimension(1, f, Resources.getSystem().getDisplayMetrics()));
    }

    static GradientDrawable box(int i, int i2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(i);
        gradientDrawable.setStroke(dp(1.0f), i2);
        return gradientDrawable;
    }

    static Bitmap bitmap(String str) {
        try {
            InputStream open2 = act.getAssets().open(str);
            try {
                return BitmapFactory.decodeStream(open2);
            } finally {
                open2.close();
            }
        } catch (Throwable unused) {
            return null;
        }
    }

    static int screenW() {
        FrameLayout frameLayout = fab;
        View view = frameLayout != null ? (View) frameLayout.getParent() : null;
        return (view == null || view.getWidth() <= 0) ? Resources.getSystem().getDisplayMetrics().widthPixels : view.getWidth();
    }

    static int screenH() {
        FrameLayout frameLayout = fab;
        View view = frameLayout != null ? (View) frameLayout.getParent() : null;
        return (view == null || view.getHeight() <= 0) ? Resources.getSystem().getDisplayMetrics().heightPixels : view.getHeight();
    }

    static void init(Activity activity) {
        act = activity;
        ru = "ru".equals(Locale.getDefault().getLanguage());
        ctx = new ContextThemeWrapper(activity, android.R.style.Theme_Holo);
        entries.clear();
        rows = 0;
        open = false;
        buildFab();
        buildPanel();
        panel.setVisibility(8);
        // Полноэкранный слой, который "рисует": иначе окно оставляет прозрачную область
        // под SurfaceView игры и не обновляет её при анимации панели
        FrameLayout host = new FrameLayout(ctx);
        host.setWillNotDraw(false);
        host.addView(fab, new FrameLayout.LayoutParams(dp(48.0f), dp(48.0f), 51));
        host.addView(panel, new FrameLayout.LayoutParams(dp(300.0f), dp(300.0f), 51));
        activity.addContentView(host, new FrameLayout.LayoutParams(-1, -1));
        fab.post(new Runnable() { // from class: plugin.simulator.Console.1
            @Override // java.lang.Runnable
            public void run() {
                if (Console.fabX < 0.0f) {
                    Console.fabX = (Console.screenW() - Console.dp(48.0f)) - Console.dp(8.0f);
                    Console.fabY = Console.dp(48.0f);
                }
                Console.placeFab();
            }
        });
    }

    static void placeFab() {
        fabX = Math.max(0.0f, Math.min(screenW() - dp(48.0f), fabX));
        fabY = Math.max(0.0f, Math.min(screenH() - dp(48.0f), fabY));
        fab.setX(fabX);
        fab.setY(fabY);
    }

    static void buildFab() {
        FrameLayout frameLayout = new FrameLayout(ctx);
        fab = frameLayout;
        frameLayout.setBackground(box(-866822827, DIM));
        Bitmap bitmap = bitmap("rocket.png");
        if (bitmap != null) {
            ImageView imageView = new ImageView(ctx);
            imageView.setImageBitmap(bitmap);
            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            fab.addView(imageView, new FrameLayout.LayoutParams(dp(32.0f), dp(32.0f), 17));
        } else {
            TextView textView = new TextView(ctx);
            textView.setText("S");
            textView.setTextColor(-1);
            textView.setTypeface(Typeface.DEFAULT_BOLD);
            textView.setGravity(17);
            fab.addView(textView, new FrameLayout.LayoutParams(-1, -1));
        }
        View view = new View(ctx);
        badge = view;
        view.setBackgroundColor(-50384);
        badge.setVisibility(8);
        fab.addView(badge, new FrameLayout.LayoutParams(dp(10.0f), dp(10.0f), 53));
        fab.setOnTouchListener(new View.OnTouchListener() { // from class: plugin.simulator.Console.2
            float dx;
            float dy;
            boolean moved;
            float sx;
            float sy;

            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view2, MotionEvent motionEvent) {
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 0) {
                    this.sx = motionEvent.getRawX();
                    this.sy = motionEvent.getRawY();
                    this.dx = Console.fabX - this.sx;
                    this.dy = Console.fabY - this.sy;
                    this.moved = false;
                    return true;
                }
                if (actionMasked == 1) {
                    if (!this.moved) {
                        Console.expand();
                    }
                    return true;
                }
                if (actionMasked != 2) {
                    return true;
                }
                if (!this.moved && Math.abs(motionEvent.getRawX() - this.sx) + Math.abs(motionEvent.getRawY() - this.sy) > Console.dp(8.0f)) {
                    this.moved = true;
                }
                if (this.moved) {
                    Console.fabX = motionEvent.getRawX() + this.dx;
                    Console.fabY = motionEvent.getRawY() + this.dy;
                    Console.placeFab();
                }
                return true;
            }
        });
    }

    static TextView label(String str, float f, int i, boolean z) {
        TextView textView = new TextView(ctx);
        textView.setText(str);
        textView.setTextSize(f);
        textView.setTextColor(i);
        if (z) {
            textView.setTypeface(Typeface.MONOSPACE);
        }
        return textView;
    }

    static Button button(String str, View.OnClickListener onClickListener) {
        Button button = new Button(ctx);
        button.setText(str);
        button.setTextSize(13.0f);
        button.setAllCaps(false);
        button.setTextColor(TEXT);
        button.setBackgroundResource(selectable());
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(8.0f), 0, dp(8.0f), 0);
        button.setOnClickListener(onClickListener);
        return button;
    }

    static void buildPanel() {
        FrameLayout frameLayout = new FrameLayout(ctx);
        panel = frameLayout;
        frameLayout.setBackground(box(PANEL_BG, STROKE));
        panel.setClickable(true);
        LinearLayout linearLayout = new LinearLayout(ctx);
        linearLayout.setOrientation(1);
        panel.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout linearLayout2 = new LinearLayout(ctx);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setBackgroundColor(HEADER_BG);
        linearLayout2.setPadding(dp(10.0f), 0, dp(10.0f), 0);
        Bitmap bitmap = bitmap("rocket.png");
        if (bitmap != null) {
            ImageView imageView = new ImageView(ctx);
            imageView.setImageBitmap(bitmap);
            linearLayout2.addView(imageView, new LinearLayout.LayoutParams(dp(32.0f), dp(32.0f)));
        }
        TextView label = label(t("консоль", "console"), 18.0f, -1, false);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setPadding(dp(8.0f), 0, 0, 0);
        linearLayout2.addView(label);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, dp(48.0f)));
        scroll = new ScrollView(ctx);
        LinearLayout linearLayout3 = new LinearLayout(ctx);
        list = linearLayout3;
        linearLayout3.setOrientation(1);
        scroll.addView(list, new ViewGroup.LayoutParams(-1, -2));
        linearLayout.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout4 = new LinearLayout(ctx);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(16);
        linearLayout4.setBackgroundColor(PANEL_BG);
        linearLayout4.setPadding(dp(4.0f), dp(2.0f), dp(4.0f), dp(2.0f));
        linearLayout4.addView(button(t("Очистить", "Clear"), new View.OnClickListener() { // from class: plugin.simulator.Console.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Console.clear();
            }
        }), new LinearLayout.LayoutParams(0, dp(44.0f), 1.0f));
        linearLayout4.addView(button(t("Копировать", "Copy"), new View.OnClickListener() { // from class: plugin.simulator.Console.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Console.copyAll();
            }
        }), new LinearLayout.LayoutParams(0, dp(44.0f), 1.0f));
        linearLayout4.addView(button(t("Перезапуск", "Restart"), new View.OnClickListener() { // from class: plugin.simulator.Console.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                LuaLoader.recreate();
            }
        }), new LinearLayout.LayoutParams(0, dp(44.0f), 1.2f));
        ImageButton imageButton = new ImageButton(ctx);
        Bitmap bitmap2 = bitmap("back.png");
        if (bitmap2 != null) {
            imageButton.setImageBitmap(bitmap2);
        }
        imageButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageButton.setPadding(dp(8.0f), dp(8.0f), dp(8.0f), dp(8.0f));
        imageButton.setBackgroundResource(selectable());
        imageButton.setOnClickListener(new View.OnClickListener() { // from class: plugin.simulator.Console.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Console.collapse();
            }
        });
        linearLayout4.addView(imageButton, new LinearLayout.LayoutParams(dp(48.0f), dp(48.0f)));
        linearLayout.addView(linearLayout4, new LinearLayout.LayoutParams(-1, -2));
    }

    static int selectable() {
        TypedValue typedValue = new TypedValue();
        ctx.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, typedValue, true);
        return typedValue.resourceId;
    }

    static void expand() {
        if (open || panel == null) {
            return;
        }
        open = true;
        badge.setVisibility(8);
        int screenW = screenW();
        int screenH = screenH();
        int dp = dp(8.0f);
        int i = dp * 2;
        int min = Math.min(screenW - i, dp(520.0f));
        int min2 = Math.min(screenH - i, Math.max(dp(240.0f), Math.round(screenH * 0.6f)));
        ViewGroup.LayoutParams layoutParams = panel.getLayoutParams();
        layoutParams.width = min;
        layoutParams.height = min2;
        panel.setLayoutParams(layoutParams);
        float f = dp;
        float f2 = (screenW - min) - dp;
        float f3 = min;
        float max = Math.max(f, Math.min(f2, (fabX + dp(48.0f)) - f3));
        float max2 = Math.max(f, Math.min((screenH - min2) - dp, fabY));
        panel.setX(max);
        panel.setY(max2);
        panel.setPivotX(Math.max(0.0f, Math.min(f3, (fabX + dp(24.0f)) - max)));
        panel.setPivotY(Math.max(0.0f, Math.min(min2, (fabY + dp(24.0f)) - max2)));
        panel.setScaleX(0.1f);
        panel.setScaleY(0.1f);
        panel.setAlpha(0.0f);
        panel.setVisibility(0);
        fab.setVisibility(4);
        panel.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(160L).setInterpolator(new DecelerateInterpolator()).setListener(null);
        scroll.post(new Runnable() { // from class: plugin.simulator.Console.7
            @Override // java.lang.Runnable
            public void run() {
                Console.scroll.fullScroll(130);
            }
        });
    }

    static void collapse() {
        if (!open || panel == null) {
            return;
        }
        open = false;
        fab.setVisibility(0);
        panel.animate().scaleX(0.1f).scaleY(0.1f).alpha(0.0f).setDuration(130L).withEndAction(new Runnable() { // from class: plugin.simulator.Console.8
            @Override // java.lang.Runnable
            public void run() {
                if (Console.open) {
                    return;
                }
                Console.panel.setVisibility(8);
            }
        });
    }

    static void add(String str, String str2) {
        int i;
        if (list == null) {
            return;
        }
        String format = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String format2 = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        List<String[]> list2 = entries;
        list2.add(new String[]{format, format2, str, str2});
        if (list2.size() > MAX_ROWS) {
            list2.remove(0);
        }
        boolean z = !open || atBottom();
        LinearLayout linearLayout = new LinearLayout(ctx);
        linearLayout.setOrientation(1);
        LinearLayout linearLayout2 = new LinearLayout(ctx);
        linearLayout2.setOrientation(0);
        linearLayout2.setPadding(dp(8.0f), dp(6.0f), dp(8.0f), dp(6.0f));
        LinearLayout linearLayout3 = new LinearLayout(ctx);
        linearLayout3.setOrientation(1);
        linearLayout3.addView(label(format, 10.0f, DIM, true));
        linearLayout3.addView(label(format2, 10.0f, DIM, true));
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(dp(76.0f), -2));
        boolean equals = "error".equals(str2);
        if (equals) {
            i = ERROR;
        } else {
            i = TEXT;
        }
        TextView label = label(str, 12.0f, i, true);
        label.setTextIsSelectable(true);
        linearLayout2.addView(label, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(linearLayout2);
        View view = new View(ctx);
        view.setBackgroundColor(LINE);
        linearLayout.addView(view, new LinearLayout.LayoutParams(-1, 1));
        list.addView(linearLayout);
        if (list.getChildCount() > MAX_ROWS) {
            list.removeViewAt(0);
        }
        if (equals && !open) {
            badge.setVisibility(0);
        }
        if (z) {
            scroll.post(new Runnable() { // from class: plugin.simulator.Console.9
                @Override // java.lang.Runnable
                public void run() {
                    Console.scroll.fullScroll(130);
                }
            });
        }
    }

    static boolean atBottom() {
        View childAt = scroll.getChildAt(0);
        return childAt == null || childAt.getBottom() - (scroll.getHeight() + scroll.getScrollY()) < dp(40.0f);
    }

    static void clear() {
        entries.clear();
        list.removeAllViews();
        badge.setVisibility(8);
    }

    static void copyAll() {
        StringBuilder sb = new StringBuilder();
        for (String[] strArr : entries) {
            sb.append(strArr[0]);
            sb.append(' ');
            sb.append(strArr[1]);
            sb.append('\t');
            sb.append(strArr[2]);
            sb.append('\n');
        }
        ClipboardManager clipboardManager = (ClipboardManager) act.getSystemService("clipboard");
        if (clipboardManager != null) {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("console", sb.toString()));
        }
        Toast.makeText(act, t("Скопировано", "Copied"), 0).show();
    }
}
