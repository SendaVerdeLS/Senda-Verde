package com.jalgoz.sendaverde.adapters;

import android.content.Context;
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
import com.squareup.picasso.Picasso;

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
        String password = adminList.get(position).getPass();
        String name = adminList.get(position).getName();
        String lastName = adminList.get(position).getLastName();
        String phone = String.valueOf(adminList.get(position).getPhone());
        String role = adminList.get(position).getRole();
        String date = adminList.get(position).getDate();

        String fullName = name + " " + lastName;

        // Llenamos los datos en el recyclerView
        holder.tvItemFullName.setText(fullName);
        holder.tvItemEmail.setText(email);
        holder.tvItemPhone.setText(phone);

        try {
            Picasso.get().load(image).placeholder(R.drawable.user).into(holder.ivItemAdmin);
        } catch (Exception e) {
            Picasso.get().load(R.drawable.user).into(holder.ivItemAdmin);
        }
        
        holder.itemView.setOnClickListener(view -> {
            Toast.makeText(context, "Click", Toast.LENGTH_SHORT).show();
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
