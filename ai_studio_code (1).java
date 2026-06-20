import java.util.*;

// Class to represent a Stock
class Stock {
    private String symbol;
    private double price;

    public Stock(String symbol, double price) {
        this.symbol = symbol;
        this.price = price;
    }

    public String getSymbol() { return symbol; }
    public double getPrice() { return price; }

    // Simulate price fluctuation
    public void updatePrice() {
        double changePercent = (Math.random() * 10 - 5) / 100; // -5% to +5%
        this.price += this.price * changePercent;
    }
}

// Class to manage User Portfolio
class Portfolio {
    private Map<String, Integer> holdings;
    private double balance;

    public Portfolio(double initialBalance) {
        this.holdings = new HashMap<>();
        this.balance = initialBalance;
    }

    public double getBalance() { return balance; }

    public void buyStock(Stock stock, int quantity) {
        double cost = stock.getPrice() * quantity;
        if (cost <= balance) {
            balance -= cost;
            holdings.put(stock.getSymbol(), holdings.getOrDefault(stock.getSymbol(), 0) + quantity);
            System.out.println("Successfully bought " + quantity + " shares of " + stock.getSymbol());
        } else {
            System.out.println("Insufficient balance to buy " + stock.getSymbol());
        }
    }

    public void sellStock(Stock stock, int quantity) {
        String symbol = stock.getSymbol();
        if (holdings.getOrDefault(symbol, 0) >= quantity) {
            double revenue = stock.getPrice() * quantity;
            balance += revenue;
            holdings.put(symbol, holdings.get(symbol) - quantity);
            if (holdings.get(symbol) == 0) holdings.remove(symbol);
            System.out.println("Successfully sold " + quantity + " shares of " + symbol);
        } else {
            System.out.println("You don't own enough shares of " + symbol + " to sell.");
        }
    }

    public void displayPortfolio(Map<String, Stock> marketStocks) {
        System.out.println("\n--- Current Portfolio ---");
        System.out.println("Cash Balance: $" + String.format("%.2f", balance));
        double totalValue = balance;
        
        if (holdings.isEmpty()) {
            System.out.println("No stocks owned.");
        } else {
            for (String symbol : holdings.keySet()) {
                int qty = holdings.get(symbol);
                double currentPrice = marketStocks.get(symbol).getPrice();
                double value = qty * currentPrice;
                totalValue += value;
                System.out.printf("Stock: %s | Qty: %d | Current Price: $%.2f | Value: $%.2f\n", 
                                  symbol, qty, currentPrice, value);
            }
        }
        System.out.printf("Total Portfolio Value: $%.2f\n", totalValue);
    }
}

// Main Platform Class
public class StockTradingPlatform {
    private static Map<String, Stock> market = new HashMap<>();
    private static Portfolio userPortfolio = new Portfolio(10000.00); // Start with $10,000
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Initialize market with some stocks
        market.put("AAPL", new Stock("AAPL", 150.00));
        market.put("GOOGL", new Stock("GOOGL", 2800.00));
        market.put("TSLA", new Stock("TSLA", 700.00));
        market.put("AMZN", new Stock("AMZN", 3300.00));

        System.out.println("Welcome to the CodeAlpha Stock Trading Simulator!");

        while (true) {
            updateMarketPrices();
            System.out.println("\n1. View Market\n2. Buy Stock\n3. Sell Stock\n4. View Portfolio\n5. Exit");
            System.out.print("Choose an option: ");
            
            String choice = scanner.nextLine();
            switch (choice) {
                case "1": displayMarket(); break;
                case "2": trade(true); break;
                case "3": trade(false); break;
                case "4": userPortfolio.displayPortfolio(market); break;
                case "5": System.out.println("Exiting. Thank you for trading!"); return;
                default: System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void updateMarketPrices() {
        for (Stock s : market.values()) s.updatePrice();
    }

    private static void displayMarket() {
        System.out.println("\n--- Market Data ---");
        for (Stock s : market.values()) {
            System.out.printf("Symbol: %-6s | Price: $%.2f\n", s.getSymbol(), s.getPrice());
        }
    }

    private static void trade(boolean isBuying) {
        System.out.print("Enter stock symbol: ");
        String symbol = scanner.nextLine().toUpperCase();
        if (!market.containsKey(symbol)) {
            System.out.println("Stock not found in market.");
            return;
        }

        System.out.print("Enter quantity: ");
        try {
            int qty = Integer.parseInt(scanner.nextLine());
            if (qty <= 0) {
                System.out.println("Quantity must be positive.");
                return;
            }
            if (isBuying) userPortfolio.buyStock(market.get(symbol), qty);
            else userPortfolio.sellStock(market.get(symbol), qty);
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity input.");
        }
    }
}