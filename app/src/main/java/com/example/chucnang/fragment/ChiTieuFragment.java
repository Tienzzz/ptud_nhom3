package com.example.chucnang.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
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

import com.example.chucnang.R;
import com.example.chucnang.activity.SuaChiTieuActivity;
import com.example.chucnang.adapter.ChiTieuAdapter;
import com.example.chucnang.database.AppViewModel;
import com.example.chucnang.model.ChiTieu;
import com.example.chucnang.model.DanhMuc;
import com.example.chucnang.model.LoaiTienTe;

import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChiTieuFragment extends Fragment {
    private View view;
    private AppViewModel appViewModel;
    private TextView txtChuaCoGiaoDich;
    //Recycler View Thu Chi
    private RecyclerView rvChiTieu;
    private ChiTieuAdapter chiTieuAdapter;
    private List<ChiTieu> chiTieus;
    private List<DanhMuc> danhMucs;
    private LiveData<List<ChiTieu>> chiTieuLiveData;
    private LiveData<List<DanhMuc>> danhMucLiveData;
    private Date date;

    //Thống kê
    private TextView txtTongThuTrongNgay;
    private TextView txtTongChiTrongNgay;
    private TextView txtHieuThuChi;
    private LiveData<LoaiTienTe> loaiTienTeLiveData;
    private String loaiTienTe;
    private double tongThu;
    private double tongChi;

    @Nullable
    @org.jetbrains.annotations.Nullable
    @Override
    public View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_chitieu, container, false);

        buttonScrollToTop();

        appViewModel = new ViewModelProvider(this).get(AppViewModel.class);

        txtChuaCoGiaoDich = view.findViewById(R.id.txtChuaCoGiaoDich);
        //Recycler View Thu Chi
        rvChiTieu = view.findViewById(R.id.rvChiTieu);
        chiTieuAdapter = new ChiTieuAdapter(getContext());
        chiTieuAdapter.setOnItemClickListener(new ChiTieuAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(ChiTieu chiTieu) {
                Intent intent = new Intent(getActivity(), SuaChiTieuActivity.class);
                intent.putExtra("chiTieuID", chiTieu.getId());
                startActivity(intent);
            }
        });
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        rvChiTieu.setLayoutManager(linearLayoutManager);
        rvChiTieu.setAdapter(chiTieuAdapter);

        chiTieus = appViewModel.xuatChiTieu();
        danhMucs = appViewModel.xuatDanhMuc();
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        date = new Date(year - 1900, month, day);

        //Thống kê
        txtTongThuTrongNgay = view.findViewById(R.id.txtTongThuTrongNgay);
        txtTongChiTrongNgay = view.findViewById(R.id.txtTongChiTrongNgay);
        txtHieuThuChi = view.findViewById(R.id.txtHieuThuChi);
        LoaiTienTe ltt = appViewModel.loaiTienTe();
        loaiTienTe = (ltt != null) ? ltt.getName() : "VNĐ";
        xuLyThongKeSoLieuThuChi();

        //LiveData
        //Chi Tiêu Full
        chiTieuLiveData = appViewModel.tatCaChiTieu();
        chiTieuLiveData.observe(getViewLifecycleOwner(), new Observer<List<ChiTieu>>() {
            @Override
            public void onChanged(List<ChiTieu> chiTieuList) {
                List<ChiTieu> chiTieuThangNay = new ArrayList<>();
                for (int i = 0; i < chiTieuList.size(); i++) {
                    ChiTieu chiTieu = chiTieuList.get(i);
                    Date itemDate = chiTieu.getDate();
                    // Lọc theo tháng và năm
                    if (itemDate != null && itemDate.getMonth() == date.getMonth() && 
                        itemDate.getYear() == date.getYear()){
                        chiTieuThangNay.add(chiTieu);
                    }
                }
                chiTieuAdapter.submitList(chiTieuThangNay);
                chiTieus = chiTieuList;
                if (chiTieuThangNay.size() > 0) {
                    txtChuaCoGiaoDich.setVisibility(View.GONE);
                } else {
                    txtChuaCoGiaoDich.setVisibility(View.VISIBLE);
                }
                xuLyThongKeSoLieuThuChi();
            }
        });
        //Danh Mục
        danhMucLiveData = appViewModel.tatCaDanhMuc();
        danhMucLiveData.observe(getViewLifecycleOwner(), new Observer<List<DanhMuc>>() {
            @Override
            public void onChanged(List<DanhMuc> danhMucList) {
                danhMucs = danhMucList;
            }
        });
        //Loại tiền tệ
        loaiTienTeLiveData = appViewModel.xuatLoaiTienTe();
        loaiTienTeLiveData.observe(getViewLifecycleOwner(), new Observer<LoaiTienTe>() {
            @Override
            public void onChanged(LoaiTienTe tienTe) {
                if (tienTe != null) {
                    loaiTienTe = tienTe.getName();
                    xuLyThongKeSoLieuThuChi();
                }
            }
        });

        return view;
    }

    private void xuLyThongKeSoLieuThuChi() {
        tongChi = 0;
        tongThu = 0;
        if (chiTieus != null) {
            for (int i = 0; i < chiTieus.size(); i++) {
                ChiTieu chiTieu = chiTieus.get(i);
                Date itemDate = chiTieu.getDate();
                // Thống kê tổng trong tháng
                boolean isSameMonth = itemDate != null && 
                                     itemDate.getMonth() == date.getMonth() && 
                                     itemDate.getYear() == date.getYear();
                if (isSameMonth) {
                    try {
                        if (chiTieu.getType() == 2) {
                            tongChi += Double.parseDouble(chiTieu.getMoney());
                        } else if (chiTieu.getType() == 1) {
                            tongThu += Double.parseDouble(chiTieu.getMoney());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        txtTongChiTrongNgay.setText(numberFormat(String.valueOf(tongChi)));
        txtTongThuTrongNgay.setText(numberFormat(String.valueOf(tongThu)));
        txtHieuThuChi.setText(numberFormat(String.valueOf(tongThu - tongChi)) + " " + (loaiTienTe != null ? loaiTienTe : ""));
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

    //Nút cuộn lên đầu trang
    private void buttonScrollToTop() {
        ImageButton btnScrollToTopChiTieu = view.findViewById(R.id.btnScrollToTopChiTieu);
        ScrollView scrollView = view.findViewById(R.id.scrollView);
        btnScrollToTopChiTieu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scrollView.post(new Runnable() {
                    @Override
                    public void run() {
                        scrollView.smoothScrollTo(0, 0);
                    }
                });
            }
        });
        scrollView.getViewTreeObserver().addOnScrollChangedListener(new ViewTreeObserver.OnScrollChangedListener() {
            @Override
            public void onScrollChanged() {
                int scrollY = scrollView.getScrollY();
                if (scrollY > 500) {
                    btnScrollToTopChiTieu.setVisibility(View.VISIBLE);
                } else {
                    btnScrollToTopChiTieu.setVisibility(View.GONE);
                }
            }
        });
    }
}
