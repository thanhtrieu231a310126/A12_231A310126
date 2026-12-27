package vn.edu.vhu.ltdd.a12sqlite;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SinhVienTest {
    @Test
    public void sinhVienMoiChuaCoId() {
        SinhVien sv = new SinhVien("2201234570", "Pham Van D", "CNTT K22", 6.5);
        assertEquals(-1, sv.getId());
        assertEquals("2201234570", sv.getMaSv());
        assertEquals(6.5, sv.getDiem(), 0.001);
    }
}
