package com.jalgoz.sendaverde.ui.fragments;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Bundle;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentImageSpecieBinding;
import com.jalgoz.sendaverde.models.SingletonSpecies;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.ui.user.qr.QRFragment;
import com.jalgoz.sendaverde.utils.Constants;
import com.jalgoz.sendaverde.utils.Methods;
import com.squareup.picasso.Picasso;

import java.util.List;

public class ImageSpecieFragment extends Fragment {

    private FragmentImageSpecieBinding binding;
    private TextView tvSpecie, tvNameSci, tvName, tvLabelName;
    private ShapeableImageView ivSpecie;
    private ImageView expandedImage;
    private String image, nameSci, specie, name, type;
    private RelativeLayout contentEmpty;
    private ConstraintLayout content;
    private FrameLayout flImage;

    private Animator currentAnimator;
    private int shortAnimationDuration;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentImageSpecieBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        init();

        // Inflate the layout for this fragment
        return view;
    }

    private void init() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        contentEmpty = binding.contentEmpty;
        content = binding.content;
        ivSpecie = binding.ivSpecie;

        tvSpecie = binding.tvSpecie;
        tvNameSci = binding.tvNameSci;
        tvName = binding.tvName;
        tvLabelName = binding.tvLabelName;

        contentEmpty.setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);

        flImage = binding.flImage;
        expandedImage = binding.expandedImage;

        ivSpecie.setOnClickListener(view -> {
            if (!image.isEmpty()) zoomImageFromThumb(ivSpecie, image);
        });

        shortAnimationDuration = getResources().getInteger(android.R.integer.config_shortAnimTime);

        // Si inicio sesión mostramos el contenido de admin
        if (user != null) showAdmin();
        else showUser();
    }

    private void showAdmin() {
        if (getArguments() != null) {
            Species currentSpecies = (Species) getArguments().getSerializable(Constants.SPECIE_DATA);
            image = currentSpecies.getImagen();
            specie = currentSpecies.getEspecie();
            nameSci = currentSpecies.getNombreCientifico();
            type = currentSpecies.getTipoDato();

            if (type.equals(getString(R.string.text_animal))) name = currentSpecies.getNombre();

            setData();
        }
    }

    private void showUser() {
        List<Species> speciesList;
        SingletonSpecies singletonSpecies = SingletonSpecies.getInstance();

        if (singletonSpecies.isEnabled()) {
            speciesList = singletonSpecies.getSpeciesList();

            image = speciesList.get(Constants.ZERO).getImagen();
            specie = speciesList.get(Constants.ZERO).getEspecie();
            nameSci = speciesList.get(Constants.ZERO).getNombreCientifico();
            type = speciesList.get(Constants.ZERO).getTipoDato();

            if (type.equals(getString(R.string.text_animal))) name = speciesList.get(Constants.ZERO).getNombre();

            setData();
        } else {
            content.setVisibility(View.GONE);
            contentEmpty.setVisibility(View.VISIBLE);
        }
    }

    @SuppressLint("SetTextI18n")
    private void setData() {
        TextView tvLabelNameSci = binding.tvLabelNameSci;
        TextView tvLabelSpecie = binding.tvLabelSpecie;

        tvLabelSpecie.setText(getString(R.string.text_specie)+ ": ");
        tvSpecie.setText(specie);

        tvLabelNameSci.setText(getString(R.string.text_name_sci) + ": ");
        tvNameSci.setText(nameSci);

        if (type.equals(getString(R.string.text_animal))) {
            tvName.setVisibility(View.VISIBLE);
            tvLabelName.setVisibility(View.VISIBLE);

            tvLabelName.setText(getString(R.string.text_name)+ ": ");
            tvName.setText(name);
        } else {
            tvName.setVisibility(View.GONE);
            tvLabelName.setVisibility(View.GONE);
        }

        try {
            Picasso.get().load(image).placeholder(R.drawable.img).fit().into(ivSpecie);
        } catch (Exception e) {
            Picasso.get().load(R.drawable.img).into(ivSpecie);
        }
    }

    private void zoomImageFromThumb(final View thumbView, String image) {
        if (currentAnimator != null) {
            currentAnimator.cancel();
        }

        final ImageView expandedImageView = (ImageView) expandedImage;

        try {
            Picasso.get().load(image).fit().into(expandedImageView);
        } catch (Exception e) {
            Picasso.get().load(R.drawable.ic_image).into(expandedImageView);
        }

        final Rect startBounds = new Rect();
        final Rect finalBounds = new Rect();
        final Point globalOffset = new Point();

        thumbView.getGlobalVisibleRect(startBounds);
        flImage.getGlobalVisibleRect(finalBounds, globalOffset);
        startBounds.offset(-globalOffset.x, -globalOffset.y);
        finalBounds.offset(-globalOffset.x, -globalOffset.y);

        float startScale;
        if ((float) finalBounds.width() / finalBounds.height()
                > (float) startBounds.width() / startBounds.height()) {
            // Extend start bounds horizontally
            startScale = (float) startBounds.height() / finalBounds.height();
            float startWidth = startScale * finalBounds.width();
            float deltaWidth = (startWidth - startBounds.width()) / 2;
            startBounds.left -= deltaWidth;
            startBounds.right += deltaWidth;
        } else {
            // Extend start bounds vertically
            startScale = (float) startBounds.width() / finalBounds.width();
            float startHeight = startScale * finalBounds.height();
            float deltaHeight = (startHeight - startBounds.height()) / 2;
            startBounds.top -= deltaHeight;
            startBounds.bottom += deltaHeight;
        }

        thumbView.setAlpha(0f);
        expandedImageView.setVisibility(View.VISIBLE);

        expandedImageView.setPivotX(0f);
        expandedImageView.setPivotY(0f);

        AnimatorSet set = new AnimatorSet();
        set
                .play(ObjectAnimator.ofFloat(expandedImageView, View.X,
                        startBounds.left, finalBounds.left))
                .with(ObjectAnimator.ofFloat(expandedImageView, View.Y,
                        startBounds.top, finalBounds.top))
                .with(ObjectAnimator.ofFloat(expandedImageView, View.SCALE_X,
                        startScale, 1f))
                .with(ObjectAnimator.ofFloat(expandedImageView,
                        View.SCALE_Y, startScale, 1f));
        set.setDuration(shortAnimationDuration);
        set.setInterpolator(new DecelerateInterpolator());
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                currentAnimator = null;
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                currentAnimator = null;
            }
        });
        set.start();
        currentAnimator = set;

        final float startScaleFinal = startScale;
        expandedImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (currentAnimator != null) {
                    currentAnimator.cancel();
                }

                AnimatorSet set = new AnimatorSet();
                set.play(ObjectAnimator
                        .ofFloat(expandedImageView, View.X, startBounds.left))
                        .with(ObjectAnimator
                                .ofFloat(expandedImageView,
                                        View.Y,startBounds.top))
                        .with(ObjectAnimator
                                .ofFloat(expandedImageView,
                                        View.SCALE_X, startScaleFinal))
                        .with(ObjectAnimator
                                .ofFloat(expandedImageView,
                                        View.SCALE_Y, startScaleFinal));
                set.setDuration(shortAnimationDuration);
                set.setInterpolator(new DecelerateInterpolator());
                set.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        thumbView.setAlpha(1f);
                        expandedImageView.setVisibility(View.GONE);
                        currentAnimator = null;
                    }

                    @Override
                    public void onAnimationCancel(Animator animation) {
                        thumbView.setAlpha(1f);
                        expandedImageView.setVisibility(View.GONE);
                        currentAnimator = null;
                    }
                });
                set.start();
                currentAnimator = set;
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}