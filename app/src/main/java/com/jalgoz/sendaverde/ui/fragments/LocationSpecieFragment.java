package com.jalgoz.sendaverde.ui.fragments;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.databinding.FragmentLocationSpecieBinding;
import com.jalgoz.sendaverde.dialogs.DialogImageFragment;
import com.jalgoz.sendaverde.dialogs.DialogInvalidFormFragment;
import com.jalgoz.sendaverde.models.SingletonSpecies;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.utils.Constants;
import com.squareup.picasso.Picasso;

import java.util.List;

public class LocationSpecieFragment extends Fragment {
    private FragmentLocationSpecieBinding binding;

    private TextView tvLocation;
    private ImageView expandedImage, ivMap;

    private RelativeLayout contentEmpty;
    private LinearLayout content;
    private FrameLayout flLocation;

    private Animator currentAnimator;
    private int shortAnimationDuration;

   @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
       binding = FragmentLocationSpecieBinding.inflate(inflater, container, false);
       View view = binding.getRoot();

       init();

       // Inflate the layout for this fragment
        return view;
    }

    private void init() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        FloatingActionButton fabInfoMap = binding.fabInfoMap;

        fabInfoMap.setOnClickListener(fabInfoMapListener);

        content = binding.content;
        contentEmpty = binding.contentEmpty;

        tvLocation = binding.tvLocation;

        contentEmpty.setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);

        flLocation = binding.flLocation;
        expandedImage = binding.expandedImage;
        ivMap = binding.ivMap;

        ivMap.setOnClickListener(view -> {
            zoomImageFromThumb(ivMap, R.drawable.mapa_senda_verde);
        });

        shortAnimationDuration = getResources().getInteger(android.R.integer.config_shortAnimTime);

        // Si inicio sesión mostramos el contenido de admin
        if (user != null) showAdmin();
        else showUser();
    }

    private final View.OnClickListener fabInfoMapListener = view -> {
        DialogImageFragment dialogImageFragment = new DialogImageFragment();
        dialogImageFragment.show(getActivity().getSupportFragmentManager(), getString(R.string.dialog_tag));
    };

    @SuppressLint("SetTextI18n")
    private void showAdmin() {
       if (getArguments() != null) {
           tvLocation.setText(getString(R.string.your_location_is) + " " + getArguments().getInt(Constants.SPECIE_LOCATION)
                   + getString(R.string.habitat_of) + " " + getArguments().getString(Constants.SPECIE));
       }
    }

    @SuppressLint("SetTextI18n")
    private void showUser() {
        List<Species> speciesList;
        SingletonSpecies singletonSpecies = SingletonSpecies.getInstance();

        if (singletonSpecies.isEnabled()) {
            contentEmpty.setVisibility(View.GONE);
            content.setVisibility(View.VISIBLE);

            speciesList = singletonSpecies.getSpeciesList();
            tvLocation.setText(getString(R.string.your_location_is) + " " + speciesList.get(Constants.ZERO).getUbicacion()
                    + getString(R.string.habitat_of) + " " + speciesList.get(Constants.ZERO).getEspecie());

        } else {
            tvLocation.setText(getString(R.string.your_location_is) + " " + "2"
                    + getString(R.string.habitat_of) + " " + "Monos aulladores");

            content.setVisibility(View.VISIBLE);
            contentEmpty.setVisibility(View.GONE);
        }
    }

    private void zoomImageFromThumb(final View thumbView, int imageResId) {
        if (currentAnimator != null) {
            currentAnimator.cancel();
        }

        final ImageView expandedImageView = (ImageView) expandedImage;
        expandedImageView.setImageResource(imageResId);

        final Rect startBounds = new Rect();
        final Rect finalBounds = new Rect();
        final Point globalOffset = new Point();

        thumbView.getGlobalVisibleRect(startBounds);
        flLocation.getGlobalVisibleRect(finalBounds, globalOffset);
        startBounds.offset(-globalOffset.x, -globalOffset.y);
        finalBounds.offset(-globalOffset.x, -globalOffset.y);

        float startScale;
        if ((float) finalBounds.width() / finalBounds.height()
                > (float) startBounds.width() / startBounds.height()) {
            startScale = (float) startBounds.height() / finalBounds.height();
            float startWidth = startScale * finalBounds.width();
            float deltaWidth = (startWidth - startBounds.width()) / 2;
            startBounds.left -= deltaWidth;
            startBounds.right += deltaWidth;
        } else {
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