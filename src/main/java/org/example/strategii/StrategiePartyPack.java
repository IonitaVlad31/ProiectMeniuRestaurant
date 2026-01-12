package org.example.strategii;

import org.example.Comanda;
import org.example.ComandaItem;
import org.example.Produs;
import java.util.List;

public class StrategiePartyPack implements StrategieReducere {

    @Override
    public double calculareReducere(Comanda comanda) {
        int contorPizza = 0;
        double celMaiMicPretPizza = Double.MAX_VALUE;
        boolean avemPizza = false;

        for (ComandaItem item : comanda.getItems()) {
            Produs p = item.getProdus();
            if (p.getNume().toLowerCase().contains("pizza")) {
                contorPizza += item.getCantitate();
                if (p.getPret() < celMaiMicPretPizza) {
                    celMaiMicPretPizza = p.getPret();
                    avemPizza = true;
                }
            }
        }

        if (avemPizza && contorPizza >= 4) {
            return celMaiMicPretPizza;
        }

        return 0.0;
    }

    @Override
    public String getNumeReducere() {
        return "Party Pack - La 4 pizza, una gratuita";
    }
}
