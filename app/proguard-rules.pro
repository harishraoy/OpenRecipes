# OpenRecipes uses no reflection-based serialization (org.json is parsed by hand),
# so the default Android and library consumer rules are enough.

# Keep line numbers so Play Console crash reports are readable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
