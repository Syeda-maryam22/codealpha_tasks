import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class StockTradingPlatform {


    static class Stock {
        String symbol;
        String companyName;
        double price;
        double previousPrice;

        Stock(String symbol, String companyName, double price) {
            this.symbol = symbol;
            this.companyName = companyName;
            this.price = price;
            this.previousPrice = price;
        }

        double getChangePercent() {
            if (previousPrice == 0) return 0;
            return ((price - previousPrice) / previousPrice) * 100;
        }
    }

   
    static class Transaction {
        String type;      
        String symbol;
        int quantity;
        double price;
        String timestamp;

        Transaction(String type, String symbol, int quantity, double price) {
            this.type = type;
            this.symbol = symbol;
            this.quantity = quantity;
            this.price = price;
            this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }

        double getTotal() {
            return quantity * price;
        }

        @Override
        public String toString() {
            return String.format("[%s] %-4s %-6s x%-4d @ $%-8.2f  Total: $%.2f",
                    timestamp, type, symbol, quantity, price, getTotal());
        }
    }

    
    static class Market {
        List<Stock> stocks = new ArrayList<>();
        Random random = new Random();

        Market() {
            
            stocks.add(new Stock("AAPL", "Apple Inc.", 190.00));
            stocks.add(new Stock("GOOG", "Alphabet Inc.", 140.00));
            stocks.add(new Stock("TSLA", "Tesla Inc.", 250.00));
            stocks.add(new Stock("AMZN", "Amazon.com Inc.", 145.00));
            stocks.add(new Stock("MSFT", "Microsoft Corp.", 330.00));
        }

        Stock findStock(String symbol) {
            for (Stock s : stocks) {
                if (s.symbol.equalsIgnoreCase(symbol)) return s;
            }
            return null;
        }

        void displayMarket() {
            System.out.println("\n===== LIVE MARKET DATA =====");
            System.out.printf("%-6s %-18s %-10s %-10s%n", "SYM", "COMPANY", "PRICE", "CHANGE%");
            System.out.println("--------------------------------------------------");
            for (Stock s : stocks) {
                String arrow = s.getChangePercent() > 0 ? "UP" : (s.getChangePercent() < 0 ? "DOWN" : "-");
                System.out.printf("%-6s %-18s $%-9.2f %s %-6.2f%%%n",
                        s.symbol, s.companyName, s.price, arrow, Math.abs(s.getChangePercent()));
            }
        }

        void simulateMovement() {
            for (Stock s : stocks) {
                s.previousPrice = s.price;
                double changePercent = (random.nextDouble() * 10) - 5; // -5 to +5
                s.price = s.price * (1 + changePercent / 100);
                s.price = Math.round(s.price * 100.0) / 100.0;
                if (s.price < 1) s.price = 1; 
            }
            System.out.println("\nMarket prices updated!");
        }
    }

    
    static class Portfolio {
        double cash;
        double initialInvestment;
        Map<String, Integer> holdings = new HashMap<>();       // symbol -> quantity
        List<Transaction> history = new ArrayList<>();

        Portfolio(double startingCash) {
            this.cash = startingCash;
            this.initialInvestment = startingCash;
        }

        boolean buy(Stock stock, int quantity) {
            double cost = stock.price * quantity;
            if (cost > cash) {
                System.out.println("Insufficient funds! You need $" + String.format("%.2f", cost)
                        + " but only have $" + String.format("%.2f", cash));
                return false;
            }
            cash -= cost;
            holdings.put(stock.symbol, holdings.getOrDefault(stock.symbol, 0) + quantity);
            history.add(new Transaction("BUY", stock.symbol, quantity, stock.price));
            System.out.println("Bought " + quantity + " share(s) of " + stock.symbol
                    + " for $" + String.format("%.2f", cost));
            return true;
        }

        boolean sell(Stock stock, int quantity) {
            int owned = holdings.getOrDefault(stock.symbol, 0);
            if (quantity > owned) {
                System.out.println("You only own " + owned + " share(s) of " + stock.symbol + ". Cannot sell " + quantity + ".");
                return false;
            }
            double proceeds = stock.price * quantity;
            cash += proceeds;
            holdings.put(stock.symbol, owned - quantity);
            if (holdings.get(stock.symbol) == 0) holdings.remove(stock.symbol);
            history.add(new Transaction("SELL", stock.symbol, quantity, stock.price));
            System.out.println("Sold " + quantity + " share(s) of " + stock.symbol
                    + " for $" + String.format("%.2f", proceeds));
            return true;
        }

        double getHoldingsValue(Market market) {
            double value = 0;
            for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                Stock s = market.findStock(entry.getKey());
                if (s != null) value += s.price * entry.getValue();
            }
            return value;
        }

        double getTotalValue(Market market) {
            return cash + getHoldingsValue(market);
        }

        void displayPortfolio(Market market) {
            System.out.println("\n===== PORTFOLIO SUMMARY =====");
            System.out.printf("Cash Balance   : $%.2f%n", cash);
            System.out.println("\nHoldings:");
            if (holdings.isEmpty()) {
                System.out.println("  (no stocks owned yet)");
            } else {
                System.out.printf("%-6s %-10s %-12s %-12s%n", "SYM", "QTY", "PRICE", "VALUE");
                for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                    Stock s = market.findStock(entry.getKey());
                    double val = s.price * entry.getValue();
                    System.out.printf("%-6s %-10d $%-11.2f $%-11.2f%n", entry.getKey(), entry.getValue(), s.price, val);
                }
            }
            double totalValue = getTotalValue(market);
            double profitLoss = totalValue - initialInvestment;
            System.out.printf("%nTotal Portfolio Value : $%.2f%n", totalValue);
            System.out.printf("Initial Investment    : $%.2f%n", initialInvestment);
            System.out.printf("Profit / Loss          : %s$%.2f (%.2f%%)%n",
                    profitLoss >= 0 ? "+" : "-", Math.abs(profitLoss),
                    (profitLoss / initialInvestment) * 100);
        }

        void displayHistory() {
            System.out.println("\n===== TRANSACTION HISTORY =====");
            if (history.isEmpty()) {
                System.out.println("No transactions yet.");
                return;
            }
            for (Transaction t : history) {
                System.out.println(t);
            }
        }

        void saveToFile(String filename) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
                writer.println(cash);
                writer.println(initialInvestment);

                writer.println(holdings.size());
                for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                    writer.println(entry.getKey() + "," + entry.getValue());
                }

                writer.println(history.size());
                for (Transaction t : history) {
                    writer.println(t.type + "," + t.symbol + "," + t.quantity + "," + t.price + "," + t.timestamp);
                }
                System.out.println("Portfolio saved to " + filename);
            } catch (IOException e) {
                System.out.println("Error saving portfolio: " + e.getMessage());
            }
        }

        void loadFromFile(String filename) {
            File file = new File(filename);
            if (!file.exists()) {
                System.out.println("No saved portfolio found at " + filename);
                return;
            }
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                cash = Double.parseDouble(reader.readLine());
                initialInvestment = Double.parseDouble(reader.readLine());

                holdings.clear();
                int holdingsCount = Integer.parseInt(reader.readLine());
                for (int i = 0; i < holdingsCount; i++) {
                    String[] parts = reader.readLine().split(",");
                    holdings.put(parts[0], Integer.parseInt(parts[1]));
                }

                history.clear();
                int historyCount = Integer.parseInt(reader.readLine());
                for (int i = 0; i < historyCount; i++) {
                    String[] parts = reader.readLine().split(",");
                    Transaction t = new Transaction(parts[0], parts[1], Integer.parseInt(parts[2]), Double.parseDouble(parts[3]));
                    t.timestamp = parts[4]; // original timestamp restore karo
                    history.add(t);
                }
                System.out.println("Portfolio loaded from " + filename);
            } catch (IOException | NumberFormatException e) {
                System.out.println("Error loading portfolio: " + e.getMessage());
            }
        }
    }

    
    static class User {
        String username;
        Portfolio portfolio;

        User(String username, double startingCash) {
            this.username = username;
            this.portfolio = new Portfolio(startingCash);
        }
    }

   
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Market market = new Market();

        System.out.println("=================================================");
        System.out.println("           STOCK TRADING PLATFORM               ");
        System.out.println("=================================================");
        System.out.print("Enter your username: ");
        String username = sc.nextLine().trim();

        User user = new User(username, 10000.00); // starting cash: $10,000
        System.out.println("Welcome, " + username + "! You start with $10,000.00 virtual cash.");

        boolean running = true;
        while (running) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. View Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. View Transaction History");
            System.out.println("6. Simulate Market Movement (advance time)");
            System.out.println("7. Save Portfolio");
            System.out.println("8. Load Portfolio");
            System.out.println("9. Exit");
            System.out.print("Choose an option: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1":
                    market.displayMarket();
                    break;

                case "2": {
                    market.displayMarket();
                    System.out.print("Enter stock symbol to buy: ");
                    String symbol = sc.nextLine().trim();
                    Stock stock = market.findStock(symbol);
                    if (stock == null) {
                        System.out.println("Stock symbol not found.");
                        break;
                    }
                    System.out.print("Enter quantity to buy: ");
                    int qty = readInt(sc);
                    if (qty > 0) user.portfolio.buy(stock, qty);
                    else System.out.println("Quantity must be greater than 0.");
                    break;
                }

                case "3": {
                    System.out.print("Enter stock symbol to sell: ");
                    String symbol = sc.nextLine().trim();
                    Stock stock = market.findStock(symbol);
                    if (stock == null) {
                        System.out.println("Stock symbol not found.");
                        break;
                    }
                    System.out.print("Enter quantity to sell: ");
                    int qty = readInt(sc);
                    if (qty > 0) user.portfolio.sell(stock, qty);
                    else System.out.println("Quantity must be greater than 0.");
                    break;
                }

                case "4":
                    user.portfolio.displayPortfolio(market);
                    break;

                case "5":
                    user.portfolio.displayHistory();
                    break;

                case "6":
                    market.simulateMovement();
                    break;

                case "7":
                    user.portfolio.saveToFile(username + "_portfolio.txt");
                    break;

                case "8":
                    user.portfolio.loadFromFile(username + "_portfolio.txt");
                    break;

                case "9":
                    System.out.println("Thank you for trading, " + username + "! Goodbye.");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option. Please choose between 1-9.");
            }
        }

        sc.close();
    }

    private static int readInt(Scanner sc) {
        String line = sc.nextLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number entered.");
            return -1;
        }
    }
}