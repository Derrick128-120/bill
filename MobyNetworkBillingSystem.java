import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MobyNetworkBillingSystem {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BillingSystem billingSystem = new BillingSystem();

        System.out.println("=========================================");
        System.out.println("     MOBY NETWORK BILLING SYSTEM");
        System.out.println("=========================================");

        boolean running = true;

        while (running) {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Add Customer");
            System.out.println("2. Add Call Record");
            System.out.println("3. Generate Bill for Customer");
            System.out.println("4. View All Customers");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            int choice = getIntInput(scanner);

            switch (choice) {
                case 1:
                    addCustomer(scanner, billingSystem);
                    break;

                case 2:
                    addCallRecord(scanner, billingSystem);
                    break;

                case 3:
                    generateBill(scanner, billingSystem);
                    break;

                case 4:
                    billingSystem.displayAllCustomers();
                    break;

                case 5:
                    running = false;
                    System.out.println("Thank you for using Moby Network Billing System!");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
        scanner.close();
    }

    private static void addCustomer(Scanner scanner, BillingSystem billingSystem) {
        System.out.println("\n--- ADD NEW CUSTOMER ---");
        System.out.print("Enter customer ID: ");
        String customerId = scanner.nextLine();
        System.out.print("Enter customer name: ");
        String customerName = scanner.nextLine();
        System.out.print("Enter phone number: ");
        String phoneNumber = scanner.nextLine();

        Customer customer = new Customer(customerId, customerName, phoneNumber);
        billingSystem.addCustomer(customer);
        System.out.println("✓ Customer added successfully!");
    }

    private static void addCallRecord(Scanner scanner, BillingSystem billingSystem) {
        System.out.println("\n--- ADD CALL RECORD ---");
        System.out.print("Enter customer ID: ");
        String custId = scanner.nextLine();
        Customer foundCustomer = billingSystem.findCustomer(custId);

        if (foundCustomer != null) {

            int duration = 0;
            while (true) {
                System.out.print("Enter call duration in seconds: ");
                try {
                    duration = Integer.parseInt(scanner.nextLine());
                    if (duration > 0) {
                        break;
                    } else {
                        System.out.println("Duration must be positive! Please try again.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number! Please enter a valid duration.");
                }
            }

            LocalTime startTime = null;
            while (startTime == null) {
                System.out.print("Enter start time (HH:mm format, e.g., 14:30 for 2:30 PM): ");
                String timeStr = scanner.nextLine();
                startTime = parseTimeInput(timeStr);
                if (startTime == null) {
                    System.out.println("Invalid time format! Please use HH:mm format (e.g., 09:15, 14:30, 23:45)");
                }
            }

            boolean isSameNetwork = false;
            while (true) {
                System.out.print("Is call to Moby network? (yes/no): ");
                String sameNetwork = scanner.nextLine().trim().toLowerCase();
                if (sameNetwork.equals("yes") || sameNetwork.equals("y")) {
                    isSameNetwork = true;
                    break;
                } else if (sameNetwork.equals("no") || sameNetwork.equals("n")) {
                    isSameNetwork = false;
                    break;
                } else {
                    System.out.println("Please enter 'yes' or 'no'");
                }
            }

            CallRecord callRecord = new CallRecord(duration, startTime, isSameNetwork);
            foundCustomer.addCallRecord(callRecord);
            System.out.println("✓ Call record added successfully!");
            System.out.printf("  Call cost: Ksh %.2f%n", callRecord.calculateCost());
        } else {
            System.out.println("✗ Customer not found!");
        }
    }

    private static LocalTime parseTimeInput(String timeStr) {
        try {

            if (timeStr.matches("\\d{1,2}:\\d{2}")) {

                String[] parts = timeStr.split(":");
                if (parts[0].length() == 1) {
                    timeStr = "0" + timeStr;
                }
                return LocalTime.parse(timeStr, TIME_FORMATTER);
            }

            else if (timeStr.matches("\\d{1,2}")) {
                int hour = Integer.parseInt(timeStr);
                if (hour >= 0 && hour <= 23) {
                    return LocalTime.of(hour, 0);
                }
            }

            else if (timeStr.matches("\\d{2}:\\d{2}:\\d{2}")) {
                return LocalTime.parse(timeStr);
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    private static void generateBill(Scanner scanner, BillingSystem billingSystem) {
        System.out.println("\n--- GENERATE BILL ---");
        System.out.print("Enter customer ID: ");
        String custIdForBill = scanner.nextLine();
        Customer customerForBill = billingSystem.findCustomer(custIdForBill);

        if (customerForBill != null) {
            billingSystem.generateBill(customerForBill);
        } else {
            System.out.println("✗ Customer not found!");
        }
    }

    private static int getIntInput(Scanner scanner) {
        while (true) {
            try {
                int value = Integer.parseInt(scanner.nextLine());
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input! Please enter a number: ");
            }
        }
    }
}

class CallRecord {
    private int durationSeconds;
    private LocalTime startTime;
    private boolean isSameNetwork;

    public CallRecord(int durationSeconds, LocalTime startTime, boolean isSameNetwork) {
        this.durationSeconds = durationSeconds;
        this.startTime = startTime;
        this.isSameNetwork = isSameNetwork;
    }

    public double calculateCost() {
        double cost = 0;
        int minutes = (int) Math.ceil(durationSeconds / 60.0);

        if (!isSameNetwork) {

            cost = minutes * 5.0;
        } else {

            LocalTime sixAM = LocalTime.of(6, 0);
            LocalTime sixPM = LocalTime.of(18, 0);

            if ((startTime.isAfter(sixAM) || startTime.equals(sixAM)) &&
                    startTime.isBefore(sixPM)) {

                cost = minutes * 4.0;
            } else {

                cost = minutes * 3.0;
            }
        }

        if (minutes > 2) {
            cost += cost * 0.16;
        }

        return cost;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public boolean isSameNetwork() {
        return isSameNetwork;
    }

    @Override
    public String toString() {
        return String.format("Call at %s | Duration: %ds | Network: %s | Cost: Ksh %.2f",
                startTime.toString(),
                durationSeconds,
                isSameNetwork ? "Moby" : "Other",
                calculateCost());
    }
}

class Customer {
    private String customerId;
    private String name;
    private String phoneNumber;
    private List<CallRecord> callRecords;

    public Customer(String customerId, String name, String phoneNumber) {
        this.customerId = customerId;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.callRecords = new ArrayList<>();
    }

    public void addCallRecord(CallRecord callRecord) {
        callRecords.add(callRecord);
    }

    public double calculateTotalBill() {
        double total = 0;
        for (CallRecord call : callRecords) {
            total += call.calculateCost();
        }
        return total;
    }

    public void displayCallHistory() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("CALL HISTORY FOR: " + name.toUpperCase());
        System.out.println("=".repeat(60));

        if (callRecords.isEmpty()) {
            System.out.println("No call records found.");
        } else {
            System.out.printf("%-10s %-10s %-10s %-15s %-10s%n",
                    "Time", "Duration", "Network", "Base Cost", "Total Cost");
            System.out.println("-".repeat(60));

            for (int i = 0; i < callRecords.size(); i++) {
                CallRecord call = callRecords.get(i);
                int minutes = (int) Math.ceil(call.getDurationSeconds() / 60.0);
                double baseCost = calculateBaseCost(call);
                double totalCost = call.calculateCost();

                System.out.printf("%-10s %-10ds %-10s Ksh %-12.2f Ksh %-10.2f%n",
                        call.getStartTime().toString(),
                        call.getDurationSeconds(),
                        call.isSameNetwork() ? "Moby" : "Other",
                        baseCost,
                        totalCost);
            }
        }
    }

    private double calculateBaseCost(CallRecord call) {
        int minutes = (int) Math.ceil(call.getDurationSeconds() / 60.0);

        if (!call.isSameNetwork()) {
            return minutes * 5.0;
        } else {
            LocalTime sixAM = LocalTime.of(6, 0);
            LocalTime sixPM = LocalTime.of(18, 0);
            LocalTime startTime = call.getStartTime();

            if ((startTime.isAfter(sixAM) || startTime.equals(sixAM)) &&
                    startTime.isBefore(sixPM)) {
                return minutes * 4.0;
            } else {
                return minutes * 3.0;
            }
        }
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public List<CallRecord> getCallRecords() {
        return callRecords;
    }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %-15s | Phone: %-12s | Calls: %3d | Total Bill: Ksh %8.2f",
                customerId, name, phoneNumber, callRecords.size(), calculateTotalBill());
    }
}

class BillingSystem {
    private List<Customer> customers;

    public BillingSystem() {
        this.customers = new ArrayList<>();
    }

    public void addCustomer(Customer customer) {
        customers.add(customer);
    }

    public Customer findCustomer(String customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId().equals(customerId)) {
                return customer;
            }
        }
        return null;
    }

    public void generateBill(Customer customer) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("            MOBY NETWORK LTD.");
        System.out.println("            BILLING STATEMENT");
        System.out.println("=".repeat(60));

        System.out.println("\nCUSTOMER DETAILS:");
        System.out.println("Customer ID: " + customer.getCustomerId());
        System.out.println("Name:        " + customer.getName());
        System.out.println("Phone:       " + customer.getPhoneNumber());
        System.out.println("Bill Date:   " + java.time.LocalDate.now());

        customer.displayCallHistory();

        System.out.println("\n" + "=".repeat(60));
        System.out.printf("SUBTOTAL:               Ksh %10.2f%n", customer.calculateTotalBill());
        System.out.println("=".repeat(60));

        System.out.println("\nBILLING SUMMARY:");
        int totalCalls = customer.getCallRecords().size();
        int mobyCalls = 0;
        int otherCalls = 0;

        for (CallRecord call : customer.getCallRecords()) {
            if (call.isSameNetwork()) {
                mobyCalls++;
            } else {
                otherCalls++;
            }
        }

        System.out.println("Total Calls: " + totalCalls);
        System.out.println("Moby Network Calls: " + mobyCalls);
        System.out.println("Other Network Calls: " + otherCalls);
        System.out.println("\nThank you for choosing Moby Network!");
    }

    public void displayAllCustomers() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("                           ALL CUSTOMERS");
        System.out.println("=".repeat(80));

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            System.out.printf("%-10s %-20s %-15s %-10s %-15s%n",
                    "ID", "Name", "Phone", "Calls", "Total Bill");
            System.out.println("-".repeat(80));

            double grandTotal = 0;
            for (Customer customer : customers) {
                System.out.printf("%-10s %-20s %-15s %-10d Ksh %-12.2f%n",
                        customer.getCustomerId(),
                        customer.getName(),
                        customer.getPhoneNumber(),
                        customer.getCallRecords().size(),
                        customer.calculateTotalBill());
                grandTotal += customer.calculateTotalBill();
            }

            System.out.println("-".repeat(80));
            System.out.printf("%65s Ksh %-12.2f%n", "GRAND TOTAL:", grandTotal);
        }
        System.out.println("=".repeat(80));
    }
}
