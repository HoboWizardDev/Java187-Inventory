package college.hobowizard.inventory;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class InventoryClass {
	
	private static final int ERROR_INDEX = -1;
	
	private ArrayList<ItemClass> allItems = new ArrayList<>();
	
	private String fileHeader;
	private boolean hasFileLoaded;
	
	/*
	 * Accepts String as filePath
	 * Saves first line of file to fileHeader
	 * Saves each row to 4 different local variables
	 * Creates a new ItemClass item using saved variables
	 * Adds new ItemClass item to allItems ArrayList
	 */
	public void loadItemList(String filePath) {
		try {
			FileInputStream stream = new FileInputStream(filePath);
			hasFileLoaded = true;
			
			Scanner input = new Scanner(stream);
			
			fileHeader = input.nextLine();
			
			while (input.hasNext()) {
				String name = input.next();
				double price = input.nextDouble();
				int stock = input.nextInt();
				int reorderAmount = input.nextInt();
				
				ItemClass newItem = new ItemClass(name, price, stock, reorderAmount);
				addItem(newItem);
			}
			
			input.close();
		} catch (FileNotFoundException e) {
			hasFileLoaded = false;
		}
	}
	
	/*
	 * Returns hasFileLoaded
	 */
	public boolean getHasFileLoaded() {
		return hasFileLoaded;
	}
	
	/*
	 * Accepts String as filePath
	 * Overwrites given file path if the file path is found
	 * Appends the text header
	 * Loops through each item in the allItems ArrayList
	 * Adds each item and each detail of the item to a row in the given filePath
	 */
	public void overwriteFile(String filePath) {
		try {
			FileWriter writer = new FileWriter(filePath);
			BufferedWriter bw = new BufferedWriter(writer);
			PrintWriter pw = new PrintWriter(bw);
			
			hasFileLoaded = true;
			
			pw.println(fileHeader);
			
			for (int i = 0; i < allItems.size(); i++) {
				String name = allItems.get(i).getItemName();	
				double price = allItems.get(i).getPrice();	
				int stock = allItems.get(i).getNumInStock();	
				int reorderAmount = allItems.get(i).getReorderAmount();	
				
				pw.printf("%-30s%-10.2f%-15d%-10d\n", name, price, stock, reorderAmount);
			}
			
			pw.close();
		}
		catch (IOException e) {
			hasFileLoaded = false;
		}
	}
	
	/*
	 * Returns size of allItems ArrayList
	 */
	public int getNumItems() {
		return allItems.size();
	}
	
	/*
	 * Accepts String as givenName
	 * Uses Binary Sort to quickly find if givenName exists in the allItems ArrayList
	 * Returns index of found item, if the item is found
	 * Returns index of -1, if the item is not found
	 */
	public int binaryLocate(String givenName) {
		int firstIndex = 0;
		int lastIndex = allItems.size() - 1;
		int middleIndex = (firstIndex + lastIndex) / 2;
		boolean beenFound = false;
		
		
		while (firstIndex <= lastIndex && !beenFound) {
			middleIndex = (firstIndex + lastIndex) / 2;
			String itemName = allItems.get(middleIndex).getItemName();
			
			if (itemName.toUpperCase().equals(givenName.toUpperCase())) {
				beenFound = true;
			}
			else {
				if (itemName.compareTo(givenName) > 0) {
					lastIndex = middleIndex - 1;
				}
				else if (itemName.compareTo(givenName) < 0) {
					firstIndex = middleIndex + 1;
				}
			}
		}
		
		if (!beenFound) {
			middleIndex = ERROR_INDEX;
		}
		
		return middleIndex;
	}
	
	/*
	 * Accepts String as name
	 * Calls binaryLocate, uses given name as the parameter, and saved it to a local variable as index
	 * If index is greater than than -1 or the error index, return the found ItemClass item
	 */
	public ItemClass findItemByName(String name) {
		ItemClass item = null;
		int index = binaryLocate(name);
		
		if (index > ERROR_INDEX) {
			item = allItems.get(index);
		}
		
		return item;
	}
	
	/*
	 * Accepts ItemClass as item
	 * Sorts through list and finds at what index to place given item
	 * Adds given item to allItems ArrayList
	 */
	public void addItem(ItemClass item) {
		int index = 0;
		while (index < getNumItems() && allItems.get(index).getItemName().compareTo(item.getItemName()) < 0) {
			index++;
		}
		
		allItems.add(index, item);
	}
	
	/*
	 * Accepts ItemClass as item
	 * Removes given item for allItems ArrayList
	 */
	public void removeItem(ItemClass item) {
		allItems.remove(item);
	}
	
	/*
	 * Returns a copy of the allItems ArrayList
	 */
	public ArrayList<ItemClass> getItemList() {
		return new ArrayList<>(allItems);
	}
	
	/*
	 * Accepts ItemClass as item
	 * Displays all information about the item in a clearly organized line
	 */
	public void displayItemDetails(ItemClass item) {
		System.out.printf("%-30s%-10.2f%-15d%-10d\n", item.getItemName(), item.getPrice(), item.getNumInStock(), item.getReorderAmount());
	}
}
