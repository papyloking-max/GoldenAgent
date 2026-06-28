# GoldenAgent
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class com.goldenagent.** { *; }
-dontwarn org.eclipse.jgit.**
-dontwarn com.hierynomus.**
-dontwarn org.slf4j.**
-keep class com.google.crypto.tink.** { *; }
