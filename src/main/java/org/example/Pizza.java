package org.example;

import java.util.HashSet;
import java.util.Set;

public final class Pizza {
    public enum Crusta {
        SUBTIRE, CLASIC, GROS, PAN
    }

    public enum Sos {
        ROSU, ALB, PESTO, FARA_SOS
    }

    private final Crusta crusta;
    private final Sos sos;
    private final Set<String> toppinguri;

    public Pizza(Crusta crusta, Sos sos, Set<String> toppinguri) {
        this.crusta = crusta;
        this.sos = sos;
        this.toppinguri = new HashSet<>(toppinguri);
    }

    public Crusta getCrusta() {
        return crusta;
    }

    public Sos getSos() {
        return sos;
    }

    public Set<String> getToppinguri() {
        return toppinguri;
    }

    @Override
    public String toString() {
        return "Pizza{" +
                "crusta=" + crusta +
                ", sos=" + sos +
                ", toppinguri=" + toppinguri +
                '}';
    }

    public static class Builder {
        private final Crusta crusta;
        private final Sos sos;
        private final Set<String> toppinguri = new HashSet<>();

        public Builder(Crusta crusta, Sos sos) {
            this.crusta = crusta;
            this.sos = sos;
        }

        public Builder addTopping(String topping) {
            if(topping != null && !topping.isBlank()) {
                toppinguri.add(topping.trim());
            }
            return this;
        }

        public Builder extraMozzarella() {
            return addTopping("extra mozzarella");
        }

        public Builder ciuperci() {
            return addTopping("ciuperci");
        }

        public Builder salam() {
            return addTopping("salam");
        }

        public Builder ananas() {
            return addTopping("ananas");
        }

        public Pizza build() {
            return new Pizza(crusta, sos, toppinguri);
        }
    }
}
