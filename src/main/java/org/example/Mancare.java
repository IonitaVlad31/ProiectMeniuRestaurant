    package org.example;

    public final class Mancare extends Produs {
        private final int gramaj;
        private final boolean vegetarian;

        public Mancare(String nume, double pret, int gramaj, boolean vegetarian) {
            super(nume, pret);
            this.gramaj = gramaj;
            this.vegetarian = vegetarian;
        }

        public int getGramaj() {
            return gramaj;
        }

        @Override
        public String getDetalii() {
            return String.format("> %s - %.1f RON - Gramaj: %dg", getNume(), getPret(), gramaj);
        }

        @Override
        public boolean isVegetarian() {
            return vegetarian;
        }
    }
