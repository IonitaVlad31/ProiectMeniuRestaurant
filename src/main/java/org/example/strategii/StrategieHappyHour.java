package org.example.strategii;

import org.example.Comanda;
import org.example.ComandaItem;
import org.example.Bautura;
import org.example.Produs;

public class StrategieHappyHour implements StrategieReducere {
    @Override
    public double calculareReducere(Comanda comanda) {
        double reducereTotala = 0.0;
        for (ComandaItem item : comanda.getItems()) {
            Produs produs = item.getProdus();
            int cantitate = item.getCantitate();

            if (produs instanceof Bautura) {
                int produseReduse = cantitate / 2;
                double pretUnitar = produs.getPret();
                reducereTotala += produseReduse * (pretUnitar * 0.50);
            }
        }
        return reducereTotala;
    }

    @Override
    public String getNumeReducere() {
        return "Happy Hour - A doua bautura la jumatate de pret";
    }
}
