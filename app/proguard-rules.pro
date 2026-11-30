# Room veritabanı ve DAO sınıfları
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class com.gunlukgelisim.app.data.Converters { *; }
-dontwarn androidx.room.paging.**

# DataStore ve enum adlarıyla saklanan tipler (valueOf / .name)
-keep enum com.gunlukgelisim.app.** { *; }
-keepclassmembers enum com.gunlukgelisim.app.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Glance AppWidget alıcıları, widget sınıfları ve yansımayla örneklenen ActionCallback alt sınıfları
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    public <init>();
}
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}

# Hızlı Ayarlar kutucuğu (TileService) ve BroadcastReceiver bileşenleri
-keep class * extends android.service.quicksettings.TileService { *; }
-keep class * extends android.content.BroadcastReceiver { *; }
