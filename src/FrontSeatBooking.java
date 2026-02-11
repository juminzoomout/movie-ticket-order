
public class FrontSeatBooking extends Booking {
	private double discountRate; // to store the discount rate for booking not the best seat
	
	public FrontSeatBooking(String clientName, String clientPhoneNumber) {
		super(clientName, clientPhoneNumber);
		this.discountRate = 0.2;
	}
	
	// the function calculates the cost of seat based on discount rate and store it to cost field
	@Override
	public void calculateCost() {
		super.setCost(10000*(1-this.discountRate));
	}

	public double getDiscountRate() {
		return this.discountRate;
	}

	public void setDiscountRate(double discountRate) {
		this.discountRate = discountRate;
	}
}
