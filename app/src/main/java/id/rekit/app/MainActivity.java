package id.rekit.app;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.DatePicker;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int REQUEST_BACKUP = 1;
    private static final int LIGHT_NAVIGATION_BAR = 0x10;
    private static final int LIGHT_STATUS_BAR = 0x2000;

    private WebView web;
    private String pendingBackup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= 26) {
            View decor = getWindow().getDecorView();
            decor.setSystemUiVisibility(decor.getSystemUiVisibility() | LIGHT_NAVIGATION_BAR);
            getWindow().setNavigationBarColor(0xFFF6FBF2);
        }

        web = new WebView(this);
        web.setBackgroundColor(0xFFF6FBF2);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return !url.startsWith("file:///android_asset/");
            }
        });
        web.addJavascriptInterface(new Bridge(), "RekitAndroid");
        web.addJavascriptInterface(new ExportBridge(), "AndroidBridge");
        setContentView(web);
        web.loadUrl("file:///android_asset/www/index.html");
    }

    private class ExportBridge {
        @JavascriptInterface
        public void saveFile(final String fileName, final String content, final String mimeType) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                        File file = new File(dir, fileName);
                        try (FileOutputStream out = new FileOutputStream(file)) {
                            out.write(content.getBytes("UTF-8"));
                        }
                        Toast.makeText(MainActivity.this, "Tersimpan: " + file.getName(), Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Gagal menyimpan: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
            });
        }

        @JavascriptInterface
        public void printPage() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                    if (printManager != null) {
                        printManager.print(
                                "Laporan Rekit",
                                web.createPrintDocumentAdapter("Laporan_Rekit"),
                                new PrintAttributes.Builder().build()
                        );
                    }
                }
            });
        }
    }

    private class Bridge {
        @JavascriptInterface
        public void pickDate(final String iso) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (!iso.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        return;
                    }
                    String[] parts = iso.split("-");
                    new DatePickerDialog(MainActivity.this, new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker view, int year, int month, int day) {
                            String picked = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
                            web.evaluateJavascript("window.rekitSetDate('" + picked + "')", null);
                        }
                    }, Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2])).show();
                }
            });
        }

        @JavascriptInterface
        public void saveBackup(final String json) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    pendingBackup = json;
                    Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("application/json");
                    intent.putExtra(Intent.EXTRA_TITLE, "rekit-cadangan.json");
                    startActivityForResult(intent, REQUEST_BACKUP);
                }
            });
        }

        @JavascriptInterface
        public void setDarkMode(final boolean dark) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (Build.VERSION.SDK_INT >= 26) {
                        View decor = getWindow().getDecorView();
                        int flags = decor.getSystemUiVisibility();
                        if (dark) {
                            flags &= ~LIGHT_NAVIGATION_BAR;
                            flags &= ~LIGHT_STATUS_BAR;
                        } else {
                            flags |= LIGHT_NAVIGATION_BAR;
                            flags |= LIGHT_STATUS_BAR;
                        }
                        decor.setSystemUiVisibility(flags);
                        getWindow().setNavigationBarColor(dark ? 0xFF101411 : 0xFFF6FBF2);
                        getWindow().setStatusBarColor(dark ? 0xFF101411 : 0xFFF6FBF2);
                    }
                    web.setBackgroundColor(dark ? 0xFF101411 : 0xFFF6FBF2);
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != REQUEST_BACKUP || resultCode != RESULT_OK || data == null || pendingBackup == null) {
            return;
        }
        Uri uri = data.getData();
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            out.write(pendingBackup.getBytes("UTF-8"));
            web.evaluateJavascript("window.rekitBackupDone()", null);
            Toast.makeText(this, "Cadangan tersimpan", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Gagal menyimpan cadangan", Toast.LENGTH_SHORT).show();
        }
        pendingBackup = null;
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.rekitBack ? window.rekitBack() : false", new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String handled) {
                if (!"true".equals(handled)) {
                    finish();
                }
            }
        });
    }
}
