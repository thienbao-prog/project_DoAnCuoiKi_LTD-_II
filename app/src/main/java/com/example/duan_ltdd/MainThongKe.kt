package com.example.duan_ltdd

import android.content.Context
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.duan_ltdd.DAO.BookDao
import com.example.duan_ltdd.Database.AppDatabase
import com.example.duan_ltdd.Entity.Book
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.DataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class MainThongKe : AppCompatActivity() {
    //tạo database để chứa dữ liệu và truy vấn
    private lateinit var db: AppDatabase
    private lateinit var bookDao: BookDao
    lateinit var tvTongSLSach: TextView
    lateinit var tvSLSachDaDoc: TextView
    lateinit var tvSLSachChuaDoc: TextView
    lateinit var tvSLTienDo: TextView
    lateinit var pbTienBo: ProgressBar
    lateinit var tvThoiGianDoc: TextView
    lateinit var pieChartSLSach: PieChart
    lateinit var barChartTheLoaiSach: BarChart
    lateinit var tvBack_TK_Admin: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_thong_ke)
        //ánh xạ các biến
        setControl()
        //gán sự kiện cho các thực thể
        setEvent()
    }

    //Ánh xạ
    private fun setControl() {
        tvTongSLSach = findViewById(R.id.tvTongSLSach)
        tvSLSachDaDoc = findViewById(R.id.tvSLSachDaDoc)
        tvSLSachChuaDoc = findViewById(R.id.tvSLSachChuaDoc)
        tvSLTienDo = findViewById(R.id.SLTienDo)
        pbTienBo = findViewById(R.id.pbTienDo)
        tvThoiGianDoc = findViewById(R.id.tvThoiGianDoc)
        pieChartSLSach = findViewById(R.id.pieChartSLSach)
        barChartTheLoaiSach = findViewById(R.id.barChartTheLoaiSach)
        tvBack_TK_Admin = findViewById(R.id.tvBack_TK_Admin)
        db = AppDatabase.getInstances(this)
        bookDao = db.bookDao()
    }

    //Gán dữ liệu vào chương trình
    private fun setValue() {
        lifecycleScope.launch(Dispatchers.IO) {
            val tongSach = bookDao.getAllBook()
            val tongSachDaDoc = bookDao.getBookByTrangThai(true)
            val tongSachChuaDoc = bookDao.getBookByTrangThai(false)
            //Kiểm tra xem các biến dữ liệu có rỗng không
            if (!tongSach.isEmpty() && tongSachChuaDoc != null && tongSachDaDoc != null) {
                tvTongSLSach.text = tongSach.size.toString()
                //Tạo biểu đồ cột
                setBieuDoCot(barChartTheLoaiSach, tongSach)
                //Gắn dữ liệu vào các bảng thống kê
                tvSLSachDaDoc.text = tongSachDaDoc.size.toString()
                tvSLSachChuaDoc.text = tongSachChuaDoc.size.toString()
                tvSLTienDo.text = "${(tongSachDaDoc.size * 100) / tongSach.size}%"
                pbTienBo.progress = (tongSachDaDoc.size * 100) / tongSach.size
                //Tạo biểu đồ tròn
                setBieuDoTron(pieChartSLSach, tongSach.size.toFloat(), tongSachDaDoc.size.toFloat())
                //Gắn thời gian vào thống kê tiến bộ
                val days = tongThoiGianDoc(tongSach.filter { it.trangThai == true }.toMutableList())
                withContext(Dispatchers.Main) {
                    tvThoiGianDoc.text = days.toString() + " Ngày"
                }
            }
        }

    }

    //Hàm gán sự kiện
    private fun setEvent() {
        tvBack_TK_Admin.setOnClickListener {
            finish()
        }
        setValue()
    }

    //Hàm đọc thời gian đọc sách hiển thị lên màn hình
    private fun tongThoiGianDoc(dsSach: MutableList<Book>): Long {
        var tongMillis = 0L
        if (!dsSach.isEmpty()) {
            val danhSachThoiGian = dsSach
                .filter { it.trangThai && it.thoiGianDoc > 0 }
                .map { it.thoiGianDoc }
            if (danhSachThoiGian.size < 2) return 0L
            val thoiGianLanDau = danhSachThoiGian.minOrNull()!!
            val thoiGianLanCuoi = danhSachThoiGian.maxOrNull()!!
            tongMillis = (thoiGianLanCuoi - thoiGianLanDau) / (1000 * 60)
        }
        return tongMillis
    }

    //Hàm truy vấn tạo biểu đồ tròn
    private fun setBieuDoTron(pieChart: PieChart, slTong: Float, slDaDoc: Float) {
        //Tạo danh sách dữ liệu cho biểu đồ tròn
        val entries = listOf(
            PieEntry(slDaDoc, "Số Lượng Đã Đọc"),
            PieEntry(slTong - slDaDoc, "Số Lượng Chưa Đọc")
        )
        //Tắt tạo tâm hình tròn
        pieChart.isDrawHoleEnabled = false;
        //Tạo dữ liệu biểu đồ tròn
        val dataset = PieDataSet(entries, "")
        //Tạo danh sách màu cho biểu đồ
        dataset.colors = listOf(
            Color.parseColor("#3BEAD9"),
            Color.parseColor("#7ADDEA")
        )
        //Điều chỉnh kiểu hiển thị thông số trên biểu đồ(0.00 -> 0)
        dataset.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return String.format("% .0f", value)
            }
        }
        //Điều chỉnh màu tiêu đề, kích cỡ
        pieChart.setEntryLabelColor(Color.TRANSPARENT)
        pieChart.setEntryLabelTextSize(0f)
        //Điều chỉnh màu sắc chữ, cỡ chữ dữ liệu
        dataset.valueTextColor = Color.WHITE;
        dataset.valueTextSize = 15f;
        //Tạo data cho biểu đồ
        val data = PieData(dataset)
        //Gắn data, điều chỉnh kích cỡ chú thích
        pieChart.data = data
        pieChart.legend.textColor = Color.WHITE
        pieChart.legend.textSize = 15f
        //Tắt description
        pieChart.description.isEnabled = false
    }

    //Hàm tạo biểu đồ cột
    private fun setBieuDoCot(barChart: BarChart, dsSach: MutableList<Book>) {
        //Tạo dữ liệu biểu đồ cột
        val slKhoaHoc = dsSach.count { it.theLoai.lowercase() == "khoa học" }.toFloat()
        val slLichSu = dsSach.count { it.theLoai.lowercase() == "lịch sử" }.toFloat()
        val slKinhDi = dsSach.count { it.theLoai.lowercase() == "kinh dị" }.toFloat()
        val slVienTuong = dsSach.count { it.theLoai.lowercase() == "viễn tưởng" }.toFloat()
        //Tạo danh sách dữ liệu
        val entries = listOf(
            BarEntry(0f, slKhoaHoc),
            BarEntry(1f, slLichSu),
            BarEntry(2f, slKinhDi),
            BarEntry(3f, slVienTuong),
        )
        //Tạo dữ liệu cột
        val dataSet = BarDataSet(entries, "Số Lượng Theo Thể Loại")
        //Điều chỉnh màu
        dataSet.colors = listOf(
            Color.parseColor("#2196F3"),
            Color.parseColor("#0D5085"),
            Color.parseColor("#780F8A"),
            Color.parseColor("#B80D47")
        )
        //Điều chỉnh cách hiển thị dữ liệu
        dataSet.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return String.format("% .0f", value)
            }
        }
        //Điều chỉnh kích cỡ dữ liệu, màu chữ
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 15f
        //Tạo dữ liệu
        val barData = BarData(dataSet)
        //Gắn dữ liệu
        barChart.data = barData
        //Tạo tiêu đồ cột
        val label = listOf("Khoa Học", "Lịch Sử", "Kinh Dị", "Viễn Tưởng")
        //Gắn dữ liệu tiêu đồ cho biểu đồ
        barChart.xAxis.valueFormatter = IndexAxisValueFormatter(label)
        barChart.xAxis.granularity = 1f
        barChart.xAxis.position = XAxis.XAxisPosition.BOTTOM;
        //Điều chỉnh màu, kích cỡ thanh dữ liệu cột ngang
        barChart.xAxis.textColor = Color.WHITE
        barChart.xAxis.textSize = 12f
        //Điều chỉnh màu, kích cỡ thanh dữ liệu cột dọc trái
        barChart.axisLeft.textColor = Color.WHITE
        barChart.axisLeft.textSize = 12f
        //Điều chỉnh màu, kích cỡ thanh dữ liệu cột phải
        barChart.axisRight.textColor = Color.WHITE
        barChart.axisRight.textSize = 12f
        //Điều chỉnh màu, kích cỡ chú thích
        barChart.legend.textColor = Color.WHITE
        barChart.legend.textSize = 15f
        //Tắt description
        barChart.description.isEnabled = false
    }
}