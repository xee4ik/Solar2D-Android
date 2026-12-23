package com.app.solarm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import com.app.solarm.ProjectTemplates;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/* loaded from: classes.dex */
class NewProject {

    interface Done {
        void created(File file);
    }

    NewProject() {
    }

    static void show(final Activity activity, final File file, final Done done) {
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(Ui.dp(activity, 12), Ui.dp(activity, 8), Ui.dp(activity, 12), 0);
        final EditText editText = new EditText(activity);
        editText.setSingleLine();
        editText.setText("MyGame");
        editText.setSelectAllOnFocus(true);
        editText.setInputType(524289);
        linearLayout.addView(editText);
        final AlertDialog create = new AlertDialog.Builder(activity).setTitle(L.t("Создать проект", "Create project")).setView(linearLayout).setNegativeButton(L.t("Отмена", "Cancel"), (DialogInterface.OnClickListener) null).setPositiveButton(L.t("Создать", "Create"), (DialogInterface.OnClickListener) null).create();
        create.show();
        create.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.app.solarm.NewProject$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                NewProject.lambda$0(EditText.this, activity, file, create, done, view);
            }
        });
    }

    static /* synthetic */ void lambda$0(EditText editText, final Activity activity, File file, AlertDialog alertDialog, Done done, View view) {
        String trim = editText.getText().toString().trim();
        if (trim.isEmpty() || trim.startsWith(".") || trim.contains("/")) {
            Toast.makeText(activity, L.t("Такое имя не подходит", "This name is not allowed"), 0).show();
            return;
        }
        File file2 = new File(file, trim);
        if (file2.exists()) {
            Toast.makeText(activity, L.t("Уже есть", "Already exists"), 0).show();
            return;
        }
        try {
            ProjectTemplates.create(file2, new ProjectTemplates.Opener() { // from class: com.app.solarm.NewProject$$ExternalSyntheticLambda1
                @Override // com.app.solarm.ProjectTemplates.Opener
                public final InputStream open(String str) {
                    InputStream open;
                    open = Activity.this.getAssets().open("project/" + str);
                    return open;
                }
            });
            alertDialog.dismiss();
            done.created(file2);
        } catch (IOException e) {
            Toast.makeText(activity, String.valueOf(L.t("Не удалось создать: ", "Could not create: ")) + e.getMessage(), 1).show();
        }
    }
}
