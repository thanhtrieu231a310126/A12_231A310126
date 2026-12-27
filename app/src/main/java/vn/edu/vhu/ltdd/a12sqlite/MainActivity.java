package vn.edu.vhu.ltdd.a12sqlite;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "A12_231A310126";

    // NC1: SharedPreferences luu ten lop mac dinh
    private static final String PREF_NAME = "cai_dat";
    private static final String KEY_LOP_MAC_DINH = "lop_mac_dinh";

    private SinhVienDao dao;
    private final List<SinhVien> danhSach = new ArrayList<>();
    private SinhVienAdapter adapter;
    private EditText edtMaSv, edtHoTen, edtLop, edtDiem;
    private TextView tvThongKe, tvThongKeNc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        edtMaSv = findViewById(R.id.edtMaSv);
        edtHoTen = findViewById(R.id.edtHoTen);
        edtLop = findViewById(R.id.edtLop);
        edtDiem = findViewById(R.id.edtDiem);
        tvThongKe = findViewById(R.id.tvThongKe);
        tvThongKeNc = findViewById(R.id.tvThongKeNc);
        Button btnThem = findViewById(R.id.btnThem);

        RecyclerView rv = findViewById(R.id.rvSinhVien);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SinhVienAdapter(danhSach);
        rv.setAdapter(adapter);

        // NC1: doc lop mac dinh da luu lan truoc (neu co)
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        edtLop.setText(prefs.getString(KEY_LOP_MAC_DINH, ""));

        // Tao DAO — chinh luc nay tep .db duoc tao neu chua co
        dao = new SinhVienDao(this);
        napDanhSach();

        btnThem.setOnClickListener(v -> themSinhVien());
    }

    /** Doc lai toan bo du lieu tu CSDL va ve lai danh sach. */
    private void napDanhSach() {
        danhSach.clear();
        danhSach.addAll(dao.layTatCa());
        adapter.notifyDataSetChanged();
        tvThongKe.setText(getString(R.string.thong_ke, dao.dem(), dao.diemTrungBinh()));
        // NC2: so sinh vien dat + diem cao nhat
        tvThongKeNc.setText(getString(R.string.thong_ke_nc, dao.demDat(), dao.diemCaoNhat()));
        Log.d(TAG, "Nap " + danhSach.size() + " sinh vien tu CSDL");
    }

    private void themSinhVien() {
        String maSv = edtMaSv.getText().toString().trim().toUpperCase(Locale.ROOT);
        String hoTen = edtHoTen.getText().toString().trim();
        String lop = edtLop.getText().toString().trim();
        String diemStr = edtDiem.getText().toString().trim();

        if (!maSv.matches("[A-Z0-9]{10}")) {
            edtMaSv.setError(getString(R.string.err_ma_sv));
            edtMaSv.requestFocus();
            return;
        }
        if (hoTen.isEmpty()) {
            edtHoTen.setError(getString(R.string.err_ho_ten));
            edtHoTen.requestFocus();
            return;
        }
        double diem;
        try {
            diem = Double.parseDouble(diemStr);
        } catch (NumberFormatException e) {
            edtDiem.setError(getString(R.string.err_diem));
            edtDiem.requestFocus();
            return;
        }
        if (diem < 0 || diem > 10) {
            edtDiem.setError(getString(R.string.err_diem_range));
            edtDiem.requestFocus();
            return;
        }

        long id = dao.themMoi(new SinhVien(maSv, hoTen, lop, diem));
        if (id == -1) {
            // Vi pham rang buoc UNIQUE cua cot ma_sv
            edtMaSv.setError(getString(R.string.err_trung_ma));
            edtMaSv.requestFocus();
            Toast.makeText(this, R.string.err_trung_ma, Toast.LENGTH_SHORT).show();
            return;
        }

        // NC1: ghi nho lop vua dung lam lop mac dinh cho lan sau
        if (!lop.isEmpty()) {
            getSharedPreferences(PREF_NAME, MODE_PRIVATE)
                    .edit()
                    .putString(KEY_LOP_MAC_DINH, lop)
                    .apply();
        }

        Log.d(TAG, "Da them sinh vien, id = " + id);
        Toast.makeText(this, getString(R.string.da_them, id), Toast.LENGTH_SHORT).show();
        edtMaSv.setText("");
        edtHoTen.setText("");
        edtDiem.setText("");
        // Giu nguyen o Lop de nhap tiep sinh vien cung lop
        edtMaSv.requestFocus();
        napDanhSach();   // doc lai tu CSDL de chac chan man hinh khop du lieu that
    }

    @Override
    protected void onDestroy() {
        if (dao != null) {
            dao.dong();      // tra lai ket noi CSDL
        }
        super.onDestroy();
    }
}
