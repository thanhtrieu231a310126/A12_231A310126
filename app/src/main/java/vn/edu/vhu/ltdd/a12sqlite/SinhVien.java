package vn.edu.vhu.ltdd.a12sqlite;

/** Mot dong trong bang sinh_vien. */
public class SinhVien {
    private long id;            // khoa chinh, do SQLite tu sinh
    private String maSv;
    private String hoTen;
    private String lop;
    private double diem;

    public SinhVien(long id, String maSv, String hoTen, String lop, double diem) {
        this.id = id;
        this.maSv = maSv;
        this.hoTen = hoTen;
        this.lop = lop;
        this.diem = diem;
    }

    /** Dung khi tao moi: chua co id vi SQLite se cap. */
    public SinhVien(String maSv, String hoTen, String lop, double diem) {
        this(-1, maSv, hoTen, lop, diem);
    }

    public long getId() { return id; }
    public String getMaSv() { return maSv; }
    public String getHoTen() { return hoTen; }
    public String getLop() { return lop; }
    public double getDiem() { return diem; }
    public void setId(long id) { this.id = id; }
}
