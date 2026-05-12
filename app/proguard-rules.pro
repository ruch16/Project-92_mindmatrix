# ============================================================
# proguard-rules.pro — Kaushalya Karnataka
# ============================================================

# ── Room ─────────────────────────────────────────────────────
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers @androidx.room.Entity class * { *; }

# ── Hilt ──────────────────────────────────────────────────────
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keepclasseswithmembernames class * {
    @dagger.hilt.* <fields>;
    @dagger.hilt.* <methods>;
}

# ── Kotlinx Serialization ────────────────────────────────────
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class **$$serializer {
    kotlinx.serialization.descriptors.SerialDescriptor descriptor;
}
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}

# ── ZXing ─────────────────────────────────────────────────────
-keep class com.google.zxing.** { *; }
-keep class com.journeyapps.barcodescanner.** { *; }

# ── Gemini AI SDK ─────────────────────────────────────────────
-keep class com.google.ai.client.generativeai.** { *; }

# ── Coil ──────────────────────────────────────────────────────
-keep class coil.** { *; }

# ── Keep entity data classes for Room reflection ──────────────
-keep class com.kaushalya.karnataka.data.db.entity.** { *; }

# ── General Android ───────────────────────────────────────────
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
