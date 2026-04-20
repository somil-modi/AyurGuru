package com.mi.ayurguru;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class CartActivity extends AppCompatActivity {

    LinearLayout cartItemsContainer;
    TextView txtSubtotal, txtHandling, txtTax, txtGrandTotal;
    EditText edtAddress;
    Button btnFinalOrder;

    final int HANDLING_FEE = 20;
    final double TAX_RATE = 0.05;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartItemsContainer = findViewById(R.id.cartItemsContainer);
        txtSubtotal = findViewById(R.id.txtSubtotal);
        txtHandling = findViewById(R.id.txtHandling);
        txtTax = findViewById(R.id.txtTax);
        txtGrandTotal = findViewById(R.id.txtGrandTotal);
        edtAddress = findViewById(R.id.edtAddress);
        btnFinalOrder = findViewById(R.id.btnFinalOrder);

        displayCartItems();
        calculateBill();

        btnFinalOrder.setOnClickListener(v -> {
            String address = edtAddress.getText().toString().trim();

            if (TextUtils.isEmpty(address)) {
                edtAddress.setError("Address is required!");
                edtAddress.requestFocus();
            } else if (address.length() < 10) {
                edtAddress.setError("Please provide a valid, full address.");
            } else {
                placeOrder(address);
            }
        });
    }

    private void displayCartItems() {
        cartItemsContainer.removeAllViews();
        if (CartManager.cartItems.isEmpty()) {
            TextView emptyView = new TextView(this);
            emptyView.setText("No items in cart");
            cartItemsContainer.addView(emptyView);
            return;
        }

        for (CartManager.CartItem item : CartManager.cartItems) {
            TextView itemRow = new TextView(this);
            String displayText = item.name + "\n" +
                    "Qty: " + item.quantity + " | Price: ₹" + (item.price * item.quantity);
            itemRow.setText(displayText);
            itemRow.setTextSize(16);
            itemRow.setPadding(0, 0, 0, 16);
            itemRow.setTextColor(getResources().getColor(android.R.color.black));
            cartItemsContainer.addView(itemRow);
        }
    }

    private void calculateBill() {
        int subtotal = CartManager.getSubtotal();
        int tax = (int) (subtotal * TAX_RATE);
        int total = subtotal + tax + HANDLING_FEE;
        if(subtotal == 0) total = 0;

        txtSubtotal.setText("₹" + subtotal);
        txtHandling.setText("₹" + (subtotal > 0 ? HANDLING_FEE : 0));
        txtTax.setText("₹" + tax);
        txtGrandTotal.setText("₹" + total);
    }

    private void placeOrder(String address) {
        String totalAmount = txtGrandTotal.getText().toString();
        Intent intent = new Intent(CartActivity.this, OrderStatusActivity.class);
        intent.putExtra("ADDRESS", address);
        intent.putExtra("AMOUNT", totalAmount);
        startActivity(intent);

        CartManager.clearCart();
        finish();
    }
}