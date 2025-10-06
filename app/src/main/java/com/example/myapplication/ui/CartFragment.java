package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.CartAdapter;
import com.example.myapplication.dao.CartDAO;
import com.example.myapplication.model.CartItem;

import java.util.List;

public class CartFragment extends Fragment {

    private RecyclerView rvCart;
    private TextView tvTotalPrice;
    private Button btnCheckout;

    private LinearLayout layoutEmpty;
    private LinearLayout layoutCart;

    private CartDAO cartDAO;
    private List<CartItem> cartList;
    private CartAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        rvCart = view.findViewById(R.id.rvCart);
        tvTotalPrice = view.findViewById(R.id.tvTotalPrice);
        btnCheckout = view.findViewById(R.id.btnCheckout);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        layoutCart = view.findViewById(R.id.layoutCart);

        cartDAO = new CartDAO(getContext());
        cartList = cartDAO.getAllItems();

        ImageButton btnBack = view.findViewById(R.id.btnBackCart);
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                getActivity().finish();
            }
        });

        // ✅ Khởi tạo adapter với click vào item
        adapter = new CartAdapter(
                getContext(),
                cartList,
                new CartAdapter.OnItemChangeListener() {
                    @Override
                    public void onQuantityChanged(CartItem item, int newQty) {
                        cartDAO.updateQuantity(item.getBookId(), newQty);
                        item.setQuantity(newQty);
                        adapter.notifyDataSetChanged();
                        updateTotal();
                        checkEmpty();
                    }

                    @Override
                    public void onDelete(CartItem item) {
                        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                                .setTitle("Xác nhận xóa")
                                .setMessage("Bạn có chắc muốn xóa sản phẩm này khỏi giỏ hàng không?")
                                .setPositiveButton("Có", (dialog, which) -> {
                                    cartDAO.deleteItem(item.getId());
                                    cartList.remove(item);
                                    adapter.notifyDataSetChanged();
                                    updateTotal();
                                    checkEmpty();
                                })
                                .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                                .show();
                    }

                    @Override
                    public void onItemSelectedChanged(CartItem item, boolean isSelected) {
                        cartDAO.updateSelected(item.getBookId(), isSelected);
                        item.setSelected(isSelected);
                        updateTotal();
                    }
                },
                item -> { // ✅ click vào sản phẩm
                    Intent intent = new Intent(getContext(), BookDetailActivity.class);
                    intent.putExtra("bookId", item.getBookId());
                    startActivity(intent);
                }
        );

        rvCart.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCart.setAdapter(adapter);

        btnCheckout.setOnClickListener(v -> {
            List<CartItem> selectedItems = cartDAO.getSelectedItems();
            if (selectedItems.isEmpty()) {
                Toast.makeText(getContext(), "Bạn chưa chọn sản phẩm nào!", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(getContext(), CheckoutActivity.class);
            startActivity(intent);
        });

        checkEmpty();
        updateTotal();

        return view;
    }

    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartList) {
            if (item.isSelected()) {
                total += item.getPrice() * item.getQuantity();
            }
        }
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
        tvTotalPrice.setText("Tổng: " + df.format(total) + " đ");
    }

    private void checkEmpty() {
        if (cartList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            layoutCart.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            layoutCart.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        cartList.clear();
        cartList.addAll(cartDAO.getAllItems());
        adapter.notifyDataSetChanged();
        updateTotal();
        checkEmpty();
    }
}
