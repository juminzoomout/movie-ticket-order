
public abstract class Booking implements CostInterface {
	private String clientName; // to store the name of the person who is booking
	private String clientPhoneNumber; // to store the phone number of the person who is booking
	private double cost; // to store the cost of the booking which is varied on seat
	private Screen bookedScreen; // to store the information about screen(what movie, when, etc)
	private String bookedSeat; // to store the seat which is being booked
	
	public Booking(String clientName, String clientPhoneNumber) {
		this.clientName = clientName;
		this.clientPhoneNumber = clientPhoneNumber;
	}
	
	// the function will calculate the cost of the seat which is varied by the row of the seat
	public abstract void calculateCost();
	
	public String getClientName() {
		return this.clientName;
	}

	public void setClientName(String clientName) {
		this.clientName = clientName;
	}

	public String getClientPhoneNumber() {
		return this.clientPhoneNumber;
	}

	public void setClientPhoneNumber(String clientPhoneNumber) {
		this.clientPhoneNumber = clientPhoneNumber;
	}

	public double getCost() {
		return this.cost;
	}

	public void setCost(double cost) {
		this.cost = cost;
	}

	public Screen getBookedScreen() {
		return this.bookedScreen;
	}

	public void setBookedScreen(Screen bookedScreen) {
		this.bookedScreen = bookedScreen;
	}

	public String getBookedSeat() {
		return this.bookedSeat;
	}

	public void setBookedSeat(String bookedSeat) {
		this.bookedSeat = bookedSeat;
	}
}
