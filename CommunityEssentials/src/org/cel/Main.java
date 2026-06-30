package org.cel;

import java.util.Scanner;

public class Main {

	private static Scanner scanner = new Scanner(System.in);
	private static RegistryService registryService = new RegistryService();//كل تسجيل أسرة يروح هون.
	private static InventoryService inventoryService = new InventoryService();//تبرعات، زيادة، نقص
	private static IssuanceService issuanceService = new IssuanceService();//كل توزيع بنسجّله هون.
	private static PriorityPolicy priorityPolicy = new PriorityPolicy();//يحسب أولوية الأسرة (رقم).
	private static QuotaPolicy quotaPolicy = new QuotaPolicy();//الشرطي اللي بقول مسموح أو لا.

	public static void main(String[] args) {

		inventoryService.addItem(new Item("I001", "Blanket", "Blanket", 0));//بنقول: في عنا صنف Blanket حتى لو الكمية صفر

		while (true) {
			printMenu();
		}
	}

	private static void printMenu() {
		System.out.println("\n===== COMMUNITY ESSENTIALS LITE =====");
		System.out.println("1. Register Household");
		System.out.println("2. Add Donation (Stock In)");
		System.out.println("3. View Inventory");
		System.out.println("4. Compute Priority for a Household");
		System.out.println("5. Issue Items to a Household");
		System.out.println("6. View Reports (Issuances)");
		System.out.println("7. Exit");
		System.out.print("Enter your choice: ");

		int choice = Integer.parseInt(scanner.nextLine());

		switch (choice) {
		case 1 -> registerHousehold();
		case 2 -> addDonation();
		case 3 -> viewInventory();
		case 4 -> computePriority();
		case 5 -> issueItems();
		case 6 -> viewReports();
		case 7 -> {
			System.out.println("Exiting...");
			System.exit(0);
		}
		default -> System.out.println("Invalid option!");
		}
	}
/////////////////////////////
	private static void registerHousehold() {
		System.out.println("=== Register Household ===");

		System.out.print("Enter household ID: ");
		String householdId = scanner.nextLine();

		System.out.print("Enter family size: ");
		int membersCount = Integer.parseInt(scanner.nextLine());

		System.out.print("Infant in household? (y/n): ");
		boolean hasInfant = scanner.nextLine().equalsIgnoreCase("y");

		System.out.print("Elderly in household? (y/n): ");
		boolean hasElderly = scanner.nextLine().equalsIgnoreCase("y");

		System.out.print("Chronic medical condition? (y/n): ");
		boolean hasMedical = scanner.nextLine().equalsIgnoreCase("y");

		System.out.print("Registered Date: ");
		String registeredDate = scanner.nextLine();

		System.out.println("\n--- Enter Head of Household Info ---");

		System.out.print("Person ID: ");
		String personId = scanner.nextLine();

		System.out.print("Full Name: ");
		String fullName = scanner.nextLine();

		System.out.print("Phone Number: ");
		String phone = scanner.nextLine();

		System.out.print("National ID: ");
		String nationalId = scanner.nextLine();

		System.out.print("Gender (M/F): ");
		String gender = scanner.nextLine();

		System.out.print("Date of Birth (yyyy-mm-dd): ");
		String dob = scanner.nextLine();

		System.out.print("Occupation: ");
		String occupation = scanner.nextLine();

		System.out.print("Address: ");
		String address = scanner.nextLine();

		System.out.print("Monthly Income: ");
		double monthlyIncome = Double.parseDouble(scanner.nextLine());

		System.out.print("Is Employed? (y/n): ");
		boolean isEmployed = scanner.nextLine().equalsIgnoreCase("y");

		HouseholdHead head = new HouseholdHead(personId, fullName, phone, nationalId, gender, dob, occupation, address,
				monthlyIncome, isEmployed);

		Household h = new Household(householdId, membersCount, hasInfant, hasElderly, hasMedical, registeredDate, head);

		registryService.register(h);
		System.out.println("\nHousehold registered successfully!");
	}
///////////////////////////////////////////
	private static void addDonation() {
		System.out.println("\n=== Add Donation ===");

		System.out.print("Donation ID: ");
		String donationId = scanner.nextLine();

		System.out.print("Donor Name: ");
		String donorName = scanner.nextLine();

		System.out.print("Received Date: ");
		String receivedDate = scanner.nextLine();

		System.out.print("Category: ");
		String category = scanner.nextLine();

		System.out.print("Quantity: ");
		int quantity = Integer.parseInt(scanner.nextLine());
		if (quantity <= 0) {
			System.out.println("Invalid quantity! It must be a positive number.");
			return;
		}
		Donation d = new Donation(donationId, donorName, receivedDate, category, quantity);

		inventoryService.addDonation(d);

		System.out.println("Donation added and stock updated!");
	}
/////////////////////////////////////////////////
	private static void viewInventory() {
		System.out.println("\n=== INVENTORY ===");

		for (Item i : inventoryService.listItems()) {
			System.out.println(i.getCategory() + ": " + i.getQuantityOnHand());
		}
	}
/////////////////////////////////////////////////////////
	private static void computePriority() {
		System.out.print("Enter household ID: ");
		String id = scanner.nextLine();

		Household h = registryService.find(id);

		if (h == null) {
			System.out.println("Household not found!");
			return;
		}

		int score = priorityPolicy.score(h);

		System.out.println("Priority Score = " + score);
	}
////////////////////////////////////////////////////////////
	private static void issueItems() {
		System.out.print("Enter household ID: ");
		String householdId = scanner.nextLine();

		Household h = registryService.find(householdId);

		if (h == null) {
			System.out.println("Household not found!");
			return;
		}

		System.out.print("Enter category: ");
		String category = scanner.nextLine();

		System.out.print("Enter quantity: ");
		int quantity = Integer.parseInt(scanner.nextLine());

		boolean ok = quotaPolicy.withinQuota(householdId, category, quantity, "2025-01-01", issuanceService, h);

		if (!ok) {
			System.out.println("Quota exceeded! Cannot issue.");
			return;
		}

		Issuance iss = new Issuance("I" + System.currentTimeMillis(), householdId, "2025-01-01", category, quantity);

		issuanceService.addIssuance(iss);
		System.out.println("Issuance completed!");
	}
////////////////////////////////////////////////////////
	private static void viewReports() {
		System.out.println("\n=== ALL ISSUANCES ===");
		if (issuanceService.getAllIssuances().isEmpty()) {
			System.out.println("No issuances yet.");
			return;
		}
		for (Issuance i : issuanceService.getAllIssuances()) {
			System.out.println(
					i.getIssuanceId() + " | " + i.getHouseholdId() + " | " + i.getCategory() + " | " + i.getQuantity());
		}
	}
}
