package com.cinepass.ui;

import com.cinepass.dao.ActivityLogDao;
import com.cinepass.dao.ConcessionDao;
import com.cinepass.model.ConcessionItem;
import com.cinepass.model.User;
import com.cinepass.util.InputUtil;

import java.util.List;
import java.util.Scanner;

public class ConcessionMenu {
    private final ConcessionDao concessionDao;
    private final ActivityLogDao logDao;
    private final Scanner scanner;
    private final User admin;

    public ConcessionMenu(ConcessionDao concessionDao, ActivityLogDao logDao, Scanner scanner, User admin) {
        this.concessionDao = concessionDao;
        this.logDao = logDao;
        this.scanner = scanner;
        this.admin = admin;
    }

    public void start() {
        while (true) {
            System.out.println();
            System.out.println("=== Concession Management ===");
            System.out.println("1. View All Items");
            System.out.println("2. Add Item");
            System.out.println("3. Update Price");
            System.out.println("4. Restock Item");
            System.out.println("5. Set Item Status");
            System.out.println("6. Back");
            int choice = readInt("Choose: ");
            switch (choice) {
                case 1 -> printItems(concessionDao.getAllItems());
                case 2 -> addItem();
                case 3 -> updatePrice();
                case 4 -> restock();
                case 5 -> setStatus();
                case 6 -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addItem() {
        System.out.println("0. Back");
        String name = readText("Item Name: ");
        if (name == null) {
            return;
        }
        String category = readCategory();
        if (category == null) {
            return;
        }
        double price = readPositiveDouble("Price: ");
        if (price == 0) {
            return;
        }
        int stock = readNonNegativeInt("Stock: ");
        int reorder = readNonNegativeInt("Reorder Level: ");
        int id = concessionDao.addItem(name, category, price, stock, reorder);
        if (id > 0) {
            System.out.println("Item added. Item ID: " + id);
            logDao.logAction(admin.id(), "ITEM_ADDED", "Admin " + admin.id() + " added Item #" + id + " (" + name + ")");
        } else {
            System.out.println("Add failed.");
        }
    }

    private void updatePrice() {
        ConcessionItem item = selectItem();
        if (item == null) {
            return;
        }
        System.out.println("0. Back");
        double price = readPositiveDouble("New Price: ");
        if (price == 0) {
            return;
        }
        if (concessionDao.updatePrice(item.id(), price)) {
            System.out.println("Price updated.");
            logDao.logAction(admin.id(), "ITEM_PRICE_UPDATED",
                    "Admin " + admin.id() + " changed price of Item #" + item.id() + " from P" + String.format("%.2f", item.price()) + " to P" + String.format("%.2f", price));
        } else {
            System.out.println("Update failed.");
        }
    }

    private void restock() {
        ConcessionItem item = selectItem();
        if (item == null) {
            return;
        }
        System.out.println("0. Back");
        int quantity = readNonNegativeInt("Quantity: ");
        if (quantity == 0) {
            return;
        }
        if (concessionDao.restock(item.id(), quantity)) {
            System.out.println("Stock updated.");
            logDao.logAction(admin.id(), "STOCK_ADJUSTED",
                    "Admin " + admin.id() + " restocked Item #" + item.id() + " by " + quantity + " (stock: " + (item.stockQty() + quantity) + ")");
        } else {
            System.out.println("Update failed.");
        }
    }

    private void setStatus() {
        ConcessionItem item = selectItem();
        if (item == null) {
            return;
        }
        System.out.println("0. Back");
        String status = readStatus();
        if (status == null) {
            return;
        }
        if (concessionDao.updateItemStatus(item.id(), status)) {
            System.out.println("Item status updated.");
            logDao.logAction(admin.id(), "ITEM_STATUS_UPDATED", "Admin " + admin.id() + " set Item #" + item.id() + " to " + status);
        } else {
            System.out.println("Update failed.");
        }
    }

    private ConcessionItem selectItem() {
        List<ConcessionItem> items = concessionDao.getAllItems();
        printItems(items);
        if (items.isEmpty()) {
            return null;
        }
        while (true) {
            System.out.println("0. Back");
            int id = readInt("Item ID: ");
            if (id == 0) {
                return null;
            }
            for (ConcessionItem item : items) {
                if (item.id() == id) {
                    return item;
                }
            }
            System.out.println("Item not found.");
        }
    }

    private void printItems(List<ConcessionItem> items) {
        if (items.isEmpty()) {
            System.out.println("No concession items found.");
            return;
        }
        String line = "+" + "-".repeat(7) + "+" + "-".repeat(20) + "+" + "-".repeat(12) + "+" + "-".repeat(10) + "+" + "-".repeat(8)
                + "+" + "-".repeat(9) + "+" + "-".repeat(12) + "+";
        String format = "| %-5s | %-18.18s | %-10s | %-8s | %-6s | %-7s | %-10s |%n";
        System.out.println(line);
        System.out.printf(format, "ID", "ITEM", "CATEGORY", "PRICE", "STOCK", "REORDER", "STATUS");
        System.out.println(line);
        for (ConcessionItem c : items) {
            System.out.printf(format, c.id(), c.itemName(), c.category(), String.format("%.2f", c.price()),
                    c.stockQty(), c.reorderLevel(), c.status());
        }
        System.out.println(line);
    }

    private int readInt(String prompt) {
        return InputUtil.readInt(scanner, prompt);
    }

    private int readNonNegativeInt(String prompt) {
        return InputUtil.readNonNegativeInt(scanner, prompt);
    }

    private double readPositiveDouble(String prompt) {
        return InputUtil.readNonNegativeDouble(scanner, prompt);
    }

    private String readText(String prompt) {
        return InputUtil.readText(scanner, prompt);
    }

    private String readCategory() {
        return InputUtil.readChoice(scanner, "Category (SNACK/DRINK): ", "Invalid category.", "SNACK", "DRINK");
    }

    private String readStatus() {
        return InputUtil.readChoice(scanner, "Status (ACTIVE/INACTIVE): ", "Invalid status.", "ACTIVE", "INACTIVE");
    }
}
