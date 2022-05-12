package com.jalgoz.sendaverde.ui.admin.listadmin;

import android.content.Context;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;
import com.jalgoz.sendaverde.R;
import com.squareup.picasso.Picasso;

public class ViewHolderAdmin extends RecyclerView.ViewHolder {

    private View view;
    private ViewHolderAdmin.ClickListener clickListener;

    public interface ClickListener {
        void onItemClick(View view, int position); // Cuando presiona el ítem
        void onItemLongClick(View view, int position); // Cuando presiona por lago tiempo el ítem
    }

    // Método para presionar o mantener presionado un ítem
    public void setOnClickListener(ViewHolderAdmin.ClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public ViewHolderAdmin(@NonNull View recyclerView) {
        super(recyclerView);
        view = recyclerView;
        recyclerView.setOnClickListener(view -> clickListener.onItemClick(view, getBindingAdapterPosition()));
        recyclerView.setOnLongClickListener(view -> {
            clickListener.onItemLongClick(view, getBindingAdapterPosition());
            return true;
        });
    }

    public void setAdmins (Context context, String name, String lastName, String email, int phone, String imageUrl) {
        ShapeableImageView ivItemAdmin;
        TextView tvItemFullname;
        TextView tvItemEmail;
        TextView tvItemPhone;

        ivItemAdmin = view.findViewById(R.id.iv_item_admin);
        tvItemFullname = view.findViewById(R.id.tv_item_fullname);
        tvItemEmail = view.findViewById(R.id.tv_item_email);
        tvItemPhone = view.findViewById(R.id.tv_item_phone);

        String fullName = name + " " + lastName;

        tvItemFullname.setText(fullName);
        tvItemEmail.setText(email);

        if (phone == 0) {
            tvItemPhone.setText(R.string.without_phone);
        } else {
            tvItemPhone.setText(String.valueOf(phone));
        }

        assert imageUrl != null;

        try {
            // Si la imagen fue cargada exitosamente
            if (!imageUrl.isEmpty()) {
                Picasso.get().load(imageUrl).into(ivItemAdmin);
            }
        } catch (Exception e) {
            // Si la imagen no puedo cargar exitosamente

            Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
