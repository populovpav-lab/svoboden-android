package ru.svoboden.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class QuitWidgetProvider extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) updateOne(context, manager, id);
    }
    public static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, QuitWidgetProvider.class));
        for (int id : ids) updateOne(context, manager, id);
    }
    private static void updateOne(Context context, AppWidgetManager manager, int id) {
        android.content.SharedPreferences p = context.getSharedPreferences("svoboden_widget", Context.MODE_PRIVATE);
        String quit = p.getString("quitDate", "2026-12-11T20:00");
        int cigs = p.getInt("cigs", 13), packSize = Math.max(1, p.getInt("packSize", 20));
        double price = 237.0;
        try { price = Double.parseDouble(p.getString("packPrice", "237")); } catch (Exception ignored) { }
        String currency = p.getString("currency", "₽");
        long start = System.currentTimeMillis();
        try { start = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).parse(quit).getTime(); } catch (Exception ignored) { }
        long elapsed = Math.max(0, System.currentTimeMillis() - start);
        long seconds = elapsed / 1000;
        long days = seconds / 86400, hours = (seconds % 86400) / 3600, minutes = (seconds % 3600) / 60, secs = seconds % 60;
        double saved = (double)cigs / packSize * price * ((double)elapsed / 86400000.0);
        long notSmoked = (long)Math.floor((double)cigs * elapsed / 86400000.0);
        RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.widget_quit);
        v.setTextViewText(R.id.widgetTimer, String.format(Locale.getDefault(), "%02dд %02d:%02d:%02d", days, hours, minutes, secs));
        v.setTextViewText(R.id.widgetSaved, String.format(Locale.getDefault(), "%.0f %s сэкономлено", saved, currency));
        v.setTextViewText(R.id.widgetNotSmoked, String.format(Locale.getDefault(), "%d не выкурено", notSmoked));
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(context, 100 + id, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.widgetRoot, openPi);
        Intent sos = new Intent(context, MainActivity.class).putExtra("open_sos", true);
        PendingIntent sosPi = PendingIntent.getActivity(context, 200 + id, sos, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.widgetSos, sosPi);
        manager.updateAppWidget(id, v);
    }
}
