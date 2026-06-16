package com.example.chucnang.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.example.chucnang.R;
import com.example.chucnang.adapter.HinhDanhMucAdapter;
import com.example.chucnang.database.AppViewModel;
import com.example.chucnang.model.ViTien;

import net.cachapa.expandablelayout.ExpandableLayout;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import es.dmoral.toasty.Toasty;

public class ThemViTienFragment extends BottomSheetDialogFragment implements View.OnClickListener {
    public static final String TAG = "ViTien";
    private AppViewModel appViewModel;
    private ImageView imgChonHinh;
    private ExpandableLayout expanHinhViTien;
    private RecyclerView rvHinhViTien;
    private List<String> listHinh;
    private HinhDanhMucAdapter hinhDanhMucAdapter;
    private MaterialButton btnHuyBo, btnHoanThanh;
    private TextView txtThemViTien;
    private TextInputEditText txtTenViTien;
    private TextInputEditText txtSoTien;
    private TextView txtLoaiTienTe;
    private String hinhViTien;
    private String tenViTien;
    private String soTien;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setCancelable(false);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_themvitien, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        appViewModel = new ViewModelProvider(this).get(AppViewModel.class);
        txtThemViTien = view.findViewById(R.id.txtThemViTien);
        //Chọn hình ví tiền
        imgChonHinh = view.findViewById(R.id.imgChonHinh);
        imgChonHinh.setOnClickListener(this);
        expanHinhViTien = view.findViewById(R.id.expanHinhViTien);
        rvHinhViTien = view.findViewById(R.id.rvHinhViTien);
        rvHinhViTien.setLayoutManager(new GridLayoutManager(getContext(), 5));
        listHinh = Arrays.asList(getResources().getStringArray(R.array.img_wallet));
        hinhDanhMucAdapter = new HinhDanhMucAdapter(getContext(), listHinh);
        rvHinhViTien.setAdapter(hinhDanhMucAdapter);
        hinhDanhMucAdapter.setOnItemClickListener(new HinhDanhMucAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(String name) {
                imgChonHinh.setImageResource(getIdHinh(name));
                hinhViTien = name;
            }
        });
        txtTenViTien = view.findViewById(R.id.txtTenViTien);
        txtSoTien = view.findViewById(R.id.txtSoTien);
        txtSoTien.addTextChangedListener(onTextChangedListener());
        //Hiển thị loại tiền tệ
        txtLoaiTienTe = view.findViewById(R.id.txtLoaiTienTe);
        if (appViewModel.loaiTienTe() != null) {
            txtLoaiTienTe.setText(appViewModel.loaiTienTe().getName());
        }

        btnHuyBo = view.findViewById(R.id.btnHuyBo);
        btnHuyBo.setOnClickListener(this);
        btnHoanThanh = view.findViewById(R.id.btnHoanThanh);
        btnHoanThanh.setOnClickListener(this);

        //Hiển thị cập nhật ví tiền
        if (getArguments() != null) {
            hinhViTien = getArguments().getString("img");
            imgChonHinh.setImageResource(getIdHinh(getArguments().getString("img")));
            tenViTien = getArguments().getString("name");
            txtTenViTien.setText(tenViTien);
            soTien = getArguments().getString("money");
            txtSoTien.setText(numberFormat(soTien));
            txtThemViTien.setText("Cập nhật ví tiền");
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.imgChonHinh:
                expanHinhViTien.toggle();
                break;
            case R.id.btnHuyBo:
                dismiss();
                break;
            case R.id.btnHoanThanh:
                xuLyThemViTien();
                break;
        }
    }

    private void xuLyThemViTien() {
        tenViTien = txtTenViTien.getText().toString().trim();
        soTien = txtSoTien.getText().toString().replace(",","");
        if (TextUtils.isEmpty(tenViTien)) {
            Toasty.error(getContext(), "Tên ví tiền không được để trống!", Toasty.LENGTH_SHORT, true).show();
            return;
        }
        if (TextUtils.isEmpty(soTien)) {
            Toasty.error(getContext(), "Bạn chưa nhập số tiền ban đầu!", Toasty.LENGTH_SHORT, true).show();
            return;
        }
        if (TextUtils.isEmpty(hinhViTien)) {
            hinhViTien = "wallet_cash";
        }
        if (!isNumeric(soTien)){
            Toasty.error(getContext(),"Số tiền không hợp lệ!",Toasty.LENGTH_SHORT,true).show();
            return;
        }
        
        // Lưu số tiền dưới dạng chuỗi chuẩn (không có dấu phẩy)
        if (getArguments() == null) {
            ViTien viTien = new ViTien(hinhViTien, tenViTien, soTien);
            appViewModel.themViTien(viTien);
            Toasty.success(getContext(), "Thêm ví tiền thành công", Toasty.LENGTH_SHORT, true).show();
        } else {
            ViTien viTien = new ViTien(getArguments().getInt("id"), hinhViTien, tenViTien, soTien);
            appViewModel.capNhatViTien(viTien);
            Toasty.success(getContext(), "Cập nhật ví tiền thành công", Toasty.LENGTH_SHORT, true).show();
        }
        dismiss();
    }

    public static ThemViTienFragment newInstance(ViTien viTien) {
        ThemViTienFragment dialog = new ThemViTienFragment();
        Bundle args = new Bundle();
        args.putInt("id", viTien.getId());
        args.putString("name", viTien.getName());
        args.putString("img", viTien.getImg());
        args.putString("money", viTien.getMoney());
        dialog.setArguments(args);
        return dialog;
    }

    public static ThemViTienFragment newInstance() {
        return new ThemViTienFragment();
    }


    private int getIdHinh(String name) {
        int drawableResourceId = getContext().getResources().getIdentifier(name, "drawable", getContext().getPackageName());
        return drawableResourceId;
    }

    public static boolean isNumeric(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch(NumberFormatException e){
            return false;
        }
    }

    private String numberFormat(String string) {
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

    private TextWatcher onTextChangedListener() {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                txtSoTien.removeTextChangedListener(this);
                try {
                    String originalString = s.toString();
                    if (originalString.isEmpty()) {
                        txtSoTien.addTextChangedListener(this);
                        return;
                    }
                    
                    String cleanString = originalString.replaceAll(",", "");
                    if (cleanString.equals(".") || cleanString.isEmpty()) {
                        txtSoTien.addTextChangedListener(this);
                        return;
                    }
                    
                    Double val = Double.parseDouble(cleanString);
                    DecimalFormat formatter = (DecimalFormat) NumberFormat.getInstance(Locale.US);
                    
                    if (cleanString.contains(".")) {
                        int decimalIndex = cleanString.indexOf(".");
                        int decimalPlaces = cleanString.length() - decimalIndex - 1;
                        StringBuilder pattern = new StringBuilder("#,###,###,##0.");
                        for (int i = 0; i < decimalPlaces; i++) {
                            pattern.append("0");
                        }
                        formatter.applyPattern(pattern.toString());
                    } else {
                        formatter.applyPattern("#,###,###,##0.##");
                    }
                    
                    String formattedString = formatter.format(val);
                    if (originalString.endsWith(".") && !formattedString.contains(".")) {
                        formattedString = formattedString + ".";
                    }

                    txtSoTien.setText(formattedString);
                    txtSoTien.setSelection(txtSoTien.getText().length());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                txtSoTien.addTextChangedListener(this);
            }
        };
    }
}
