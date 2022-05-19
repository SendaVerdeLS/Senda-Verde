package com.jalgoz.sendaverde.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.models.Admin;
import com.jalgoz.sendaverde.ui.admin.listadmin.AdminDetailActivity;
import com.jalgoz.sendaverde.utils.Constants;
import com.squareup.picasso.Picasso;

import java.util.List;

public class AdapterAdmin extends RecyclerView.Adapter<AdapterAdmin.MyHolder> {

    private final Context context;
    private final List<Admin> adminList;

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
        // Obtenemos la datos del item especifico
        String photo = adminList.get(position).getFoto();
        String email = adminList.get(position).getEmail();
        String name = adminList.get(position).getNombre();
        String lastName = adminList.get(position).getApellido();
        String phone = String.valueOf(adminList.get(position).getCelular());
        String role = adminList.get(position).getRol();
        String date = adminList.get(position).getFechaCreacion();
        int level = adminList.get(position).getNivel();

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
            Picasso.get().load(photo).placeholder(R.drawable.user).centerCrop().fit().into(holder.ivItemAdmin);
        } catch (Exception e) {
            Picasso.get().load(R.drawable.user).into(holder.ivItemAdmin);
        }
        
        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context.getApplicationContext(), AdminDetailActivity.class);

            // Pasamos los datos del admin seleccinados a la actividad detalleAdmin
            intent.putExtra(Constants.ADMIN_PHOTO, photo);
            intent.putExtra(Constants.ADMIN_EMAIL, email);
            intent.putExtra(Constants.ADMIN_NAME, name);
            intent.putExtra(Constants.ADMIN_LAST_NAME, lastName);
            intent.putExtra(Constants.ADMIN_PHONE, phone);
            intent.putExtra(Constants.ADMIN_ROLE, role);
            intent.putExtra(Constants.ADMIN_DATE_CREATION, date);
            intent.putExtra(Constants.ADMIN_LEVEL, level);

            String UID = adminList.get(position).getUID();
            intent.putExtra(Constants.ADMIN_UID, UID);

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return adminList.size();
    }

    // Conexión a los item
    public static class MyHolder extends RecyclerView.ViewHolder {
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
