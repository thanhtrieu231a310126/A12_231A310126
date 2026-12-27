package vn.edu.vhu.ltdd.a12sqlite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) — noi DUY NHAT trong ung dung biet toi SQL.
 * Activity chi goi themMoi(), layTatCa()... chu khong tu viet cau lenh SQL.
 * Nho vay, sau nay doi sang Room hay sang API mang thi chi sua lop nay.
 */
public class SinhVienDao {
    private final DbHelper helper;

    public SinhVienDao(Context context) {
        this.helper = new DbHelper(context.getApplicationContext());
    }

    /**
     * Them mot sinh vien.
     * @return id vua duoc SQLite cap, hoac -1 neu that bai (vi du trung ma sinh vien).
     */
    public long themMoi(SinhVien sv) {
        SQLiteDatabase db = helper.getWritableDatabase();
        // ContentValues la cap "ten cot -> gia tri". Dung no thay cho viec
        // noi chuoi SQL bang dau + — noi chuoi de sai va de bi SQL injection.
        ContentValues v = new ContentValues();
        v.put(DbHelper.COL_MA_SV, sv.getMaSv());
        v.put(DbHelper.COL_HO_TEN, sv.getHoTen());
        v.put(DbHelper.COL_LOP, sv.getLop());
        v.put(DbHelper.COL_DIEM, sv.getDiem());
        // insert tra ve -1 khi vi pham rang buoc (o day la UNIQUE cua ma_sv)
        long id = db.insert(DbHelper.TABLE, null, v);
        if (id != -1) sv.setId(id);
        return id;
    }

    /** Lay toan bo danh sach, sap xep theo ho ten. */
    public List<SinhVien> layTatCa() {
        List<SinhVien> ds = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        // query(bang, cot, dieu kien, tham so, groupBy, having, orderBy)
        Cursor c = db.query(DbHelper.TABLE, null, null, null, null, null,
                DbHelper.COL_HO_TEN + " ASC");
        // try-finally de Cursor LUON duoc dong, ke ca khi co loi giua chung
        try {
            // Lay chi so cot MOT LAN truoc vong lap cho nhanh
            int iId = c.getColumnIndexOrThrow(DbHelper.COL_ID);
            int iMa = c.getColumnIndexOrThrow(DbHelper.COL_MA_SV);
            int iTen = c.getColumnIndexOrThrow(DbHelper.COL_HO_TEN);
            int iLop = c.getColumnIndexOrThrow(DbHelper.COL_LOP);
            int iDiem = c.getColumnIndexOrThrow(DbHelper.COL_DIEM);
            while (c.moveToNext()) {       // con tro bat dau TRUOC dong dau tien
                String lop = c.getString(iLop);
                ds.add(new SinhVien(
                        c.getLong(iId),
                        c.getString(iMa),
                        c.getString(iTen),
                        lop == null ? "" : lop,
                        c.getDouble(iDiem)));
            }
        } finally {
            c.close();
        }
        return ds;
    }

    /** Dem so dong bang cau truy van tho — minh hoa rawQuery. */
    public int dem() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + DbHelper.TABLE, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    /** Diem trung binh cua ca lop — minh hoa ham tong hop cua SQL. */
    public double diemTrungBinh() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT AVG(" + DbHelper.COL_DIEM + ") FROM " + DbHelper.TABLE, null);
        try {
            // Bang rong: AVG tra ve NULL, getDouble doc thanh 0
            return c.moveToFirst() ? c.getDouble(0) : 0;
        } finally {
            c.close();
        }
    }

    /** NC2: so sinh vien dat (diem >= 5). */
    public int demDat() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM " + DbHelper.TABLE
                        + " WHERE " + DbHelper.COL_DIEM + " >= ?",
                new String[]{"5"});
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    /** NC2: diem cao nhat. */
    public double diemCaoNhat() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT MAX(" + DbHelper.COL_DIEM + ") FROM " + DbHelper.TABLE, null);
        try {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        } finally {
            c.close();
        }
    }

    /** Goi khi khong dung nua (vi du trong onDestroy cua Activity). */
    public void dong() {
        helper.close();
    }
}
