# WorkManager / Room: keep the generated database constructor
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}