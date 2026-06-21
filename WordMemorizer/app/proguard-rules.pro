# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the SDK tools.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep Room entities
-keep class com.example.wordmemorizer.model.** { *; }

# Keep Retrofit interfaces
-keep,allowobfuscation interface com.example.wordmemorizer.network.ApiService

# Keep data classes used for serialization
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
