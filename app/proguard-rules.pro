# BAEUM (배움) — Production R8 / ProGuard Rules for Play Store Release Builds

# Preserve Kotlin metadata & Moshi reflection / generated adapters for JSON Backup & Restore
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, *Annotation*
-keep class kotlin.Metadata { *; }

-keep class com.armstrang.baeum.data.repository.BaeumBackupPayload { *; }
-keep class com.armstrang.baeum.data.repository.EngagementBackup { *; }
-keep class com.armstrang.baeum.data.repository.VocabProgressBackup { *; }
-keep class com.armstrang.baeum.data.repository.DailyStudyBackup { *; }
-keep class com.armstrang.baeum.data.repository.QuizRecordBackup { *; }
-keep class com.armstrang.baeum.data.repository.SpeakingSessionBackup { *; }
-keep class com.armstrang.baeum.data.repository.ExamAttemptBackup { *; }
-keep class com.armstrang.baeum.data.repository.GrammarBookmarkBackup { *; }
-keep class com.armstrang.baeum.data.repository.ReviewLogBackup { *; }
-keep class com.armstrang.baeum.data.repository.*JsonAdapter { *; }

# Keep Room entities & generated database implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# Keep DataStore & Kotlinx Coroutines internals cleanly
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}
-dontwarn kotlinx.coroutines.debug.**

# Preserve clean stack traces for beta diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
