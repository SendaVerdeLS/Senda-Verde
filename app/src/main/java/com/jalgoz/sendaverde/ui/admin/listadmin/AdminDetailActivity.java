package com.jalgoz.sendaverde.ui.admin.listadmin;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.imageview.ShapeableImageView;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.ActivityAdminDetailBinding;
import com.jalgoz.sendaverde.utils.Constants;
import com.squareup.picasso.Picasso;

public class AdminDetailActivity extends AppCompatActivity {

    private ActivityAdminDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityAdminDetailBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();

        setContentView(view);

        init();
    }

    private void init() {
        TextView tvEmail, tvName, tvLastName, tvPhone, tvRole, tvDate, tvUID;
        ShapeableImageView ivAdmin;

        tvEmail = binding.tvEmail;
        tvName = binding.tvName;
        tvLastName = binding.tvLastName;
        tvPhone = binding.tvPhone;
        tvRole = binding.tvRole;
        tvDate = binding.tvDate;
        tvUID = binding.tvUID;
        ivAdmin = binding.ivAdmin;

        ActionBar actionBar = getSupportActionBar();
        assert actionBar != null;
        actionBar.setTitle(R.string.info_admin);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        Intent intent = getIntent();

        String image, email, name, lastName, role, phone, date, UID;
        int level;

        if (intent != null) {
            image = intent.getStringExtra("image");
            email = intent.getStringExtra("email");
            name = intent.getStringExtra("name");
            lastName = intent.getStringExtra("lastName");
            role = intent.getStringExtra("role");
            phone = intent.getStringExtra("phone");
            date = intent.getStringExtra("date");
            level = intent.getIntExtra("level", Constants.ADMIN);

            if (level == Constants.SUPER_ADMIN) {
                UID = intent.getStringExtra("UID");
                tvUID.setVisibility(View.VISIBLE);
                tvUID.setText(UID);
            } else {
                tvUID.setVisibility(View.GONE);
            }

            tvName.setText(name);
            tvLastName.setText(lastName);
            tvEmail.setText(email);

            if (!phone.equals("0")) {
                tvPhone.setText(phone);
            } else {
                tvPhone.setText(R.string.dont_have);
            }

            if (!role.isEmpty()) {
                tvRole.setText(role);
            } else {
                tvRole.setText(R.string.dont_have);
            }

            tvDate.setText(date);

            try {
                Picasso.get().load(image).placeholder(R.drawable.user).centerCrop().fit().into(ivAdmin);
            } catch (Exception e) {
                Picasso.get().load(R.drawable.user).into(ivAdmin);
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
    }
}