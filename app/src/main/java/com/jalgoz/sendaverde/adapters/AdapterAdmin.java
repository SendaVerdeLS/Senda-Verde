package com.jalgoz.sendaverde.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.imageview.ShapeableImageView;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.models.Admin;
import com.jalgoz.sendaverde.ui.admin.listadmin.AdminDetailActivity;
import com.jalgoz.sendaverde.utils.Constants;
import com.squareup.picasso.Picasso;

import java.io.Console;
import java.util.List;

public class AdapterAdmin extends RecyclerView.Adapter<AdapterAdmin.MyHolder> {

    private Context context;
    private List<Admin> adminList;

    public AdapterAdmin(Context context, List<Admin> adminList) {
        this.context = context;
        this.adminList = adminList;
    }

    // Se infla y conecta al item con el MyHolder
    @NonNull
    @Override
    public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Aqui inflamos el item_admin.xml
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin, parent, false);

        // Retornamos la vista del item correctamente enlazada
        return new MyHolder(view);
    }

    // Obtenemos los datso del modelo y los setteamos
    @Override
    public void onBindViewHolder(@NonNull MyHolder holder, int position) {

        String image = adminList.get(position).getPhoto();
        String email = adminList.get(position).getEmail();
        String name = adminList.get(position).getName();
        String lastName = adminList.get(position).getLastName();
        String phone = String.valueOf(adminList.get(position).getPhone());
        String role = adminList.get(position).getRole();
        String date = adminList.get(position).getDate();
        int level = adminList.get(position).getLevel();

        String fullName = name + " " + lastName;

        // Llenamos los datos en el recyclerView
        holder.tvItemFullName.setText(fullName);
        holder.tvItemEmail.setText(email);

        if (!phone.equals("0")) {
            holder.tvItemPhone.setText(phone);
        } else {
            holder.tvItemPhone.setText(R.string.dont_have);
        }

        try {
            // Si se borra el fit() y se mantiene el centerCrop no aparecen las imagenes
            Picasso.get().load(image).placeholder(R.drawable.user).centerCrop().fit().into(holder.ivItemAdmin);
        } catch (Exception e) {
            Picasso.get().load(R.drawable.user).into(holder.ivItemAdmin);
        }
        
        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, AdminDetailActivity.class);

            // Pasamos los datos del admin seleccinados a la actividad detalleAdmin
            intent.putExtra("image", image);
            intent.putExtra("email", email);
            intent.putExtra("name", name);
            intent.putExtra("lastName", lastName);
            intent.putExtra("phone", phone);
            intent.putExtra("role", role);
            intent.putExtra("date", date);
            intent.putExtra("level", level);

            // Solo los super admin podran ver el UID
            if (level == Constants.SUPER_ADMIN) {
                String UID = adminList.get(position).getUID();
                intent.putExtra("UID", UID);
            }

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return adminList.size();
    }

    // Conexión a los item
    public class MyHolder extends RecyclerView.ViewHolder {

        // Declaramos las vistas
        ShapeableImageView ivItemAdmin;
        TextView tvItemFullName, tvItemEmail, tvItemPhone;

        // Conectamos el adaptador con el item_admin.xml
        public MyHolder(@NonNull View itemView) {
            super(itemView);

            ivItemAdmin = itemView.findViewById(R.id.iv_item_admin);
            tvItemFullName = itemView.findViewById(R.id.tv_item_fullname);
            tvItemEmail = itemView.findViewById(R.id.tv_item_email);
            tvItemPhone = itemView.findViewById(R.id.tv_item_phone);
        }
    }
}
