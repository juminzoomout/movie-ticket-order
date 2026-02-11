
public class PremiumSeatBooking extends Booking {
	private double additionalRate; // to store the additional rate for booking the best seat
	
	public PremiumSeatBooking(String clientName, String clientPhoneNumber) {
		super(clientName, clientPhoneNumber);
		this.additionalRate = 0.2;
	}
	
	// the function calculates the cost of seat based on additional rate and store it to cost field
	@Override
	public void calculateCost() {
		super.setCost(10000*(1-this.additionalRate));
	}

	public double getDiscountRate() {
		return this.additionalRate;
	}

	public void setDiscountRate(double additionalRate) {
		this.additionalRate = additionalRate;
	}
}
