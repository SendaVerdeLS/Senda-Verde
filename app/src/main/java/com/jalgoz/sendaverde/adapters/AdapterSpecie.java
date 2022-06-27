package com.jalgoz.sendaverde.adapters;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;
import com.jalgoz.sendaverde.ui.admin.home.DetailSpecieActivity;
import com.jalgoz.sendaverde.R;
import com.jalgoz.sendaverde.models.Species;
import com.jalgoz.sendaverde.ui.admin.home.AddSpeciesActivity;
import com.jalgoz.sendaverde.utils.Constants;
import com.squareup.picasso.Picasso;

import java.util.List;

public class AdapterSpecie extends RecyclerView.Adapter<AdapterSpecie.MyHolder> {

    private final Context context;
    private final List<Species> speciesList;

    public AdapterSpecie(Context context, List<Species> speciesList) {
        this.context = context;
        this.speciesList = speciesList;
    }

    // Inflamos cada item que exista
    @NonNull
    @Override
    public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_specie, parent, false);

        // Cada item inflado se conecta con la vista y el adapter
        return new MyHolder(view);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull MyHolder holder, int position) {
        // Obtenemos los datos especificos del item
        String image = speciesList.get(position).getImagen();
        String code = speciesList.get(position).getCodigoQR();
        String specie = speciesList.get(position).getEspecie();
        String name = speciesList.get(position).getNombre();
        String views = String.valueOf(speciesList.get(position).getVistas());

        holder.tvItemCode.setText(code);
        holder.tvItemSpecie.setText(specie);
        holder.tvItemView.setText(views + " " + context.getString(R.string.text_views));

        String type = speciesList.get(position).getTipoDato();
        if (type.equals(context.getString(R.string.text_animal))) {
            holder.tvItemName.setText(name);
        } else {
            holder.tvItemName.setVisibility(View.GONE);
        }

        try {
            Picasso.get().load(image).placeholder(R.drawable.ic_image).centerCrop().fit().into(holder.ivItemImage);
        } catch (Exception e){
            Picasso.get().load(R.drawable.ic_image).into(holder.ivItemImage);
        }

        String nameSci = speciesList.get(position).getNombreCientifico();
        String size = speciesList.get(position).getTamanio();
        String order = speciesList.get(position).getOrdenAlimenticio();
        String feeding = speciesList.get(position).getComida();
        String gestationPeriod = speciesList.get(position).getPeriodoGestacion();
        String threat = speciesList.get(position).getAmezana();
        String stateConservation = speciesList.get(position).getEstadoConservacion();
        String sex = speciesList.get(position).getSexo();
        int age = speciesList.get(position).getEdad();
        String lifeExpectancy = speciesList.get(position).getExpectativaVida();
        int location = speciesList.get(position).getUbicacion();
        String history = speciesList.get(position).getHistoria();
        String funFacts = speciesList.get(position).getDatosCuriosos();
        boolean enabled = speciesList.get(position).isHabilitado();
        String ID = speciesList.get(position).getIdEspecie();

        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, DetailSpecieActivity.class);
            intent.putExtra(Constants.SPECIE_IMAGE, image);
            intent.putExtra(Constants.SPECIE_CODE_QR, code);
            intent.putExtra(Constants.SPECIE, specie);
            intent.putExtra(Constants.SPECIE_NAME, name);
            intent.putExtra(Constants.SPECIE_TYPE_DATA, type);
            intent.putExtra(Constants.SPECIE_NAME_SCI, nameSci);
            intent.putExtra(Constants.SPECIE_SIZE, size);
            intent.putExtra(Constants.SPECIE_ORDER, order);
            intent.putExtra(Constants.SPECIE_FEEDING, feeding);
            intent.putExtra(Constants.SPECIE_GESTATION_PERIOD, gestationPeriod);
            intent.putExtra(Constants.SPECIE_THREAT, threat);
            intent.putExtra(Constants.SPECIE_STATE_CONSERVATION, stateConservation);
            intent.putExtra(Constants.SPECIE_SEX, sex);
            intent.putExtra(Constants.SPECIE_AGE, age);
            intent.putExtra(Constants.SPECIE_LIFE_EXPECTANCY, lifeExpectancy);
            intent.putExtra(Constants.SPECIE_LOCATION, location);
            intent.putExtra(Constants.SPECIE_HISTORY, history);
            intent.putExtra(Constants.SPECIE_FUN_FACTS, funFacts);
            intent.putExtra(Constants.SPECIE_ENABLED, enabled);
            context.startActivity(intent);
        });

        holder.itemView.setOnLongClickListener(view -> {
            String[] options = {context.getString(R.string.text_update)};
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setItems(options, (dialogInterface, i) -> {
                if (i == 0) {
                    Intent intent = new Intent(context, AddSpeciesActivity.class);
                    intent.putExtra(Constants.SPECIE_ID, ID);
                    intent.putExtra(Constants.SPECIE_IMAGE, image);
                    intent.putExtra(Constants.SPECIE_CODE_QR, code);
                    intent.putExtra(Constants.SPECIE, specie);
                    intent.putExtra(Constants.SPECIE_NAME, name);
                    intent.putExtra(Constants.SPECIE_TYPE_DATA, type);
                    intent.putExtra(Constants.SPECIE_NAME_SCI, nameSci);
                    intent.putExtra(Constants.SPECIE_SIZE, size);
                    intent.putExtra(Constants.SPECIE_ORDER, order);
                    intent.putExtra(Constants.SPECIE_FEEDING, feeding);
                    intent.putExtra(Constants.SPECIE_GESTATION_PERIOD, gestationPeriod);
                    intent.putExtra(Constants.SPECIE_THREAT, threat);
                    intent.putExtra(Constants.SPECIE_STATE_CONSERVATION, stateConservation);
                    intent.putExtra(Constants.SPECIE_SEX, sex);
                    intent.putExtra(Constants.SPECIE_AGE, age);
                    intent.putExtra(Constants.SPECIE_LIFE_EXPECTANCY, lifeExpectancy);
                    intent.putExtra(Constants.SPECIE_LOCATION, location);
                    intent.putExtra(Constants.SPECIE_HISTORY, history);
                    intent.putExtra(Constants.SPECIE_FUN_FACTS, funFacts);
                    intent.putExtra(Constants.SPECIE_ENABLED, enabled);
                    context.startActivity(intent);
                }
            });

            builder.create().show();

            return false;
        });
    }

    @Override
    public int getItemCount() {
        return speciesList.size();
    }

    public static class MyHolder extends RecyclerView.ViewHolder {
        ShapeableImageView ivItemImage;
        TextView tvItemSpecie, tvItemCode, tvItemView, tvItemName;

        public MyHolder(@NonNull View itemView) {
            super(itemView);

            // Conectamos las vistas del item con el adapter
            ivItemImage = itemView.findViewById(R.id.iv_item_image);
            tvItemCode = itemView.findViewById(R.id.tv_item_code);
            tvItemSpecie = itemView.findViewById(R.id.tv_item_specie);
            tvItemName = itemView.findViewById(R.id.tv_item_name);
            tvItemView = itemView.findViewById(R.id.tv_item_view);
        }
    }
}
