-keep class com.mapbox.mapboxsdk.** { *; }
-dontwarn com.mapbox.mapboxsdk.**
-dontwarn com.mapbox.**
-keep class androidx.room.** { *; }

# Reproducible builds: impede o R8 de reescrever a otimizacao de ServiceLoader
# do kotlinx-coroutines (a ordem dos servicos pode variar entre builds).
-keep class kotlinx.coroutines.CoroutineExceptionHandler
-keep class kotlinx.coroutines.internal.MainDispatcherFactory
