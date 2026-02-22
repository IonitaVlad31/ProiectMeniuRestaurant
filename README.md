# Restaurant Management App (JavaFX \+ Maven)

A desktop application for managing a restaurant: staff (waiters), menu items (food/drinks), order history, and promotional offers.

## Features
\- **Staff management**: add/delete waiters  
\- **Menu management**: CRUD for products  
\- Food: `gramaj` (int), `isVegetarian` (bool)  
\- Drink: `volum` (int), `esteAlcoolica` (bool)  
\- **Global order history**: async loading with a progress indicator  
\- **Offers control**: toggles for Happy Hour / Meal Deal / Party Pack  
\- **Backup section**: UI buttons for JSON export/import (implementation depends on your repositories/services)

## Tech stack
\- Java  
\- Maven  
\- JavaFX

## Project structure (high level)
\- `src/main/java/org/example/GUI/ManagerGUI.java` \- Manager control panel (tabs: Personal, Meniu, Istoric, Oferte)  
\- `src/main/java/org/example/repository/` \- repositories (`UserRepository`, `ProdusRepository`, `ComandaRepository`)  
\- `src/main/java/org/example/` \- domain models (`User`, `Produs`, `Mancare`, `Bautura`, `Comanda`, etc.)

## Requirements
\- JDK (recommended: 17\+ if your JavaFX setup supports it)  
\- Maven 3\.8\+  
\- JavaFX dependencies configured in `pom.xml`

## Run
Run from IDE (IntelliJ IDEA)

1. Open the Maven Project
2. Select as runnable class: `org.example.GUI.Launcher`
3. Run the application

## Usage as Manager
- Login as Manager: username: `admin`, password: `admin123`
- Gestiune Personal: add a new waiter by providing username/password; select a waiter to delete
- Gestiune Meniu:
- select Tip (Mancare/Bautura)
- fill Nume, Pret, and the type-specific fields
- use Adauga Produs, Actualizeaza Pret/Nume, Sterge Produs
- Istoric Global: press Reincarca Istoric to load orders (shows status/spinner)
- Control oferte: enable/disable offer flags and save

## Usage as Waiter
- Login as Waiter: username: `ion`, password: `123`
- Comanda Noua:
- Select a table to start an order, then click `Incepe Comanda`
- Add products to the order by double-clicking on the menu items
- Apply an offer (if you want), then click `Finalizeaza Comanda` to save it to the global history
- Istoric Comenzi:
- View your past orders, with total price and the data when the order was made

## Usage as Guest
- Login as Guest: No need for credentials, just select the assigned button
- Search for products by name or type (Mancare/Bautura)
- Filter by price range or dietary preferences (vegetarian)
- View product details by clicking on a product in the search results

