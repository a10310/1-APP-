package il.co.app1.transfer;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int PICK_APK = 41;
    private Uri selectedApk;
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 48, 32, 32);
        root.setGravity(Gravity.TOP);

        TextView title = new TextView(this);
        title.setText("אפליקציה 1\nהעברת קובץ APK");
        title.setTextSize(24);
        root.addView(title);

        status = new TextView(this);
        status.setText("\nבחר קובץ APK מהמכשיר.");
        status.setTextSize(16);
        root.addView(status);

        Button choose = new Button(this);
        choose.setText("בחירת קובץ APK");
        choose.setOnClickListener(v -> chooseApk());
        root.addView(choose);

        Button send = new Button(this);
        send.setText("שליחה באמצעות Bluetooth / שיתוף Android");
        send.setOnClickListener(v -> shareApk());
        root.addView(send);

        TextView note = new TextView(this);
        note.setText("\nהערה: במכשיר המקבל Android עשויה לבקש אישור התקנה. העתקה ואתחול אינם מתקינים APK בפני עצמם.");
        note.setTextSize(14);
        root.addView(note);
        setContentView(root);
    }

    private void chooseApk() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("application/vnd.android.package-archive");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, PICK_APK);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == PICK_APK && result == RESULT_OK && data != null && data.getData() != null) {
            selectedApk = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(selectedApk,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException ignored) {}
            status.setText("נבחר: " + displayName(selectedApk));
        }
    }

    private String displayName(Uri uri) {
        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (i >= 0) return c.getString(i);
            }
        } catch (Exception ignored) {}
        return uri.getLastPathSegment() == null ? "APK" : uri.getLastPathSegment();
    }

    private void shareApk() {
        if (selectedApk == null) {
            Toast.makeText(this, "תחילה בחר קובץ APK", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("application/vnd.android.package-archive");
        send.putExtra(Intent.EXTRA_STREAM, selectedApk);
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(Intent.createChooser(send, "שליחת קובץ APK"));
        } catch (Exception e) {
            Toast.makeText(this, "לא נמצא יישום שיתוף מתאים במכשיר", Toast.LENGTH_LONG).show();
        }
    }
}
