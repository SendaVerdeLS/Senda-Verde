package com.jalgoz.sendaverde.models;

import java.util.ArrayList;
import java.util.List;

public class SingletonSpecies {
    private List<Species> speciesList;
    private String codeQR;

    public SingletonSpecies() {
        this.speciesList = new ArrayList<>();
        codeQR = "Vacio";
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
}
