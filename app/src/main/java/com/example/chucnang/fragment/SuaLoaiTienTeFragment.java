package com.example.chucnang.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.example.chucnang.R;
import com.example.chucnang.database.AppViewModel;
import com.example.chucnang.model.LoaiTienTe;

import java.util.ArrayList;
import java.util.List;

import es.dmoral.toasty.Toasty;

public class SuaLoaiTienTeFragment extends BottomSheetDialogFragment implements View.OnClickListener {
    public static final String TAG = "LoaiTienTe";
    private AppViewModel appViewModel;
    private Spinner spnLoaiTienTe;
    private Button btnHuyBo, btnHoanThanh;
    private List<String> listTienTe;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setCancelable(false);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sualoaitiente, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        appViewModel = new ViewModelProvider(this).get(AppViewModel.class);
        spnLoaiTienTe = view.findViewById(R.id.spnLoaiTienTe);

        listTienTe = new ArrayList<>();
        listTienTe.add("VNĐ");
        listTienTe.add("EUR");
        listTienTe.add("$");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, listTienTe);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnLoaiTienTe.setAdapter(adapter);

        if (appViewModel.loaiTienTe() != null) {
            String currentName = appViewModel.loaiTienTe().getName();
            int position = listTienTe.indexOf(currentName);
            if (position >= 0) {
                spnLoaiTienTe.setSelection(position);
            }
        }

        btnHuyBo = view.findViewById(R.id.btnHuyBo);
        btnHuyBo.setOnClickListener(this);
        btnHoanThanh = view.findViewById(R.id.btnHoanThanh);
        btnHoanThanh.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.btnHuyBo:
                dismiss();
                break;
            case R.id.btnHoanThanh:
                xuLySuaLoaiTienTe();
                break;
        }
    }

    private void xuLySuaLoaiTienTe() {
        String newCurrency = spnLoaiTienTe.getSelectedItem().toString();
        LoaiTienTe currentLoaiTienTe = appViewModel.loaiTienTe();

        if (currentLoaiTienTe != null) {
            String oldCurrency = currentLoaiTienTe.getName();
            if (!newCurrency.equals(oldCurrency)) {
                // Thực hiện chuyển đổi giá trị tiền tệ trong database
                appViewModel.chuyenDoiTienTe(oldCurrency, newCurrency);
                
                // Cập nhật loại tiền tệ mới
                currentLoaiTienTe.setName(newCurrency);
                appViewModel.capNhatLoaiTienTe(currentLoaiTienTe);
            }
        } else {
            LoaiTienTe loaiTienTe = new LoaiTienTe(newCurrency);
            appViewModel.themLoaiTienTe(loaiTienTe);
        }
        Toasty.success(getContext(), "Cập nhật thành công!", Toasty.LENGTH_SHORT, true).show();
        dismiss();
    }

    public static SuaLoaiTienTeFragment newInstance() {
        return new SuaLoaiTienTeFragment();
    }

}
