# Standard Android and Compose rules apply. No custom rules are needed.

# Keep enum constant names: they are persisted as JSON strings and read back by name.
-keepclassmembers enum de.typenkompass.app.data.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    <fields>;
}
-keepclassmembers enum de.typenkompass.app.domain.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    <fields>;
}
