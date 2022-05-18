package com.jalgoz.sendaverde.ui.admin.listadmin;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.ActivityAdminDetailBinding;
import com.jalgoz.sendaverde.utils.Constants;
import com.squareup.picasso.Picasso;

public class AdminDetailActivity extends AppCompatActivity {

    private ActivityAdminDetailBinding binding;
    private FirebaseUser user;
    private TextView tvUID;
    private String UID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityAdminDetailBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();

        setContentView(view);

        init();
    }

    private void init() {
        TextView tvEmail, tvName, tvLastName, tvPhone, tvRole, tvDate;
        ShapeableImageView ivAdmin;

        tvEmail = binding.tvEmail;
        tvName = binding.tvName;
        tvLastName = binding.tvLastName;
        tvPhone = binding.tvPhone;
        tvRole = binding.tvRole;
        tvDate = binding.tvDate;
        tvUID = binding.tvUID;
        ivAdmin = binding.ivAdmin;

        FirebaseAuth auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        ActionBar actionBar = getSupportActionBar();
        assert actionBar != null;
        actionBar.setTitle(R.string.info_admin);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setDisplayHomeAsUpEnabled(true);

        Intent intent = getIntent();

        String image, email, name, lastName, role, phone, date;

        if (intent != null) {
            image = intent.getStringExtra(Constants.ADMIN_PHOTO);
            email = intent.getStringExtra(Constants.ADMIN_EMAIL);
            name = intent.getStringExtra(Constants.ADMIN_NAME);
            lastName = intent.getStringExtra(Constants.ADMIN_LAST_NAME);
            role = intent.getStringExtra(Constants.ADMIN_ROLE);
            phone = intent.getStringExtra(Constants.ADMIN_PHONE);
            date = intent.getStringExtra(Constants.ADMIN_DATE_CREATION);
            UID = intent.getStringExtra(Constants.ADMIN_UID);

            authorization();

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

    private void authorization() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference(Constants.DATABASE_ADMIN);

        databaseReference.child(user.getUid()).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int level = Integer.parseInt(snapshot.child(Constants.ADMIN_LEVEL).getValue().toString());

                    if (level == Constants.SUPER_ADMIN) {
                        tvUID.setVisibility(View.VISIBLE);
                        tvUID.setText(UID);
                    } else {
                        tvUID.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
    }
}