package vn.edu.vhu.ltdd.a12sqlite;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

/**
 * Lop quan ly tep co so du lieu.
 *
 * SQLiteOpenHelper lo giup ta ba viec:
 *   - Tao tep .db lan dau ung dung can toi (goi onCreate).
 *   - Goi onUpgrade khi DATABASE_VERSION tang len.
 *   - Mo san ket noi va giu lai de dung nhieu lan.
 *
 * Tep nam o /data/data/<package>/databases/ — chi ung dung nay doc duoc.
 */
public class DbHelper extends SQLiteOpenHelper {
    private static final String TAG = "A12_231A310126";

    public static final String DB_NAME = "quanlysv.db";
    public static final int DB_VERSION = 1;   // TANG so nay moi khi doi cau truc bang

    public static final String TABLE = "sinh_vien";
    public static final String COL_ID = "id";
    public static final String COL_MA_SV = "ma_sv";
    public static final String COL_HO_TEN = "ho_ten";
    public static final String COL_LOP = "lop";
    public static final String COL_DIEM = "diem";

    /** Cau lenh tao bang. Viet tren nhieu dong cho de doc. */
    private static final String SQL_CREATE =
            "CREATE TABLE " + TABLE + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_MA_SV + " TEXT NOT NULL UNIQUE, " +   // UNIQUE: khong cho trung MSSV
            COL_HO_TEN + " TEXT NOT NULL, " +
            COL_LOP + " TEXT, " +
            COL_DIEM + " REAL DEFAULT 0)";

    public DbHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    /** Chi chay MOT LAN, luc tep .db chua ton tai. */
    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "onCreate: tao bang " + TABLE);
        db.execSQL(SQL_CREATE);
        // Them vai dong mau de man hinh khong trong tron lan dau chay
        db.execSQL("INSERT INTO " + TABLE + " (" + COL_MA_SV + ", " + COL_HO_TEN
                + ", " + COL_LOP + ", " + COL_DIEM + ") VALUES "
                + "('2201234567', 'Nguyễn Văn A', 'CNTT K22', 8.5), "
                + "('2201234568', 'Trần Thị B', 'CNTT K22', 7.0), "
                + "('2201234569', 'Lê Văn C', 'CNTT K22', 9.2)");
    }

    /** Chay khi DB_VERSION tang. Cach don gian nhat cho bai lab: xoa roi tao lai. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "onUpgrade " + oldVersion + " -> " + newVersion + ": xoa va tao lai bang");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }
}
