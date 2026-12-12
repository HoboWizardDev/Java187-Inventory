package college.hobowizard.inventory;

public class ItemClass {
	private String itemName;
	private double price;
	private int numInStock;
	private int reorderAmount;
	
	/*
	 * Base Constructor for this Class
	 * Accepts String as name, double as price, and an integer as reorderAmount
	 * Sets item's name, price, and reorder amount to given values
	 * Sets numInStock to reorderAmount times two
	 */
	public ItemClass(String itemName, double price, int reorderAmount) {
		this.itemName = itemName;
		this.price = price;
		this.reorderAmount = reorderAmount;
		this.numInStock = reorderAmount * 2;
	}
	
	/*
	 * Overload Constructor for this Class
	 * Accepts the same parameters as the base + an integer as stock amount
	 * Sets all variables in this class to given values
	 */
	public ItemClass(String itemName, double price, int reorderAmount, int numInStock) {
		this.itemName = itemName;
		this.price = price;
		this.reorderAmount = reorderAmount;
		this.numInStock = numInStock;
	}
	
	/*
	 * Returns item's name
	 */
	public String getItemName() {
		return itemName;
	}
	
	/*
	 * Returns item's price
	 */
	public double getPrice() {
		return price;
	}
	
	/*
	 * Returns item's remaining stock
	 */
	public int getNumInStock() {
		return numInStock;
	}
	
	/*
	 * Returns item's reorder amount
	 */
	public int getReorderAmount() {
		return reorderAmount;
	}
	
	/*
	 * Accepts integer as amount
	 * Reduces amount to total item stock
	 */
	public void reduceStock(int amount) {
		numInStock -= amount;
	}
	
	/*
	 * Accepts integer as amount
 	 * Adds amount to total item stock
	*/
	public void reorder(int amount) {
		numInStock += amount;
	}
}
