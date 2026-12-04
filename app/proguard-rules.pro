# Kotlin serialization
-keepattributes *Annotation*, InnerClasses, EnclosingMethod
-keepclassmembers class ** {
    @kotlinx.serialization.Serializable *;
}
-keep,includedescriptorclasses class br.com.vapstor.roadlog.data.remote.model.**$$serializer { *; }
-keepclassmembers class br.com.vapstor.roadlog.data.remote.model.** {
    *** Companion;
}
-keepclasseswithmembers class br.com.vapstor.roadlog.data.remote.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room and generated DAO implementations
-keep class br.com.vapstor.roadlog.data.local.** { *; }
-keep class androidx.room3.** { *; }
-keepclassmembers class * extends androidx.room3.RoomDatabase { *; }

# WorkManager/Hilt assisted injection and worker entry
-keep class br.com.vapstor.roadlog.data.sync.SyncRoadtripsWorker { *; }
-keepclassmembers class br.com.vapstor.roadlog.data.sync.SyncRoadtripsWorker { *; }
-keep class br.com.vapstor.roadlog.RoadLogApplication { *; }
