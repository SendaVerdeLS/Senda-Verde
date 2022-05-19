package com.jalgoz.sendaverde.models;

import java.util.ArrayList;
import java.util.List;

public class SingletonSpecies {
    private List<Species> speciesList;
    private String codeQR;
    private boolean enabled;

    public SingletonSpecies() {
        this.speciesList = new ArrayList<>();
        codeQR = "Vacio";
        enabled = false;
    }

    public static SingletonSpecies singletonSpecies;

    public static SingletonSpecies getInstance() {
        if (singletonSpecies == null) {
            singletonSpecies = new SingletonSpecies();
            return singletonSpecies;
        }

        return singletonSpecies;
    }

    public List<Species> getSpeciesList() {
        return this.speciesList;
    }

    public void setSpeciesList(List<Species> speciesList) {
        this.speciesList = speciesList;
    }

    public String getCodeQR() {
        return codeQR;
    }

    public void setCodeQR(String codeQR) {
        this.codeQR = codeQR;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
