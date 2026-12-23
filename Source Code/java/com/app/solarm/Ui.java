package com.app.solarm;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

/* loaded from: classes.dex */
class Ui {
    static final int BG = -13684169;
    static final int HEADER = -9605003;
    static final int LINE = -11908534;
    static final int TEXT = -1;

    Ui() {
    }

    static int dp(Context context, int i) {
        return Math.round(i * context.getResources().getDisplayMetrics().density);
    }

    static boolean english(Context context) {
        return context.getSharedPreferences("app", 0).getBoolean("en", !"ru".equals(Locale.getDefault().getLanguage()));
    }

    static LinearLayout screen(Context context) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(BG);
        linearLayout.setFitsSystemWindows(true);
        LinearLayout linearLayout2 = new LinearLayout(context);
        linearLayout2.setGravity(16);
        linearLayout2.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{-8881280, HEADER}));
        ImageView imageView = new ImageView(context);
        imageView.setImageResource(R.drawable.ic_launcher);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(context, 34), dp(context, 34));
        layoutParams.setMargins(dp(context, 8), dp(context, 6), dp(context, 10), dp(context, 6));
        linearLayout2.addView(imageView, layoutParams);
        TextView textView = new TextView(context);
        textView.setText("Solar-Mide");
        textView.setTextColor(-1);
        textView.setTextSize(19.0f);
        linearLayout2.addView(textView);
        linearLayout.addView(linearLayout2);
        linearLayout.addView(line(context));
        return linearLayout;
    }

    static View line(Context context) {
        View view = new View(context);
        view.setBackgroundColor(LINE);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, Math.max(1, dp(context, 1))));
        return view;
    }

    static ImageView icon(Context context, int i, int i2, View.OnClickListener onClickListener) {
        ImageView imageView = new ImageView(context);
        imageView.setImageResource(i);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(dp(context, i2), dp(context, i2)));
        imageView.setPadding(dp(context, 5), dp(context, 5), dp(context, 5), dp(context, 5));
        if (onClickListener != null) {
            StateListDrawable stateListDrawable = new StateListDrawable();
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(1157627903);
            gradientDrawable.setCornerRadius(dp(context, 6));
            stateListDrawable.addState(new int[]{android.R.attr.state_pressed}, gradientDrawable);
            stateListDrawable.addState(new int[0], new ColorDrawable(0));
            imageView.setBackground(stateListDrawable);
            imageView.setOnClickListener(onClickListener);
        }
        return imageView;
    }
}
