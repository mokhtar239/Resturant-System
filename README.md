# Restaurant Management System

A Java-based Restaurant Management System built with JavaFX, implementing various design patterns.

## Features

- Menu management (Food, Drinks, Sides)
- Order processing and tracking
- Multiple payment methods support
- Customer management
- Order history
- Dark/Light theme support

## Design Patterns Used

- **Factory Pattern** - Menu creation
- **Decorator Pattern** - Menu item customization (Extra Cheese, Garlic Sauce, etc.)
- **Strategy Pattern** - Payment and Discount handling
- **Observer Pattern** - Order notifications (Kitchen, Waiter)
- **Singleton Pattern** - MenuCatalog, DatabaseManager, ThemeManager

## Project Structure

```
src/main/java/com/restaurant/
├── domain/
│   ├── catalog/        # Menu catalog (HashMap-based)
│   ├── database/       # Database management (SQLite)
│   ├── datastructure/  # Custom data structures (Trie)
│   ├── decorator/      # Menu item decorators
│   ├── history/        # Order history management
│   ├── model/          # Domain models
│   │   ├── food/       # Burger, Pizza classes
│   │   ├── drinks/     # Cola, Coffee, Juice classes
│   │   └── sides/      # FrenchFries, Salad classes
│   ├── observer/       # Observer pattern (Kitchen, Waiter)
│   ├── service/        # Business services
│   └── strategy/       # Strategy pattern
│       ├── discount/   # Discount strategies
│       └── payment/    # Payment strategies
├── gui/
│   ├── RestaurantLauncher.java  # Main entry point
│   ├── RestaurantGUI.java       # Main GUI application
│   ├── ThemeManager.java        # Theme management
│   └── StyleHelper.java         # UI styling utilities
└── resources/
    └── styles/
        ├── dark-theme.css   # Dark theme stylesheet
        └── light-theme.css  # Light theme stylesheet
```

## Requirements

- Java 17+
- Maven 3.6+
- JavaFX 21+

## How to Run

### Using Maven (Recommended)
```bash
mvn clean javafx:run
```

### Running the JAR directly
```bash
mvn clean package
java -jar target/restaurant-system-1.0-SNAPSHOT.jar
```

### From IDE
Run the `RestaurantLauncher` class directly from your IDE.

## Features

### Theme Support
The application supports both dark and light themes. You can switch themes from:
- The "Toggle Theme" button in the header
- The Settings tab

### Menu Search
- Quick search with autocomplete suggestions
- Browse by category (Burgers, Pizzas, Drinks, Sides)
- Real-time filtering

### Order Management
- Customer information capture
- Multiple order types (Dine In, Delivery, Takeaway)
- Add-ons and customizations
- Multiple discount options
- Various payment methods

### Order History
- View all past orders
- Sort by date, total, customer name, or order type
- Statistics (total orders, revenue, average order value)

## Database

The application uses SQLite for data persistence. The database file `restaurant.db` is created automatically in the application directory.

## License

This project is for educational purposes.
