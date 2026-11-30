package your.package.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public final class FortuneDatabase extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "fortune_teller.db";
    public static final int DATABASE_VERSION = 1;

    public FortuneDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        setWriteAheadLoggingEnabled(true);
    }

    @Override public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        // Execute the statements from fortune_teller_schema.sql here, or ship
        // the initialized database in assets and copy it before opening helper.
        throw new IllegalStateException("Install the prebuilt asset before opening this helper");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Add sequential ALTER/CREATE migrations here. Never drop user records.
        if (oldVersion < 2) {
            // Example future migration only; do not run in schema v1.
        }
    }
}
