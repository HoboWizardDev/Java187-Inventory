// CREATE DATE: 11/11/2026
// PURPOSE: Reads a file and converts it to ItemClass objects stored in the InventoryClass. Displays a menu to manage the inventory.
// AUTHOR: Hobo Wizard

package college.hobowizard.inventory;

import java.util.ArrayList;
import java.util.Scanner;

public class MainClass {
	private static final String FILE_PATH = "craftInventory.txt";
	
	private static final char LIST_ITEMS_TOKEN = 'L';
	private static final char ADD_TOKEN = 'A';
	private static final char FIND_TOKEN = 'F';
	private static final char SHOW_TOKEN = 'S';
	private static final char QUIT_TOKEN = 'Q';
	
	private static final String LIST_ITEMS_OPTION = "List All Items";
	private static final String ADD_OPTION = "Add Item";
	private static final String FIND_OPTION = "Find Item";
	private static final String SHOW_OPTION = "Show Needed Reorders";
	private static final String QUIT_OPTION = "Quit";
	
	private static final char FIND_SALE_TOKEN = 'S';
	private static final char FIND_REORDER_TOKEN = 'R';
	private static final char FIND_DELETE_TOKEN = 'D';
	private static final char FIND_CANCEL_TOKEN = 'C';
	
	private static final String FIND_SALE_OPTION = "Enter Sale";
	private static final String FIND_REORDER_OPTION = "Reorder";
	private static final String FIND_DELETE_OPTION = "Delete";
	private static final String FIND_CANCEL_OPTION = "Cancel";
	
	public static void main(String[] args) {
		InventoryClass inventory = new InventoryClass();
		char sel = ' ';
		
		Scanner input = new Scanner(System.in);
		
		inventory.loadItemList(FILE_PATH);
		
		sel = getValidSelection(input);
		while (sel != 'Q' && inventory.getHasFileLoaded()) {
			if (sel == LIST_ITEMS_TOKEN) {
				listItems(inventory);
			}
			else if (sel == ADD_TOKEN) {
				inventory.addItem(createItem(input));
			}
			else if (sel == FIND_TOKEN) {
				System.out.println("");
				System.out.println("Input Item Name:");
				String name = input.next();
				input.nextLine();
			
				ItemClass item = inventory.findItemByName(name);
				if (item != null) {
					System.out.println("");
					System.out.printf("Found! %s has been located.\n", name);
					System.out.printf("%-30s%-10s%-15s%-10s\n", "Item Name", "Price", "# In Stock", "Reorder Amount");	
					inventory.displayItemDetails(item);
					
					char findSel = validateFindSelection(input);
					
					while (findSel != FIND_CANCEL_TOKEN) {						
						if (findSel == FIND_SALE_TOKEN) {
							System.out.println("# of items sold:");
							int quantity = input.nextInt();
							while (quantity <= 0) {
								quantity = input.nextInt();
								if (quantity <= 0) {
									System.out.println("Number must be higher than 0.");
								}
							}
							item.reduceStock(quantity);
							System.out.printf("%-30s%-10s%-15s%-10s\n", "Item Name", "Price", "# In Stock", "Reorder Amount");	
							inventory.displayItemDetails(item);
						}
						else if (findSel == FIND_REORDER_TOKEN) {
							System.out.println("# of items to purchase:");
							int quantity = input.nextInt();
							while (quantity <= 0) {
								quantity = input.nextInt();
								if (quantity <= 0) {
									System.out.println("Number must be higher than 0.");
								}
							}
							item.reorder(quantity);
							System.out.printf("%-30s%-10s%-15s%-10s\n", "Item Name", "Price", "# In Stock", "Reorder Amount");	
							inventory.displayItemDetails(item);
						}
						else if (findSel == FIND_DELETE_TOKEN) {
							System.out.printf("%s has been deleted.\n", item.getItemName());
							inventory.removeItem(item);
						}
						
						findSel = validateFindSelection(input);
					}
				}
				else {
					System.out.printf("Error. %s could not be found.\n", name);
				}
			}
			else {
				listNeededReorders(inventory);
			}
			
			System.out.println("");
			sel = getValidSelection(input);
		}
		
		if (inventory.getHasFileLoaded()) {
			System.out.println("");
			System.out.println("Saving Inventory...");
			inventory.overwriteFile(FILE_PATH);
			System.out.println("Inventory has been saved.");
		}
		else {
			System.out.println("File path could not be found.");
		}

		System.out.println("The Inventory Manager will now close.");
		
		input.close();
	}
	
	/*
	 * Accepts Scanner as input
	 * While user input is not equal to any of the NAMED_CONSTANT tokens, Display Main Menu & request new input
	 * If user input is not equal to any of the NAMED_CONSTANT tokens, display error message
	 * Returns validated user input
	 */
	public static char getValidSelection(Scanner input) {
		char sel = ' ';
		while (sel != LIST_ITEMS_TOKEN && sel != ADD_TOKEN && sel != FIND_TOKEN && sel != SHOW_TOKEN && sel != QUIT_TOKEN) {
			
			displayMenu();
			sel = input.next().toUpperCase().charAt(0);
			
			if (sel != LIST_ITEMS_TOKEN && sel != ADD_TOKEN && sel != FIND_TOKEN && sel != SHOW_TOKEN && sel != QUIT_TOKEN) {
				System.out.println("Invalid input. Please refer to the menu for available options.");
			}
		}
		return sel;
	}
	
	/*
	 * Displays the main menu with 5 total options
	 */
	public static void displayMenu() {
		System.out.println("~ ~ ~~~ Inventory Menu ~~~ ~ ~");
		System.out.printf("%s) %-25s\n", LIST_ITEMS_TOKEN, LIST_ITEMS_OPTION);
		System.out.printf("%s) %-25s\n", ADD_TOKEN, ADD_OPTION);
		System.out.printf("%s) %-25s\n", FIND_TOKEN, FIND_OPTION);
		System.out.printf("%s) %-25s\n", SHOW_TOKEN, SHOW_OPTION);
		System.out.printf("%s) %-25s\n", QUIT_TOKEN, QUIT_OPTION);
		System.out.print("Enter selection: ");
	}
	
	/*
	 * Accepts InventoryClass as inventory
	 * Displays option header and list header
	 * Displays the details of every item in the allItems ArrayList
	 */
	public static void listItems(InventoryClass inventory) {
		System.out.println("");
		System.out.println("Here's the list of all items:");
		System.out.printf("%-30s%-10s%-15s%-10s\n", "Item Name", "Price", "# In Stock", "Reorder Amount");
		
		ArrayList<ItemClass> allItems = inventory.getItemList();
		for (int i = 0; i < allItems.size(); i++) {
			inventory.displayItemDetails(allItems.get(i));
		}
	}
	
	/*
	 * Accepts Scanner as input
	 * Prompts user for String as item name
	 * Prompts user for Double as item price & validates input to be above 0
	 * Prompts user for Integer as item reorder amount & validates input to be above 0
	 * Creates a local ItemClass variable and uses user input as the parameters for the constructor
	 * Returns the new local item
	 */
	public static ItemClass createItem(Scanner input) {
		String name;
		double price;
		int reorderAmount;
		
		System.out.println("");
		System.out.println("Input Name:");
		name = input.next();
		
		input.nextLine();
		
		System.out.println("Input Price Per Item:");
		price = input.nextDouble();
		while (price <= 0) {
			System.out.println("Invalid Input. Price must be above 0.");
			price = input.nextDouble();
		}
		
		System.out.println("Input Reorder Amount:");
		reorderAmount = input.nextInt();
		while (reorderAmount <= 0) {
			System.out.println("Invalid Input. Reorder Amount must be above 0.");
			reorderAmount = input.nextInt();
		}
		
		ItemClass item = new ItemClass(name, price, reorderAmount);
		return item;
	}
	
	/*
	 * Accepts Scanner as input
	 * While user input is not equal to any of the FIND_NAMED_CONSTANT tokens, Display Find Sub-menu & request new input
	 * If user input is not equal to any of the FIND_NAMED_CONSTANT tokens, display error message
	 * Returns validated user input
	 */
	public static char validateFindSelection(Scanner input) {
		char sel = ' ';
		while (sel != FIND_SALE_TOKEN && sel != FIND_REORDER_TOKEN && sel != FIND_DELETE_TOKEN && sel != FIND_CANCEL_TOKEN) {
			
			displayFindMenu();
			sel = input.next().toUpperCase().charAt(0);
			
			if (sel != FIND_SALE_TOKEN && sel != FIND_REORDER_TOKEN && sel != FIND_DELETE_TOKEN && sel != FIND_CANCEL_TOKEN) {
				System.out.println("Invalid input. Please refer to the menu for available options.");
			}
		}
		return sel;
	}
	
	/*
	 * Displays the Find Sub-menu
	 */
	public static void displayFindMenu() {
		System.out.println("");
		System.out.println("~ ~~ Find Menu ~~ ~");
		System.out.printf("%s) %-25s\n", FIND_SALE_TOKEN, FIND_SALE_OPTION);
		System.out.printf("%s) %-25s\n", FIND_REORDER_TOKEN, FIND_REORDER_OPTION);
		System.out.printf("%s) %-25s\n", FIND_DELETE_TOKEN, FIND_DELETE_OPTION);
		System.out.printf("%s) %-25s\n", FIND_CANCEL_TOKEN, FIND_CANCEL_OPTION);
		System.out.print("Enter selection: ");
	}
	
	/*
	 * Accepts InventoryClass as inventory
	 * Displays welcome message for items that need more stock
	 * Saves a local copy of the allItems ArrayList
	 * Displays item details if the item has less stock than the minimum required amount
	 */
	public static void listNeededReorders(InventoryClass inventory) {
		System.out.println("");
		System.out.println("Here's the list of items that require more stock:");
		System.out.printf("%-30s%-10s%-15s%-10s\n", "Item Name", "Price", "# In Stock", "Reorder Amount");
		ArrayList<ItemClass> allItems = inventory.getItemList();
		for (int i = 0; i < allItems.size(); i++) {
			if (allItems.get(i).getNumInStock() < allItems.get(i).getReorderAmount()) {
				inventory.displayItemDetails(allItems.get(i));	
			}
		}
	}
}