![Store Inventory banner](assets/readme/banner.png)

# Store Inventory

![Language: Java](https://img.shields.io/badge/Language-Java-2C5A2A?style=flat-square) ![Platform: Desktop](https://img.shields.io/badge/Platform-Desktop-2C5A2A?style=flat-square) ![Version: 1.0](https://img.shields.io/badge/Version-1.0-2C5A2A?style=flat-square) ![Status: Complete](https://img.shields.io/badge/Status-Complete-2C5A2A?style=flat-square)

A desktop application for managing the products in a shop. Staff can add, search, update and delete stock, with every change saved to a MySQL database.

[Javadoc files (open doc/index.html locally)](doc/)

## Overview

The application replaces a paper or spreadsheet stock list with a single window. Products appear in a searchable table, and quantity and price changes open in their own tabs so that the main list stays visible and uncluttered.

The project also serves as a compact example of the Model-View-Controller (MVC) pattern. The interface, the decisions and the database code are kept in separate classes, and every class is documented with Javadoc.

## Features

- **Add products** with a name, stock keeping unit (SKU), quantity and price.
- **Search as you type** by name or SKU.
- **Update quantity or price** in a dedicated tab that shows the current value.
- **Delete** the selected product.
- **Input validation** with clear messages for missing names, negative values and invalid numbers.
- **Generated documentation** in the `doc` folder.

## Screenshots

The main window, showing sample products:

![Inventory table with search, add and manage controls](assets/readme/inventory.png)

Changing the quantity of a selected product:

![Tab for changing the quantity of a product](assets/readme/change-quantity.png)

## How it works

```mermaid
flowchart TD
    A[User clicks Add Product] --> B[Controller reads the form]
    B --> C{Is the input valid?}
    C -->|No| D[View shows an error message]
    C -->|Yes| E[Model runs an INSERT statement]
    E --> F[(MySQL database)]
    F --> G[Controller reloads all products]
    G --> H[View refreshes the table]
```

Every action follows this route. The view reports what the user did, the controller decides what should happen, the model communicates with the database, and the view displays the result.

## Code walkthrough

```mermaid
flowchart LR
    M[Main] -->|creates and connects| V[View]
    M --> C[Controller]
    M --> O[Model]
    V <--> C
    C --> O
    O --> D[DBConnection]
    O -->|returns| P[Product objects]
    D --> S[(MySQL)]
```

| File | Responsibility |
| --- | --- |
| `Main.java` | Starts JavaFX, connects the three MVC classes and assigns the button actions |
| `View.java` | Builds the table, forms, tabs and message dialogs |
| `Controller.java` | Validates input and coordinates the view and the model |
| `Model.java` | Contains all SQL for reading and changing products |
| `Product.java` | Represents one product |
| `DBConnection.java` | Opens database connections |
| `style.css` | Sets the font and rounded controls |

**Validation happens before the database is contacted.** The controller trims the text, converts the numbers and rejects invalid values. If the conversion fails, the user receives an explanation instead of a technical error:

```java
int quantity = Integer.parseInt(qtyInput);
double unitPrice = Double.parseDouble(priceInput);

if (quantity < 0 || unitPrice < 0) {
    view.showError("Quantity and price must be >= 0.");
    return;
}
```

**Quantities are saved as a difference.** The controller calculates the change, and the database applies it to the stored value:

```java
int change = newQuantity - product.getQuantity();
model.adjustQuantity(product.getProductId(), change);
```

```sql
UPDATE products SET quantity = quantity + ? WHERE product_id = ?
```

**Values are passed separately from the SQL.** The question marks are placeholders filled by a `PreparedStatement`. Typed text is therefore treated as data and cannot alter the query.

**The table updates itself.** It is bound to an `ObservableList`, so replacing the contents of the list refreshes the screen.

## Getting started

### Requirements

- JDK 17 or later
- [JavaFX SDK](https://openjfx.io/)
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/)
- A MySQL database

### Set up the database

```sql
CREATE TABLE products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100)  NOT NULL,
    sku        VARCHAR(50)   NOT NULL UNIQUE,
    quantity   INT           NOT NULL DEFAULT 0,
    price      DECIMAL(10,2) NOT NULL DEFAULT 0
);
```

Enter the address, user name and password of your own database in `DBConnection.java`. Do not commit real credentials.

### Run the application

In an IDE, add the JavaFX and MySQL libraries to the project and run `Main.java`.

From a terminal, replace the two paths with the locations on your computer. On Windows, use `;` instead of `:` in the final command.

```bash
javac --module-path /path/to/javafx/lib --add-modules javafx.controls -d out *.java
cp style.css out/
java --module-path /path/to/javafx/lib --add-modules javafx.controls \
     -cp out:/path/to/mysql-connector-j.jar Main
```

## Testing

The repository does not include automated tests. `DBConnection.test()` is a helper that confirms the database can be reached. A short manual check covers the main functions:

1. Add a product and confirm that it appears in the table.
2. Search for part of its name, then part of its SKU.
3. Change its quantity and price, and confirm the new values.
4. Enter text in the quantity field and confirm that an error message appears.
5. Delete the product.

## Limitations

- **Connection details are stored in the source code.** Environment variables or a configuration file would be more appropriate outside coursework.
- **Each search reloads the full product list.** This is acceptable for a small shop but would be slow with a large catalogue.
- **Deletion is immediate.** There is no confirmation step, and a failed deletion is reported in the console only.
- **There are no user accounts.** Anyone who opens the application can change stock.

## Credits and licence

Created by Ibrahim Amro. Version 1.0 was completed on 14 January 2026. This repository does not currently include an open-source licence.

## More projects

| Project | Summary | Technology |
| --- | --- | --- |
| [ArduLab 3D](https://ia582.brighton.domains/ardulab/) (live site) | Virtual Arduino laboratory that runs in the browser | JavaScript, three.js |
| [Observatory](https://github.com/Ibrahim-Amro/Observatory-Browser-Privacy-Lab) | Interactive lesson on what websites can observe | JavaScript, PHP |
| [Pre-Shipment](https://github.com/Ibrahim-Amro/pre-shipment-prototype) | Workspace for user acceptance testing | JavaScript, Node.js |
| [Auto Reject Cookies](https://github.com/Ibrahim-Amro/Additional-Cookies-Auto-Reject) | Browser extension that declines optional cookies | JavaScript |
| [Contactless ATM Simulator](https://github.com/Ibrahim-Amro/Contactless_ATM_Simulator_Group_project) | Desktop ATM with NFC card sign-in | Java, JavaFX, MySQL |
| [NFC Card Reader](https://github.com/Ibrahim-Amro/APK_NFC_Reader) | Android companion app for the ATM | Java, Android |
| [AI Gmail](https://github.com/Ibrahim-Amro/AI-Integrated-in-Gmail-Pfizer-Hackathon-2026) | Inbox triage and follow-up dashboard | Python, Streamlit |
| [Driving Test Slot Checker](https://github.com/Ibrahim-Amro/UK-Driving-Test-Finder) | Archived study in browser automation | JavaScript |
| [Employee Time Tracker](https://github.com/Ibrahim-Amro/Hours-counting-Sample) | Clock-in application with printed receipts | Python, Tkinter |
| [Store Inventory](https://github.com/Ibrahim-Amro/Store-Inventory) | Stock management application | Java, JavaFX, MySQL |

---

**Ibrahim Amro** · BSc (Hons) Computer Science with Artificial Intelligence, University of Brighton · [GitHub](https://github.com/Ibrahim-Amro) · [LinkedIn](https://www.linkedin.com/in/ibrahimamro/)
