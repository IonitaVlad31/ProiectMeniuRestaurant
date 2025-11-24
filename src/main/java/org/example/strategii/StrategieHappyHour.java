package org.example.strategii;

import org.example.Comanda;
import org.example.Bautura;
import org.example.Produs;

import java.util.Map;

public class StrategieHappyHour implements StrategieReducere {
    private static final double PROCENT_REDUCERE = 0.20;

    @Override
    public double calculareReducere(Comanda comanda) {
        double reducereTotala = 0.0;
        for (Map.Entry<Produs, Integer> entry : comanda.getArticole().entrySet()) {
            Produs produs = entry.getKey();
            int cantitate = entry.getValue();

            if (produs instanceof Bautura bautura && bautura.isEsteAlcoolica()) {
                    double pretProdus = produs.getPret();
                    reducereTotala += (pretProdus * cantitate) * PROCENT_REDUCERE;
                }
        }
        return reducereTotala;
    }

    @Override
    public String getNumeReducere() {
        return "Happy Hour - 20% reducere la bauturile alcoolice";
    }
}
