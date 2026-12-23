package com.app.solarm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Layout;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.OverScroller;
import android.widget.TextView;
import android.widget.Toast;
import com.app.solarm.Code;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.eclipse.jdt.internal.compiler.util.SuffixConstants;
import org.eclipse.jdt.internal.core.ClasspathEntry;

/* loaded from: classes.dex */
public class EditorActivity extends Activity {
    private boolean changed;
    private HorizontalScrollView chipScroll;
    private LinearLayout chips;
    private boolean code;
    private TextView counter;
    private File file;
    private boolean isJava;
    private int matchLength;
    private int paintedFrom;
    private EditText query;
    private boolean repaintPending;
    private LinearLayout searchBar;
    private CodeView text;
    private int version;
    private List<Code.Token> tokens = new ArrayList();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private int tokensVersion = -1;
    private int paintedTo = -1;
    private int[] lineStarts = new int[1];
    private final Runnable refresh = new Runnable() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda1
        @Override // java.lang.Runnable
        public final void run() {
            EditorActivity.this.analyze();
        }
    };
    private final Runnable repaint = new Runnable() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda2
        @Override // java.lang.Runnable
        public final void run() {
            EditorActivity.this.m1974lambda$0$comappsolarmEditorActivity();
        }
    };
    private List<Integer> matches = new ArrayList();
    private int match = -1;
    private final Runnable research = new Runnable() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda3
        @Override // java.lang.Runnable
        public final void run() {
            EditorActivity.this.m1983lambda$2$comappsolarmEditorActivity();
        }
    };

    private static int color(int i) {
        if (i == 1) {
            return -18432;
        }
        if (i == 2) {
            return -9633933;
        }
        if (i == 3) {
            return -7695975;
        }
        return i == 4 ? -6503169 : 0;
    }

    static /* synthetic */ void lambda$6() {
    }

    /* renamed from: lambda$0$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1974lambda$0$comappsolarmEditorActivity() {
        this.repaintPending = false;
        paint();
    }

    private static class Found extends BackgroundColorSpan {
        Found(int i) {
            super(i);
        }
    }

    private static class Mark extends ForegroundColorSpan {
        Mark(int i) {
            super(i);
        }
    }

    private class CodeView extends EditText {
        private boolean caught;
        private float downX;
        private float downY;
        private boolean dragging;
        private final OverScroller fling;
        private float grab;
        private float lastY;
        private final Paint numbers;
        private boolean onThumb;
        private VelocityTracker speed;
        private final Paint thumb;

        CodeView(Context context) {
            super(context);
            Paint paint = new Paint(1);
            this.numbers = paint;
            this.fling = new OverScroller(EditorActivity.this);
            this.thumb = new Paint(1);
            paint.setColor(Color.LTGRAY);
            paint.setTextAlign(Paint.Align.RIGHT);
        }

        private int maxScroll() {
            Layout layout = getLayout();
            if (layout == null) {
                return 0;
            }
            return Math.max(0, ((layout.getHeight() + getTotalPaddingTop()) + getTotalPaddingBottom()) - getHeight());
        }

        private float thumbLength() {
            return Ui.dp(getContext(), 48);
        }

        private float thumbTop() {
            int maxScroll = maxScroll();
            if (maxScroll == 0) {
                return 0.0f;
            }
            return Math.min(1.0f, getScrollY() / maxScroll) * (getHeight() - thumbLength());
        }

        private boolean longText() {
            return maxScroll() > getHeight() * 2;
        }

        private void jump(float f) {
            float height = getHeight() - thumbLength();
            scrollTo(getScrollX(), Math.round((height > 0.0f ? Math.max(0.0f, Math.min(1.0f, (f - this.grab) / height)) : 0.0f) * maxScroll()));
        }

        @Override // android.widget.TextView, android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            if (this.speed == null) {
                this.speed = VelocityTracker.obtain();
            }
            float x = motionEvent.getX();
            float y = motionEvent.getY();
            int scaledTouchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
            int actionMasked = motionEvent.getActionMasked();
            boolean z = false;
            if (actionMasked == 0) {
                this.speed.clear();
                this.speed.addMovement(motionEvent);
                this.downX = x;
                this.lastY = y;
                this.downY = y;
                this.dragging = false;
                this.caught = !this.fling.isFinished();
                this.fling.forceFinished(true);
                if (longText() && x > getWidth() - Ui.dp(getContext(), 30) && y >= thumbTop() - Ui.dp(getContext(), 12) && y <= thumbTop() + thumbLength() + Ui.dp(getContext(), 12)) {
                    z = true;
                }
                this.onThumb = z;
                if (z) {
                    this.grab = y - thumbTop();
                }
                if (this.onThumb || this.caught) {
                    return true;
                }
                return super.onTouchEvent(motionEvent);
            }
            if (actionMasked == 1) {
                this.speed.addMovement(motionEvent);
                if (this.onThumb) {
                    return true;
                }
                if (!this.dragging) {
                    return this.caught || super.onTouchEvent(motionEvent);
                }
                ViewConfiguration viewConfiguration = ViewConfiguration.get(getContext());
                this.speed.computeCurrentVelocity(1000, viewConfiguration.getScaledMaximumFlingVelocity());
                float yVelocity = this.speed.getYVelocity();
                if (Math.abs(yVelocity) > viewConfiguration.getScaledMinimumFlingVelocity()) {
                    this.fling.fling(0, getScrollY(), 0, Math.round(-yVelocity), 0, 0, 0, maxScroll());
                    postInvalidateOnAnimation();
                }
                return true;
            }
            if (actionMasked == 2) {
                this.speed.addMovement(motionEvent);
                if (this.onThumb) {
                    jump(y);
                    return true;
                }
                boolean z2 = motionEvent.getEventTime() - motionEvent.getDownTime() < ((long) ViewConfiguration.getLongPressTimeout());
                if (!this.dragging && Math.abs(y - this.downY) > scaledTouchSlop && Math.abs(y - this.downY) > Math.abs(x - this.downX) && (z2 || this.caught)) {
                    this.dragging = true;
                    if (!this.caught) {
                        MotionEvent obtain = MotionEvent.obtain(motionEvent);
                        obtain.setAction(3);
                        super.onTouchEvent(obtain);
                        obtain.recycle();
                    }
                    this.lastY = y;
                }
                if (!this.dragging) {
                    return this.caught || super.onTouchEvent(motionEvent);
                }
                int max = Math.max(0, Math.min(maxScroll(), getScrollY() + Math.round(this.lastY - y)));
                this.lastY = y;
                scrollTo(getScrollX(), max);
                return true;
            }
            if (this.onThumb || this.caught || this.dragging) {
                return true;
            }
            return super.onTouchEvent(motionEvent);
        }

        @Override // android.widget.TextView, android.view.View
        public void computeScroll() {
            OverScroller overScroller = this.fling;
            if (overScroller == null || overScroller.isFinished()) {
                super.computeScroll();
            } else if (this.fling.computeScrollOffset()) {
                scrollTo(getScrollX(), this.fling.getCurrY());
                postInvalidateOnAnimation();
            }
        }

        void stopScroll() {
            this.fling.forceFinished(true);
        }

        @Override // android.widget.TextView, android.view.View
        protected void onDraw(Canvas canvas) {
            Layout layout = getLayout();
            if (layout != null) {
                this.numbers.setTextSize(getTextSize() * 0.9f);
                Editable text = getText();
                int lineForVertical = layout.getLineForVertical(getScrollY());
                int lineForVertical2 = layout.getLineForVertical(getScrollY() + getHeight());
                int binarySearch = Arrays.binarySearch(EditorActivity.this.lineStarts, layout.getLineStart(lineForVertical));
                int i = binarySearch >= 0 ? binarySearch + 1 : (-binarySearch) - 1;
                float paddingLeft = getPaddingLeft() - Ui.dp(getContext(), 8);
                for (int i2 = lineForVertical; i2 <= lineForVertical2; i2++) {
                    int lineStart = layout.getLineStart(i2);
                    boolean z = lineStart == 0 || text.charAt(lineStart + (-1)) == '\n';
                    if (i2 > lineForVertical && z) {
                        i++;
                    }
                    if (z) {
                        canvas.drawText(String.valueOf(i), paddingLeft, layout.getLineBaseline(i2) + getTotalPaddingTop(), this.numbers);
                    }
                }
            }
            super.onDraw(canvas);
            if (longText()) {
                this.thumb.setColor(this.onThumb ? -3091238 : -1717195852);
                float scrollX = (getScrollX() + getWidth()) - Ui.dp(getContext(), 2);
                float scrollY = getScrollY() + thumbTop();
                canvas.drawRoundRect(scrollX - Ui.dp(getContext(), 7), scrollY, scrollX, scrollY + thumbLength(), Ui.dp(getContext(), 4), Ui.dp(getContext(), 4), this.thumb);
            }
        }

        @Override // android.widget.TextView, android.view.View
        protected void onScrollChanged(int i, int i2, int i3, int i4) {
            super.onScrollChanged(i, i2, i3, i4);
            Layout layout = getLayout();
            if ((EditorActivity.this.code || !EditorActivity.this.matches.isEmpty()) && layout != null) {
                int lineStart = layout.getLineStart(layout.getLineForVertical(getScrollY()));
                int lineEnd = layout.getLineEnd(layout.getLineForVertical(getScrollY() + getHeight()));
                if ((lineStart < EditorActivity.this.paintedFrom || lineEnd > EditorActivity.this.paintedTo) && !EditorActivity.this.repaintPending) {
                    EditorActivity.this.repaintPending = true;
                    EditorActivity.this.handler.postDelayed(EditorActivity.this.repaint, 80L);
                }
            }
        }

        @Override // android.widget.TextView
        protected void onSelectionChanged(int i, int i2) {
            super.onSelectionChanged(i, i2);
            if (EditorActivity.this.chips != null) {
                EditorActivity.this.handler.removeCallbacks(EditorActivity.this.refresh);
                EditorActivity.this.handler.postDelayed(EditorActivity.this.refresh, 80L);
            }
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        L.en = Ui.english(this);
        File file = new File(getIntent().getStringExtra(ClasspathEntry.TAG_PATH));
        this.file = file;
        String lowerCase = file.getName().toLowerCase(Locale.ROOT);
        boolean endsWith = lowerCase.endsWith(SuffixConstants.SUFFIX_STRING_java);
        this.isJava = endsWith;
        this.code = endsWith || lowerCase.endsWith(".lua") || lowerCase.equals("build.settings");
        try {
            String charBuffer = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(Builder.readAll(new FileInputStream(this.file)))).toString();
            if (charBuffer.indexOf(0) >= 0) {
                throw new CharacterCodingException();
            }
            LinearLayout screen = Ui.screen(this);
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setGravity(16);
            linearLayout.addView(Ui.icon(this, R.drawable.ic_arrow, 40, new View.OnClickListener() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda9
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    EditorActivity.this.m1984lambda$3$comappsolarmEditorActivity(view);
                }
            }));
            linearLayout.addView(Ui.icon(this, R.drawable.ic_save, 40, new View.OnClickListener() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda10
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    EditorActivity.this.m1985lambda$4$comappsolarmEditorActivity(view);
                }
            }));
            TextView textView = new TextView(this);
            textView.setText(this.file.getName());
            textView.setTextColor(Color.LTGRAY);
            textView.setTextSize(14.0f);
            textView.setSingleLine(true);
            textView.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            textView.setPadding(Ui.dp(this, 12), 0, 0, 0);
            linearLayout.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
            String stringExtra = getIntent().getStringExtra("project");
            if (stringExtra != null) {
                final File file2 = new File(stringExtra);
                linearLayout.addView(Ui.icon(this, R.drawable.ic_rocket, 40, new View.OnClickListener() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda11
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        EditorActivity.this.m1986lambda$5$comappsolarmEditorActivity(file2, view);
                    }
                }));
            }
            linearLayout.addView(Ui.icon(this, R.drawable.ic_search, 40, new View.OnClickListener() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda12
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    EditorActivity.this.m1987lambda$7$comappsolarmEditorActivity(view);
                }
            }));
            screen.addView(linearLayout);
            screen.addView(searchPanel());
            CodeView codeView = new CodeView(this);
            this.text = codeView;
            codeView.setBackgroundColor(-13684169);
            this.text.setTextColor(-1);
            this.text.setTextSize(14.0f);
            this.text.setTypeface(Typeface.MONOSPACE);
            this.text.setGravity(8388659);
            this.text.setInputType(655361);
            this.text.setImeOptions(268435456);
            this.text.setHorizontallyScrolling(false);
            this.text.setImportantForAutofill(2);
            this.text.setSaveEnabled(false);
            this.text.setHyphenationFrequency(0);
            this.text.setBreakStrategy(0);
            this.text.setText(charBuffer);
            indexLines(this.text.getText());
            this.text.setPadding(((int) (this.text.getPaint().measureText("0") * String.valueOf(charBuffer.split("\n", -1).length + 100).length())) + Ui.dp(this, 16), Ui.dp(this, 4), Ui.dp(this, 12), Ui.dp(this, 4));
            screen.addView(this.text, new LinearLayout.LayoutParams(-1, 0, 1.0f));
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setGravity(16);
            linearLayout2.setMinimumHeight(Ui.dp(this, 58));
            linearLayout2.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{-11052449, -13684169}));
            linearLayout2.addView(Ui.icon(this, R.drawable.ic_light_bulb, 48, null));
            this.chipScroll = new HorizontalScrollView(this);
            LinearLayout linearLayout3 = new LinearLayout(this);
            this.chips = linearLayout3;
            linearLayout3.setGravity(16);
            this.chipScroll.addView(this.chips);
            linearLayout2.addView(this.chipScroll, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (this.code) {
                screen.addView(linearLayout2);
            }
            setContentView(screen);
            this.text.addTextChangedListener(new TextWatcher() { // from class: com.app.solarm.EditorActivity.1
                private int newline = -1;

                @Override // android.text.TextWatcher
                public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                }

                @Override // android.text.TextWatcher
                public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                    EditorActivity.this.changed = true;
                    EditorActivity.this.version++;
                    EditorActivity.this.indexLines(charSequence);
                    if (i3 != 1 || i2 != 0 || charSequence.charAt(i) != '\n') {
                        i = -1;
                    }
                    this.newline = i;
                    EditorActivity.this.handler.removeCallbacks(EditorActivity.this.refresh);
                    EditorActivity.this.handler.postDelayed(EditorActivity.this.refresh, 80L);
                    if (EditorActivity.this.searchBar.getVisibility() == 0) {
                        EditorActivity.this.handler.removeCallbacks(EditorActivity.this.research);
                        EditorActivity.this.handler.postDelayed(EditorActivity.this.research, 300L);
                    }
                }

                @Override // android.text.TextWatcher
                public void afterTextChanged(Editable editable) {
                    int i = this.newline;
                    if (i < 0) {
                        return;
                    }
                    this.newline = -1;
                    int i2 = i;
                    while (i2 > 0 && editable.charAt(i2 - 1) != '\n') {
                        i2--;
                    }
                    int i3 = i2;
                    while (i3 < i && (editable.charAt(i3) == ' ' || editable.charAt(i3) == '\t')) {
                        i3++;
                    }
                    if (i3 > i2) {
                        editable.insert(i + 1, editable.subSequence(i2, i3).toString());
                    }
                }
            });
            this.handler.postDelayed(this.refresh, 250L);
        } catch (CharacterCodingException unused) {
            fail(L.t("Это не текстовый файл в UTF-8", "This is not a UTF-8 text file"));
        } catch (IOException e) {
            fail(String.valueOf(L.t("Не удалось открыть: ", "Could not open: ")) + e.getMessage());
        }
    }

    /* renamed from: lambda$3$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1984lambda$3$comappsolarmEditorActivity(View view) {
        onBackPressed();
    }

    /* renamed from: lambda$4$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1985lambda$4$comappsolarmEditorActivity(View view) {
        save();
    }

    /* renamed from: lambda$5$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1986lambda$5$comappsolarmEditorActivity(File file, View view) {
        if (!this.changed || save()) {
            new BuildUi(this, new Runnable() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    EditorActivity.lambda$6();
                }
            }).askSimulator(file);
        }
    }

    /* renamed from: lambda$7$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1987lambda$7$comappsolarmEditorActivity(View view) {
        openSearch();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void indexLines(CharSequence charSequence) {
        String charSequence2 = charSequence.toString();
        int i = 1;
        int i2 = 1;
        for (int indexOf = charSequence2.indexOf(10); indexOf >= 0; indexOf = charSequence2.indexOf(10, indexOf + 1)) {
            i2++;
        }
        int[] iArr = new int[i2];
        int indexOf2 = charSequence2.indexOf(10);
        while (indexOf2 >= 0) {
            int i3 = indexOf2 + 1;
            iArr[i] = i3;
            indexOf2 = charSequence2.indexOf(10, i3);
            i++;
        }
        this.lineStarts = iArr;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void analyze() {
        if (!this.code || this.chips == null || this.worker.isShutdown()) {
            return;
        }
        final int i = this.version;
        final int selectionStart = this.text.getSelectionStart() == this.text.getSelectionEnd() ? this.text.getSelectionStart() : -1;
        final String obj = this.text.getText().toString();
        final boolean z = this.tokensVersion == i;
        final List<Code.Token> list = this.tokens;
        this.worker.execute(new Runnable() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                EditorActivity.this.m1988lambda$8$comappsolarmEditorActivity(z, list, obj, selectionStart, i);
            }
        });
    }

    /* renamed from: lambda$8$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1988lambda$8$comappsolarmEditorActivity(final boolean z, List list, String str, final int i, final int i2) {
        List suggest;
        if (!z) {
            list = Code.tokens(str, this.isJava);
        }
        final List list2 = list;
        if (i < 0) {
            suggest = new ArrayList();
        } else {
            suggest = Code.suggest(str, i, this.isJava, list2);
        }
        final List list3 = suggest;
        this.handler.post(new Runnable() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                EditorActivity.this.m1989lambda$9$comappsolarmEditorActivity(i2, list2, z, i, list3);
            }
        });
    }

    /* renamed from: lambda$9$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1989lambda$9$comappsolarmEditorActivity(int i, List list, boolean z, int i2, List list2) {
        if (i != this.version) {
            return;
        }
        this.tokens = list;
        if (!z) {
            this.tokensVersion = i;
            paint();
        }
        if (i2 == this.text.getSelectionStart()) {
            show(list2);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void paint() {
        Layout layout = this.text.getLayout();
        if (layout == null) {
            return;
        }
        Editable text = this.text.getText();
        int height = this.text.getHeight();
        int lineStart = layout.getLineStart(layout.getLineForVertical(Math.max(0, this.text.getScrollY() - (height / 2))));
        int lineEnd = layout.getLineEnd(layout.getLineForVertical(this.text.getScrollY() + ((height * 3) / 2)));
        this.paintedFrom = lineStart;
        this.paintedTo = lineEnd;
        paintMatches(text, lineStart, lineEnd);
        if (this.code && this.tokensVersion == this.version) {
            HashMap hashMap = new HashMap();
            for (int firstToken = firstToken(lineStart); firstToken < this.tokens.size() && this.tokens.get(firstToken).start < lineEnd; firstToken++) {
                Code.Token token = this.tokens.get(firstToken);
                if (color(token.type) != 0) {
                    hashMap.a(Long.valueOf((token.start << 32) | token.end), token);
                }
            }
            for (Mark mark : (Mark[]) text.getSpans(0, text.length(), Mark.class)) {
                long spanStart = (text.getSpanStart(mark) << 32) | text.getSpanEnd(mark);
                Code.Token token2 = (Code.Token) hashMap.get(Long.valueOf(spanStart));
                if (token2 == null || color(token2.type) != mark.getForegroundColor()) {
                    text.removeSpan(mark);
                } else {
                    hashMap.remove(Long.valueOf(spanStart));
                }
            }
            for (Code.Token token3 : hashMap.values()) {
                text.setSpan(new Mark(color(token3.type)), token3.start, token3.end, 33);
            }
        }
    }

    private int firstToken(int i) {
        int size = this.tokens.size();
        int i2 = 0;
        while (i2 < size) {
            int i3 = (i2 + size) / 2;
            if (this.tokens.get(i3).end <= i) {
                i2 = i3 + 1;
            } else {
                size = i3;
            }
        }
        return i2;
    }

    private void show(List<Code.Suggestion> list) {
        this.chips.removeAllViews();
        this.chipScroll.scrollTo(0, 0);
        for (final Code.Suggestion suggestion : list) {
            TextView textView = new TextView(this);
            textView.setText(suggestion.text);
            textView.setTextColor(-1);
            textView.setTextSize(18.0f);
            textView.setTypeface(Typeface.MONOSPACE);
            textView.setGravity(17);
            textView.setMinWidth(Ui.dp(this, 64));
            textView.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), 0);
            StateListDrawable stateListDrawable = new StateListDrawable();
            stateListDrawable.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(1431152383));
            stateListDrawable.addState(new int[0], new ColorDrawable(0));
            textView.setBackground(stateListDrawable);
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda4
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    EditorActivity.this.m1975lambda$10$comappsolarmEditorActivity(suggestion, view);
                }
            });
            this.chips.addView(textView, new LinearLayout.LayoutParams(-2, Ui.dp(this, 50)));
            View view = new View(this);
            view.setBackgroundColor(-9605003);
            this.chips.addView(view, new LinearLayout.LayoutParams(Math.max(1, Ui.dp(this, 1)), Ui.dp(this, 30)));
        }
    }

    /* renamed from: lambda$10$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1975lambda$10$comappsolarmEditorActivity(Code.Suggestion suggestion, View view) {
        int selectionStart = this.text.getSelectionStart();
        if (suggestion.from > selectionStart || selectionStart > this.text.length()) {
            return;
        }
        this.text.getText().replace(suggestion.from, selectionStart, suggestion.text);
    }

    /* renamed from: lambda$2$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1983lambda$2$comappsolarmEditorActivity() {
        search(false);
    }

    private View searchPanel() {
        LinearLayout linearLayout = new LinearLayout(this);
        this.searchBar = linearLayout;
        linearLayout.setGravity(16);
        this.searchBar.setPadding(Ui.dp(this, 8), 0, Ui.dp(this, 4), 0);
        this.searchBar.setBackgroundColor(-12302258);
        EditText editText = new EditText(this);
        this.query = editText;
        editText.setHint(L.t("Найти в файле", "Find in file"));
        this.query.setSingleLine(true);
        this.query.setTextSize(15.0f);
        this.query.setTextColor(-1);
        this.query.setInputType(524289);
        this.query.setImeOptions(268435459);
        this.query.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda13
            @Override // android.widget.TextView.OnEditorActionListener
            public final boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                return EditorActivity.this.m1976lambda$11$comappsolarmEditorActivity(textView, i, keyEvent);
            }
        });
        this.query.addTextChangedListener(new TextWatcher() { // from class: com.app.solarm.EditorActivity.2
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                EditorActivity.this.search(true);
            }
        });
        this.searchBar.addView(this.query, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView = new TextView(this);
        this.counter = textView;
        textView.setTextColor(Color.LTGRAY);
        this.counter.setPadding(Ui.dp(this, 6), 0, Ui.dp(this, 6), 0);
        this.searchBar.addView(this.counter);
        this.searchBar.addView(button("▲", new View.OnClickListener() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda14
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                EditorActivity.this.m1977lambda$12$comappsolarmEditorActivity(view);
            }
        }));
        this.searchBar.addView(button("▼", new View.OnClickListener() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda15
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                EditorActivity.this.m1978lambda$13$comappsolarmEditorActivity(view);
            }
        }));
        this.searchBar.addView(button("✕", new View.OnClickListener() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda16
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                EditorActivity.this.m1979lambda$14$comappsolarmEditorActivity(view);
            }
        }));
        this.searchBar.setVisibility(8);
        return this.searchBar;
    }

    /* renamed from: lambda$11$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ boolean m1976lambda$11$comappsolarmEditorActivity(TextView textView, int i, KeyEvent keyEvent) {
        if (keyEvent == null || keyEvent.getAction() == 0) {
            step(1);
        }
        return true;
    }

    /* renamed from: lambda$12$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1977lambda$12$comappsolarmEditorActivity(View view) {
        step(-1);
    }

    /* renamed from: lambda$13$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1978lambda$13$comappsolarmEditorActivity(View view) {
        step(1);
    }

    /* renamed from: lambda$14$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1979lambda$14$comappsolarmEditorActivity(View view) {
        closeSearch();
    }

    private TextView button(String str, View.OnClickListener onClickListener) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextColor(-1);
        textView.setTextSize(18.0f);
        textView.setGravity(17);
        textView.setOnClickListener(onClickListener);
        textView.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 44)));
        return textView;
    }

    private void openSearch() {
        this.searchBar.setVisibility(0);
        this.query.requestFocus();
        this.query.selectAll();
        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(this.query, 0);
        search(true);
    }

    private void closeSearch() {
        this.searchBar.setVisibility(8);
        this.handler.removeCallbacks(this.research);
        this.matches = new ArrayList();
        this.match = -1;
        paint();
        this.text.requestFocus();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void search(boolean z) {
        if (this.searchBar.getVisibility() != 0) {
            return;
        }
        String obj = this.query.getText().toString();
        this.matchLength = obj.length();
        this.matches = Code.find(this.text.getText().toString(), obj);
        int i = 0;
        int max = Math.max(0, this.text.getSelectionStart());
        this.match = this.matches.isEmpty() ? -1 : 0;
        while (true) {
            if (i >= this.matches.size()) {
                break;
            }
            if (this.matches.get(i).intValue() >= max) {
                this.match = i;
                break;
            }
            i++;
        }
        if (z) {
            reveal();
        }
        showMatch();
    }

    private void step(int i) {
        if (this.matches.isEmpty()) {
            return;
        }
        this.match = ((this.match + i) + this.matches.size()) % this.matches.size();
        reveal();
        showMatch();
    }

    private void reveal() {
        Layout layout = this.text.getLayout();
        int i = this.match;
        if (i < 0 || layout == null) {
            return;
        }
        int intValue = this.matches.get(i).intValue();
        if (this.matchLength + intValue > this.text.length()) {
            return;
        }
        this.text.stopScroll();
        this.text.setSelection(intValue, this.matchLength + intValue);
        final int max = Math.max(0, Math.min(Math.max(0, ((layout.getHeight() + this.text.getTotalPaddingTop()) + this.text.getTotalPaddingBottom()) - this.text.getHeight()), layout.getLineTop(layout.getLineForOffset(intValue)) - (this.text.getHeight() / 3)));
        this.text.post(new Runnable() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda17
            @Override // java.lang.Runnable
            public final void run() {
                EditorActivity.this.m1980lambda$15$comappsolarmEditorActivity(max);
            }
        });
    }

    /* renamed from: lambda$15$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1980lambda$15$comappsolarmEditorActivity(int i) {
        this.text.scrollTo(0, i);
    }

    private void showMatch() {
        String str;
        TextView textView = this.counter;
        if (this.query.length() == 0) {
            str = "";
        } else {
            str = String.valueOf(this.match + 1) + "/" + this.matches.size();
        }
        textView.setText(str);
        paint();
    }

    private void paintMatches(Editable editable, int i, int i2) {
        int i3 = 0;
        for (Found found : (Found[]) editable.getSpans(0, editable.length(), Found.class)) {
            editable.removeSpan(found);
        }
        while (i3 < this.matches.size()) {
            int intValue = this.matches.get(i3).intValue();
            int i4 = this.matchLength + intValue;
            if (intValue >= i && i4 <= i2 && i4 <= editable.length()) {
                editable.setSpan(new Found(i3 == this.match ? -5215744 : 1716365055), intValue, i4, 33);
            }
            i3++;
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        this.handler.removeCallbacksAndMessages(null);
        this.worker.shutdownNow();
        super.onDestroy();
    }

    private void fail(String str) {
        Toast.makeText(this, str, 1).show();
        finish();
    }

    private boolean save() {
        Throwable th = null;
        try {
            OutputStreamWriter outputStreamWriter = new OutputStreamWriter(new FileOutputStream(this.file), StandardCharsets.UTF_8);
            try {
                outputStreamWriter.write(this.text.getText().toString());
                this.changed = false;
                Toast.makeText(this, L.t("Сохранено", "Saved"), 0).show();
                return true;
            } finally {
                outputStreamWriter.close();
            }
        } catch (Throwable th2) {
            if (0 == 0) {
                throw th2;
            }
            if (null == th2) {
                throw null;
            }
            try {
                th.addSuppressed(th2);
                throw null;
            } catch (IOException e) {
                Toast.makeText(this, String.valueOf(L.t("Не сохранено: ", "Not saved: ")) + e.getMessage(), 1).show();
                return false;
            }
            Toast.makeText(this, String.valueOf(L.t("Не сохранено: ", "Not saved: ")) + e.getMessage(), 1).show();
            return false;
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        LinearLayout linearLayout = this.searchBar;
        if (linearLayout != null && linearLayout.getVisibility() == 0) {
            closeSearch();
        } else if (!this.changed) {
            finish();
        } else {
            new AlertDialog.Builder(this).setTitle(L.t("Сохранить изменения?", "Save changes?")).setPositiveButton(L.t("Сохранить", "Save"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda6
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    EditorActivity.this.m1981lambda$16$comappsolarmEditorActivity(dialogInterface, i);
                }
            }).setNegativeButton(L.t("Не сохранять", "Don't save"), new DialogInterface.OnClickListener() { // from class: com.app.solarm.EditorActivity$$ExternalSyntheticLambda7
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    EditorActivity.this.m1982lambda$17$comappsolarmEditorActivity(dialogInterface, i);
                }
            }).setNeutralButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).show();
        }
    }

    /* renamed from: lambda$16$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1981lambda$16$comappsolarmEditorActivity(DialogInterface dialogInterface, int i) {
        if (save()) {
            finish();
        }
    }

    /* renamed from: lambda$17$com-app-solarm-EditorActivity, reason: not valid java name */
    /* synthetic */ void m1982lambda$17$comappsolarmEditorActivity(DialogInterface dialogInterface, int i) {
        finish();
    }
}
