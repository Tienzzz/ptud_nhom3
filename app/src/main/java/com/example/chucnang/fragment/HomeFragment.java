package com.example.chucnang.fragment;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.example.chucnang.R;
import com.example.chucnang.activity.ViTienActivity;
import com.example.chucnang.adapter.ChonThangAdapter;
import com.example.chucnang.adapter.ViTienAdapter;
import com.example.chucnang.database.AppViewModel;
import com.example.chucnang.model.ChiTieu;
import com.example.chucnang.model.DanhMuc;
import com.example.chucnang.model.ViTien;

import net.cachapa.expandablelayout.ExpandableLayout;

import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment implements View.OnClickListener {
    private View view;

    //Database
    private AppViewModel appViewModel;
    //Chọn ngày
    private ExpandableLayout expMonth;
    private GridView gvPickMonth;
    private TextView txtYear;
    private ChonThangAdapter chonThangAdapter;
    private ImageButton btnLastYear, btnNextYear;
    //Chart
    private LineChart lcThongKeThuChi;
    private BarChart bcChiTieu;
    private BarChart bcThuNhap;

    //Dữ liệu
    private LiveData<List<ChiTieu>> chiTieuLiveData;
    private List<ChiTieu> listChiTieu;
    private List<DanhMuc> danhMucs;
    private LiveData<List<DanhMuc>> danhMucLiveData;
    private long day;
    private long month;
    private long year;
    private Date dateToday;

    //Ví tiền
    private RecyclerView rvViTien;
    private ViTienAdapter viTienAdapter;
    private LiveData<List<ViTien>> viTienLiveData;

    @Nullable
    @org.jetbrains.annotations.Nullable
    @Override
    public View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_home, container, false);

        buttonScrollToTop();
        addDatabase();

        Calendar calendar = Calendar.getInstance();
        dateToday = new Date(calendar.get(Calendar.YEAR) - 1900, calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        danhMucs = appViewModel.xuatDanhMuc();

        chonThangNam();
        addView();
        lineChart();
        barChartChiTieu();
        barChartThuNhap();
        return view;
    }

    private void addDatabase() {
        appViewModel = new ViewModelProvider(this).get(AppViewModel.class);
    }

    private void showThongTinBieuDo(Entry entry) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        Date date = new Date((long) entry.getX());
        builder.setMessage("Ngày: " + date.getDate() + "/" + (date.getMonth() + 1) + "/" + (date.getYear() + 1900)
                + "\nSố tiền: " + numberFormat(String.valueOf(entry.getY())));
        builder.setCancelable(true);
        // Create AlertDialog:
        AlertDialog alert = builder.create();
        alert.show();
    }

    private void addView() {
        lcThongKeThuChi = view.findViewById(R.id.lcThongKeThuChi);
        bcChiTieu = view.findViewById(R.id.bcChiTieu);
        bcThuNhap = view.findViewById(R.id.bcThuNhap);

        //Line chart
        chiTieuLiveData = appViewModel.tatCaChiTieu();
        listChiTieu = appViewModel.xuatChiTieu();
        chiTieuLiveData.observe(getViewLifecycleOwner(), new Observer<List<ChiTieu>>() {
            @Override
            public void onChanged(List<ChiTieu> chiTieuList) {
                listChiTieu = chiTieuList;
                lineChart();
                duLieuChiTieu();
                duLieuThuNhap();
            }
        });

        danhMucLiveData = appViewModel.tatCaDanhMuc();
        danhMucLiveData.observe(getViewLifecycleOwner(), new Observer<List<DanhMuc>>() {
            @Override
            public void onChanged(List<DanhMuc> danhMucList) {
                danhMucs = danhMucList;
                duLieuChiTieu();
                duLieuThuNhap();
            }
        });

        lcThongKeThuChi.setOnChartValueSelectedListener(new OnChartValueSelectedListener() {
            @Override
            public void onValueSelected(Entry e, Highlight h) {
                showThongTinBieuDo(e);
            }

            @Override
            public void onNothingSelected() {

            }
        });
        //Ví Tiền
        rvViTien = view.findViewById(R.id.rvViTien);
        rvViTien.setLayoutManager(new LinearLayoutManager(getContext()));
        viTienAdapter = new ViTienAdapter(getContext());
        rvViTien.setAdapter(viTienAdapter);
        viTienLiveData = appViewModel.tatCaViTien();
        viTienLiveData.observe(getViewLifecycleOwner(), new Observer<List<ViTien>>() {
            @Override
            public void onChanged(List<ViTien> viTienList) {
                viTienAdapter.submitList(viTienList);
            }
        });
        viTienAdapter.setOnItemClickListener(new ViTienAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(ViTien viTien) {
                startActivity(new Intent(getActivity(), ViTienActivity.class));
            }
        });
    }

    private void lineChart() {
        if (listChiTieu == null) return;
        List<Entry> listChi = new ArrayList<>();
        List<Entry> listThu = new ArrayList<>();
        //Tìm khoản chi
        for (int i = 0; i < listChiTieu.size(); i++) {
            ChiTieu chitieui = listChiTieu.get(i);
            long k = chitieui.getDate().getTime();
            if ((chitieui.getDate().getYear() + 1900) == year) {
                if (chitieui.getType() == 2) {
                    double tongChi = 0;
                    try {
                        tongChi += Double.parseDouble(chitieui.getMoney());
                        for (int j = i + 1; j < listChiTieu.size(); j++) {
                            ChiTieu chitieuj = listChiTieu.get(j);
                            if (chitieui.getDate().equals(chitieuj.getDate()) && chitieui.getType() == chitieuj.getType()) {
                                tongChi += Double.parseDouble(chitieuj.getMoney());
                                i = j;
                            }
                        }
                    } catch (Exception e) { e.printStackTrace(); }
                    listChi.add(new Entry(k, (float) tongChi));
                }
            }
        }
        //Tìm khoản thu
        for (int i = 0; i < listChiTieu.size(); i++) {
            ChiTieu chitieui = listChiTieu.get(i);
            long h = chitieui.getDate().getTime();
            if ((chitieui.getDate().getYear() + 1900) == year) {
                if (chitieui.getType() == 1) {
                    double tongThu = 0;
                    try {
                        tongThu += Double.parseDouble(chitieui.getMoney());
                        for (int j = i + 1; j < listChiTieu.size(); j++) {
                            ChiTieu chitieuj = listChiTieu.get(j);
                            if (chitieui.getDate().equals(chitieuj.getDate()) && chitieui.getType() == chitieuj.getType()) {
                                tongThu += Double.parseDouble(chitieuj.getMoney());
                                i = j;
                            }
                        }
                    } catch (Exception e) { e.printStackTrace(); }
                    listThu.add(new Entry(h, (float) tongThu));
                }
            }
        }
        LineDataSet chitieu = new LineDataSet(listChi, "Chi tiêu");
        chitieu.setColor(getResources().getColor(R.color.button_cancel));
        LineDataSet thunhap = new LineDataSet(listThu, "Thu nhập");
        thunhap.setColor(getResources().getColor(R.color.button_success));
        lcThongKeThuChi.animateX(200);
        lcThongKeThuChi.getAxisLeft().setAxisMinValue(0f);
        lcThongKeThuChi.getDescription().setEnabled(false);
        lcThongKeThuChi.getAxisRight().setEnabled(false);
        lcThongKeThuChi.getXAxis().setDrawGridLines(false);
        lcThongKeThuChi.getXAxis().setDrawLabels(false);
        LineData lineData = new LineData();
        lineData.addDataSet(thunhap);
        lineData.addDataSet(chitieu);
        lcThongKeThuChi.setData(lineData);
        lcThongKeThuChi.invalidate();
    }

    private void lineChartMonth(long month) {
        if (listChiTieu == null) return;
        List<Entry> listChi = new ArrayList<>();
        List<Entry> listThu = new ArrayList<>();
        //Tìm khoản chi
        for (int i = 0; i < listChiTieu.size(); i++) {
            ChiTieu chitieui = listChiTieu.get(i);
            if ((chitieui.getDate().getYear() + 1900) == year && chitieui.getDate().getMonth() == month) {
                int k = chitieui.getDate().getDate();
                if (chitieui.getType() == 2) {
                    double tongChi = 0;
                    try {
                        tongChi += Double.parseDouble(chitieui.getMoney());
                        for (int j = i + 1; j < listChiTieu.size(); j++) {
                            ChiTieu chitieuj = listChiTieu.get(j);
                            if (chitieui.getDate().equals(chitieuj.getDate()) && chitieui.getType() == chitieuj.getType()) {
                                tongChi += Double.parseDouble(chitieuj.getMoney());
                                i = j;
                            }
                        }
                    } catch (Exception e) { e.printStackTrace(); }
                    listChi.add(new Entry(k, (float) tongChi));
                }
            }
        }
        //Tìm khoản thu
        for (int i = 0; i < listChiTieu.size(); i++) {
            ChiTieu chitieui = listChiTieu.get(i);
            if ((chitieui.getDate().getYear() + 1900) == year && chitieui.getDate().getMonth() == month) {
                int k = chitieui.getDate().getDate();
                if (chitieui.getType() == 1) {
                    double tongThu = 0;
                    try {
                        tongThu += Double.parseDouble(chitieui.getMoney());
                        for (int j = i + 1; j < listChiTieu.size(); j++) {
                            ChiTieu chitieuj = listChiTieu.get(j);
                            if (chitieui.getDate().equals(chitieuj.getDate()) && chitieui.getType() == chitieuj.getType()) {
                                tongThu += Double.parseDouble(chitieuj.getMoney());
                                i = j;
                            }
                        }
                    } catch (Exception e) { e.printStackTrace(); }
                    listThu.add(new Entry(k, (float) tongThu));
                }
            }
        }
        LineDataSet chitieu = new LineDataSet(listChi, "Chi tiêu");
        chitieu.setColor(getResources().getColor(R.color.button_cancel));
        LineDataSet thunhap = new LineDataSet(listThu, "Thu nhập");
        thunhap.setColor(getResources().getColor(R.color.button_success));
        lcThongKeThuChi.animateX(200);
        lcThongKeThuChi.getAxisLeft().setAxisMinValue(0f);
        lcThongKeThuChi.getDescription().setEnabled(false);
        lcThongKeThuChi.getAxisRight().setEnabled(false);
        LineData lineData = new LineData();
        lineData.addDataSet(thunhap);
        lineData.addDataSet(chitieu);
        lcThongKeThuChi.setData(lineData);
        lcThongKeThuChi.invalidate();
    }

    private void chonThangNam() {
        expMonth = view.findViewById(R.id.expMonth);
        gvPickMonth = view.findViewById(R.id.gvPickMonth);
        txtYear = view.findViewById(R.id.txtYear);
        Calendar calendar = Calendar.getInstance();
        txtYear.setText(String.valueOf(calendar.get(Calendar.YEAR)));
        txtYear.setOnClickListener(this);
        chonThangAdapter = new ChonThangAdapter(getContext());
        gvPickMonth.setAdapter(chonThangAdapter);
        btnLastYear = view.findViewById(R.id.btnLastYear);
        btnNextYear = view.findViewById(R.id.btnNextYear);
        btnLastYear.setOnClickListener(this);
        btnNextYear.setOnClickListener(this);
        gvPickMonth.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (id < 12) {
                    lineChartMonth(id);
                } else {
                    lineChart();
                }
            }
        });
        getYear();
    }

    private void getYear() {
        try {
            year = Long.parseLong(txtYear.getText().toString());
        } catch (Exception e) {
            year = Calendar.getInstance().get(Calendar.YEAR);
        }
    }

    //Nút cuộn lên đầu trang
    private void buttonScrollToTop() {
        ImageButton btnScrollToTop = view.findViewById(R.id.btnScrollToTop);
        ScrollView scrHome = view.findViewById(R.id.scrHome);
        btnScrollToTop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scrHome.post(new Runnable() {
                    @Override
                    public void run() {
                        scrHome.smoothScrollTo(0, 0);
                    }
                });
            }
        });
        scrHome.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
            @Override
            public void onScrollChanged() {
                int scrollY = scrHome.getScrollY();
                if (scrollY > 500) {
                    btnScrollToTop.setVisibility(View.VISIBLE);
                } else {
                    btnScrollToTop.setVisibility(View.GONE);
                }
            }
        });
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.txtYear:
                expMonth.toggle();
                break;
            case R.id.btnLastYear:
                txtYear.setText(Integer.parseInt(txtYear.getText().toString()) - 1 + "");
                getYear();
                lineChart();
                break;
            case R.id.btnNextYear:
                txtYear.setText(Integer.parseInt(txtYear.getText().toString()) + 1 + "");
                getYear();
                lineChart();
                break;

        }
    }

    private void barChartThuNhap() {
        duLieuThuNhap();
    }

    private void duLieuThuNhap() {
        if (bcThuNhap == null || listChiTieu == null || danhMucs == null) return;
        ArrayList<BarEntry> giaTriThuNhap = new ArrayList<>();
        ArrayList<String> nhanThuNhap = new ArrayList<>();
        int k = 0;
        for (int i = 0; i < danhMucs.size(); i++) {
            DanhMuc danhMuc = danhMucs.get(i);
            double sum = 0;
            for (int j = 0; j < listChiTieu.size(); j++) {
                ChiTieu chiTieu = listChiTieu.get(j);
                // Thống kê theo tháng và năm
                if (chiTieu.getDate().getMonth() == dateToday.getMonth()
                        && chiTieu.getDate().getYear() == dateToday.getYear()
                        && chiTieu.getType() == 1
                        && chiTieu.getCategory() == danhMuc.getId()) {
                    try {
                        sum += Double.parseDouble(chiTieu.getMoney());
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }
            if (sum > 0) {
                giaTriThuNhap.add(new BarEntry(k, (float) sum));
                nhanThuNhap.add(danhMuc.getTenDanhMuc());
                k++;
            }
        }
        BarDataSet barDataSetThuNhap = new BarDataSet(giaTriThuNhap, null);
        barDataSetThuNhap.setColors(ColorTemplate.MATERIAL_COLORS);
        barDataSetThuNhap.setValueTextColor(Color.BLACK);
        bcThuNhap.getDescription().setEnabled(false);
        bcThuNhap.getAxisRight().setEnabled(false);
        bcThuNhap.getAxisLeft().setEnabled(false);
        bcThuNhap.getAxisLeft().setAxisMinValue(0f);
        bcThuNhap.getLegend().setEnabled(false);
        bcThuNhap.getXAxis().setDrawGridLines(false);
        bcThuNhap.animateY(500);
        XAxis xAxis = bcThuNhap.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.BLACK);
        ValueFormatter formatter = new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value >= 0 && value < nhanThuNhap.size()) {
                    return nhanThuNhap.get((int) value);
                }
                return "";
            }
        };
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(formatter);
        bcThuNhap.setDrawGridBackground(false);
        bcThuNhap.setDrawBarShadow(false);
        BarData barDataThuNhap = new BarData(barDataSetThuNhap);
        barDataThuNhap.setBarWidth(0.9f);
        bcThuNhap.setData(barDataThuNhap);
        bcThuNhap.invalidate();
    }

    private void barChartChiTieu() {
        duLieuChiTieu();
    }

    private void duLieuChiTieu() {
        if (bcChiTieu == null || listChiTieu == null || danhMucs == null) return;
        ArrayList<BarEntry> giaTriChiTieu = new ArrayList<>();
        ArrayList<String> nhanChiTieu = new ArrayList<>();
        int k = 0;
        for (int i = 0; i < danhMucs.size(); i++) {
            DanhMuc danhMuc = danhMucs.get(i);
            double sum = 0;
            for (int j = 0; j < listChiTieu.size(); j++) {
                ChiTieu chiTieu = listChiTieu.get(j);
                // Thống kê theo tháng và năm
                if (chiTieu.getDate().getMonth() == dateToday.getMonth()
                        && chiTieu.getDate().getYear() == dateToday.getYear()
                        && chiTieu.getType() == 2
                        && chiTieu.getCategory() == danhMuc.getId()) {
                    try {
                        sum += Double.parseDouble(chiTieu.getMoney());
                    } catch (Exception e) { e.printStackTrace(); }
                }
            }
            if (sum > 0) {
                giaTriChiTieu.add(new BarEntry(k, (float) sum));
                nhanChiTieu.add(danhMuc.getTenDanhMuc());
                k++;
            }
        }

        BarDataSet barDataSetChiTieu = new BarDataSet(giaTriChiTieu, null);
        barDataSetChiTieu.setColors(ColorTemplate.MATERIAL_COLORS);
        barDataSetChiTieu.setValueTextColor(Color.BLACK);
        bcChiTieu.getDescription().setEnabled(false);
        bcChiTieu.getAxisRight().setEnabled(false);
        bcChiTieu.getAxisLeft().setEnabled(false);
        bcChiTieu.getAxisLeft().setAxisMinValue(0f);
        bcChiTieu.getLegend().setEnabled(false);
        bcChiTieu.getXAxis().setDrawGridLines(false);
        bcChiTieu.animateY(500);
        XAxis xAxis = bcChiTieu.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.BLACK);
        ValueFormatter formatter = new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value >= 0 && value < nhanChiTieu.size()) {
                    return nhanChiTieu.get((int) value);
                }
                return "";
            }
        };
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(formatter);
        bcChiTieu.setDrawGridBackground(false);
        bcChiTieu.setDrawBarShadow(false);
        BarData barDataChiTieu = new BarData(barDataSetChiTieu);
        barDataChiTieu.setBarWidth(0.9f);
        bcChiTieu.setData(barDataChiTieu);
        bcChiTieu.invalidate();
    }

    //Định dạng số tiền
    public String numberFormat(String string) {
        try {
            if (string == null || string.isEmpty()) return "0";
            Double number = Double.parseDouble(string);
            DecimalFormat formatter = (DecimalFormat) NumberFormat.getInstance(Locale.US);
            formatter.applyPattern("#,###,###,##0.##");
            return formatter.format(number);
        } catch (Exception e) {
            return string;
        }
    }
}
