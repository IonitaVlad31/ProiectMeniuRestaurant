package org.example.strategii;

import org.example.Comanda;

public interface StrategieReducere {
    double calculareReducere(Comanda comanda);
    String getNumeReducere();
}
