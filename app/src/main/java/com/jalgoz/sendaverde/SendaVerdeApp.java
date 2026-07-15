package com.jalgoz.sendaverde;

import android.app.Application;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.OkHttp3Downloader;
import com.squareup.picasso.Picasso;

import java.io.File;

import okhttp3.Cache;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class SendaVerdeApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // 1. Firebase Offline Persistence (Centralizado y seguro)
        FirebaseDatabase.getInstance().setPersistenceEnabled(true);

        // 2. Configurar Picasso con Caché en Disco Robusto
        File httpCacheDirectory = new File(getCacheDir(), "picasso-cache");
        long cacheSize = 250 * 1024 * 1024; // 250 MB de almacenamiento para imágenes

        Cache cache = new Cache(httpCacheDirectory, cacheSize);

        OkHttpClient client = new OkHttpClient.Builder()
                .cache(cache)
                .addInterceptor(new Interceptor() {
                    @Override
                    public Response intercept(Chain chain) throws java.io.IOException {
                        Request request = chain.request();
                        if (hasNetwork()) {
                            // Si hay red, cachear normalmente y usar los headers del servidor (1 minuto de max-age local)
                            request = request.newBuilder().header("Cache-Control", "public, max-age=" + 60).build();
                        } else {
                            // Si no hay red, forzar lectura de la caché tolerando imágenes expiradas hasta por 30 días
                            int maxStale = 60 * 60 * 24 * 30; 
                            request = request.newBuilder().header("Cache-Control", "public, only-if-cached, max-stale=" + maxStale).build();
                        }
                        return chain.proceed(request);
                    }
                })
                .build();

        Picasso.Builder builder = new Picasso.Builder(this);
        builder.downloader(new OkHttp3Downloader(client));
        Picasso built = builder.build();
        // built.setIndicatorsEnabled(true); // Descomenta esta línea para depurar (aparecerán cintas de colores en las imágenes indicando si vienen de disco, red o memoria)
        Picasso.setSingletonInstance(built);
    }

    private boolean hasNetwork() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager != null ? connectivityManager.getActiveNetworkInfo() : null;
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }
}
