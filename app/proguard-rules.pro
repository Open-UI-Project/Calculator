# The app is pure Kotlin + Compose. R8's defaults are enough.
# Keep the entry point explicit for older tooling.
-keep class org.openui.calculator.MainActivity { *; }

# ViewModel is created reflectively by AndroidViewModelFactory.
-keepclassmembers class org.openui.calculator.CalculatorViewModel {
    <init>(android.app.Application);
}

# Compose runtime keeps what it needs via its own consumer rules.
-dontwarn org.jetbrains.annotations.**
