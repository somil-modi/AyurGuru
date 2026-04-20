package com.mi.ayurguru;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class Shopping extends Fragment {

    TextView txtTotalBill;
    Button btnGoToCart;
    Button btnAddTulsi, btnAddNeem;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_shopping, container, false);

        txtTotalBill = view.findViewById(R.id.txtTotalBill);
        btnGoToCart = view.findViewById(R.id.btnGoToCart);
        btnAddTulsi = view.findViewById(R.id.btnAddTulsi);
        btnAddNeem = view.findViewById(R.id.btnAddNeem);

        // Tulsi
        btnAddTulsi.setOnClickListener(v -> {
            CartManager.addItem("Tulsi (Holy Basil)", 49);
            Toast.makeText(getActivity(), "Added Tulsi", Toast.LENGTH_SHORT).show();
            updateBottomBar();
        });

        // Neem
        btnAddNeem.setOnClickListener(v -> {
            CartManager.addItem("Neem Plant", 80);
            Toast.makeText(getActivity(), "Added Neem", Toast.LENGTH_SHORT).show();
            updateBottomBar();
        });

        // Go to Cart
        btnGoToCart.setOnClickListener(v -> {
            if (CartManager.cartItems.size() > 0) {
                Intent intent = new Intent(getActivity(), CartActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(getActivity(), "Cart is empty!", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateBottomBar();
    }

    private void updateBottomBar() {
        int count = CartManager.getTotalItemsCount();
        if(count == 0) {
            txtTotalBill.setText("Empty Cart");
        } else {
            txtTotalBill.setText(count + " items in cart");
        }
    }
}