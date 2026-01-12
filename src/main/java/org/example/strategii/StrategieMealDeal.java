package org.example.strategii;

import org.example.Comanda;
import org.example.ComandaItem;
import org.example.Produs;
import org.example.Mancare;

public class StrategieMealDeal implements StrategieReducere {

    @Override
    public double calculareReducere(Comanda comanda) {
        boolean arePizza = false;
        double celMaiMicPretDesert = Double.MAX_VALUE;
        boolean areDesert = false;

        for (ComandaItem item : comanda.getItems()) {
            Produs p = item.getProdus();
            String nume = p.getNume().toLowerCase();

            if (nume.contains("pizza")) {
                arePizza = true;
            }

            if (p instanceof Mancare && !nume.contains("pizza") && !nume.contains("burger")) {
                if (p.getPret() < celMaiMicPretDesert) {
                    celMaiMicPretDesert = p.getPret();
                    areDesert = true;
                }
            }
        }

        if (arePizza && areDesert) {
            return celMaiMicPretDesert * 0.25;
        }

        return 0.0;
    }

    @Override
    public String getNumeReducere() {
        return "Meal Deal - Pizza + Desert (25% off la desert)";
    }
}
