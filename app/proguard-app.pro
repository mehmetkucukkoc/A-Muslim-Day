# A Muslim's Day — R8 rules for the release build.

# Readable crash reports in Play Console (upload the mapping file with each release).
-keepattributes SourceFile,LineNumberTable,Signature,*Annotation*,InnerClasses,EnclosingMethod
-renamesourcefileattribute SourceFile

# Settings, profiles, Room converters and the trackers store enum NAMES (valueOf/name());
# renaming them would silently reset users' choices after an update.
-keepclassmembers enum * { *; }

# Room entities and DAOs are read by generated code; keep their shape stable.
-keep class com.example.data.local.** { *; }

# Kotlin metadata used by libraries that inspect classes at runtime.
-keep class kotlin.Metadata { *; }

# Optional dependencies referenced by libraries but not shipped.
-dontwarn org.slf4j.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Firestore maps documents onto these classes by reflection (doc.toObject(HatimGroup::class.java)):
# field names and the no-arg constructor must survive.
-keep class com.example.data.model.** { *; }
-keepclassmembers class com.example.data.model.** { <init>(); }
